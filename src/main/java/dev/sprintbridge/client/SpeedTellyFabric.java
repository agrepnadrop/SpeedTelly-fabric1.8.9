package dev.sprintbridge.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MouseHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

/** Fabric Loader entrypoint and adapter for the original Forge 1.8.9 callbacks. */
public final class SpeedTellyFabric implements ClientModInitializer {
    private static final Logger LOGGER = LogManager.getLogger("SpeedTelly");
    private static boolean initialized;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Speed Telly Fabric adapter loaded; waiting for Minecraft client initialization.");
    }

    /** Called at the end of Minecraft.startGame, after GameSettings exists. */
    public static void onGameReady() {
        if (initialized) return;
        SprintBridge.init();
        SpeedTellyOneConfig.initialize();
        SpeedTellyOneConfig.initialize();
        initialized = true;
        LOGGER.info("Speed Telly 1.7.18 initialized for Minecraft 1.8.9 / Fabric.");
    }

    public static void saveKeybindings() {
        if (initialized) SprintBridge.saveKeybindings();
    }

    public static boolean isInitialized() {
        return initialized;
    }

    public static void tickStart() {
        if (!initialized) return;
        Minecraft mc = Minecraft.getMinecraft();
        SpeedTellyOneConfig.sync();
        SpeedTellyOneConfig.sync();
        SprintBridge.tickLook();
        SprintBridge.queueUse(mc);
        MovementKeys.update(mc);
    }

    public static void beforePlayerMovement() {
        if (!initialized) return;
        SprintBridge.finishUse(Minecraft.getMinecraft());
    }

    public static void tickEnd() {
        if (!initialized) return;
        Minecraft mc = Minecraft.getMinecraft();
        SprintBridge.finishUse(mc);
        SprintBridge.nextInputs(mc);
        MovementKeys.update(mc);
    }

    public static void frame(float partialTicks) {
        if (!initialized) return;
        Minecraft mc = Minecraft.getMinecraft();
        SprintBridge.frameLook(mc, partialTicks);
        MovementKeys.update(mc);

        if (SprintBridge.controlsLook()) {
            // Some client mods replace mouseHelper, so wrap it again when needed.
            if (mc.mouseHelper != null && !(mc.mouseHelper instanceof ControlledMouse)) {
                mc.mouseHelper = new ControlledMouse(mc.mouseHelper);
            }
        } else if (mc.mouseHelper instanceof ControlledMouse) {
            mc.mouseHelper = ((ControlledMouse) mc.mouseHelper).original;
        }
    }

    /** Called after Keyboard.next() while Minecraft is processing input events. */
    public static void keyboardEvent() {
        if (!initialized) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (Keyboard.getEventKey() == Keyboard.KEY_UP && Keyboard.getEventKeyState()
                && !Keyboard.isRepeatEvent() && mc.currentScreen == null && mc.thePlayer != null) {
            mc.displayGuiScreen(SpeedTellyScreen.notice());
        }
    }

    private static final class ControlledMouse extends MouseHelper {
        private final MouseHelper original;

        private ControlledMouse(MouseHelper original) {
            this.original = original;
        }

        @Override
        public void mouseXYChange() {
            original.mouseXYChange();
            boolean held = SprintBridge.controlsLook();
            if (held && SpeedTellyControls.manualMouseTakeover()
                    && (original.deltaX != 0 || original.deltaY != 0)) {
                // A deliberate mouse movement opts out of this automated segment.
                // Preserve the physical delta after the assist has released its movement state.
                SprintBridge.manualMouseOverride();
                deltaX = original.deltaX;
                deltaY = original.deltaY;
            } else {
                deltaX = held ? 0 : original.deltaX;
                deltaY = held ? 0 : original.deltaY;
            }
        }

        @Override
        public void grabMouseCursor() {
            original.grabMouseCursor();
            deltaX = original.deltaX;
            deltaY = original.deltaY;
        }

        @Override
        public void ungrabMouseCursor() {
            original.ungrabMouseCursor();
        }
    }
}

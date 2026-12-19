package dev.sprintbridge.client;

import org.lwjgl.input.Keyboard;
import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.annotations.Keybind;
import org.polyfrost.oneconfig.api.config.v1.annotations.Slider;
import org.polyfrost.oneconfig.api.config.v1.annotations.Switch;
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper;
import org.polyfrost.oneconfig.api.ui.v1.keybind.OneConfigKeybind;

/** Speed Telly settings owned and persisted by OneConfig profiles. */
public final class SpeedTellyOneConfig extends Config {
    private static SpeedTellyOneConfig INSTANCE;

    @Switch(title = "Turn right", category = "Movement")
    public boolean turnRight = true;
    @Switch(title = "Automatic block stacks", category = "Movement")
    public boolean changeBlocks = true;
    @Switch(title = "Centered classic style", category = "Movement")
    public boolean centered = true;
    @Slider(title = "Turn while placing", min = 0, max = 100, step = 1, category = "Movement")
    public int turnAmount = 100;
    @Slider(title = "Maximum CPS", min = 1, max = 30, step = 1, category = "Input")
    public int maxCps = 20;
    @Switch(title = "Manual mouse takeover", category = "Camera")
    public boolean manualMouseTakeover = false;
    @Switch(title = "Random singleplayer turns", category = "Camera")
    public boolean randomSingleplayerTurns = true;

    @Keybind(title = "Hold Speed Telly", category = "Speed Telly", mirrorToVanilla = false)
    public OneConfigKeybind hold = bind(Keyboard.KEY_B, "hold");
    @Keybind(title = "Unbraked / four-block", category = "Speed Telly", mirrorToVanilla = false)
    public OneConfigKeybind unbraked = bind(Keyboard.KEY_V, "unbraked");
    @Keybind(title = "Flat mode", category = "Speed Telly", mirrorToVanilla = false)
    public OneConfigKeybind flat = bind(Keyboard.KEY_N, "flat");
    @Keybind(title = "Clutch / high hold", category = "Speed Telly", mirrorToVanilla = false)
    public OneConfigKeybind clutch = bind(Keyboard.KEY_NONE, "clutch");
    @Keybind(title = "Toggle turn direction", category = "Speed Telly", mirrorToVanilla = false)
    public OneConfigKeybind turn = bind(Keyboard.KEY_RBRACKET, "turn");
    @Keybind(title = "Toggle block stacks", category = "Speed Telly", mirrorToVanilla = false)
    public OneConfigKeybind blocks = bind(0, "blocks");
    @Keybind(title = "Toggle classic style", category = "Speed Telly", mirrorToVanilla = false)
    public OneConfigKeybind classic = bind(Keyboard.KEY_LBRACKET, "classic");
    @Keybind(title = "Queue miss", category = "Speed Telly", mirrorToVanilla = false)
    public OneConfigKeybind queue = bind(Keyboard.KEY_J, "queue");

    private SpeedTellyOneConfig() {
        super("sprintbridge", "Speed Telly", Category.UTILITY);
        SprintBridge.Settings current = SprintBridge.settings();
        turnRight = current.turnRight();
        changeBlocks = current.changeBlocks();
        centered = current.centered();
        turnAmount = current.turnWhilePlacing();
        maxCps = SpeedTellyControls.maxCps();
        manualMouseTakeover = SpeedTellyControls.manualMouseTakeover();
        randomSingleplayerTurns = SpeedTellyControls.randomSingleplayerTurns();
    }

    private static OneConfigKeybind bind(int key, String id) {
        return key > 0 ? KeybindHelper.builder().key(key).build() : KeybindHelper.builder().build();
    }

    public static void initialize() {
        if (INSTANCE != null) return;
        INSTANCE = new SpeedTellyOneConfig();
    }

    /** Apply profile edits live; OneConfig writes the values into its own active profile. */
    private static boolean setKey(net.minecraft.client.settings.KeyBinding binding, int code) {
        int mappedCode = code < 0 ? Keyboard.KEY_NONE : code;
        if (binding == null || binding.getKeyCode() == mappedCode) return false;
        binding.setKeyCode(mappedCode);
        return true;
    }

    public static void sync() {
        SpeedTellyOneConfig c = INSTANCE;
        if (c == null) return;
        SprintBridge.applyOneConfigSettings(c.turnRight, c.changeBlocks, c.centered, c.turnAmount);
        boolean mappingsChanged = false;
        mappingsChanged |= setKey(SprintBridge.activateBinding(), c.hold.boundCode);
        mappingsChanged |= setKey(SprintBridge.unbrakedBinding(), c.unbraked.boundCode);
        mappingsChanged |= setKey(SprintBridge.flatBinding(), c.flat.boundCode);
        mappingsChanged |= setKey(SprintBridge.clutchBinding(), c.clutch.boundCode);
        mappingsChanged |= setKey(SprintBridge.turnBinding(), c.turn.boundCode);
        mappingsChanged |= setKey(SprintBridge.blocksBinding(), c.blocks.boundCode);
        mappingsChanged |= setKey(SprintBridge.classicBinding(), c.classic.boundCode);
        mappingsChanged |= setKey(SprintBridge.queueBinding(), c.queue.boundCode);
        if (mappingsChanged) net.minecraft.client.settings.KeyBinding.resetKeyBindingArrayAndHash();
        SprintBridge.disableLegacySettingsKey();
        SpeedTellyControls.setMaxCps(c.maxCps);
        SpeedTellyControls.setManualMouseTakeover(c.manualMouseTakeover);
        SpeedTellyControls.setRandomSingleplayerTurns(c.randomSingleplayerTurns);
    }
}

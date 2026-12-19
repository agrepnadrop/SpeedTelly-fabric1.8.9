package dev.sprintbridge.client;

import net.minecraft.client.settings.KeyBinding;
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
    private boolean applied;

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
    }

    private static OneConfigKeybind bind(int key, String id) {
        return KeybindHelper.builder().key(key).action(pressed -> {
            SprintBridge.oneConfigKey(id, pressed);
            return true;
        }).build();
    }

    public static void initialize() {
        if (INSTANCE != null) return;
        INSTANCE = new SpeedTellyOneConfig();
    }

    /** Apply profile edits live; OneConfig writes the values into its own active profile. */
    public static void sync() {
        SpeedTellyOneConfig c = INSTANCE;
        if (c == null) return;
        if (!c.applied) {
            SprintBridge.applyOneConfigSettings(c.turnRight, c.changeBlocks, c.centered, c.turnAmount);
            c.applied = true;
        } else {
            SprintBridge.applyOneConfigSettings(c.turnRight, c.changeBlocks, c.centered, c.turnAmount);
        }
        SpeedTellyControls.setMaxCps(c.maxCps);
        SpeedTellyControls.setManualMouseTakeover(c.manualMouseTakeover);
        SpeedTellyControls.setRandomSingleplayerTurns(c.randomSingleplayerTurns);
    }
}

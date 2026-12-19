package dev.sprintbridge.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;

/** Local presentation and input preferences. Turn-style selection is performed once per singleplayer jump. */
final class SpeedTellyControls {
    private static final int DEFAULT_MAX_CPS = 20;
    private static int maxCps = DEFAULT_MAX_CPS;
    private static boolean manualMouseTakeover;
    private static boolean randomSingleplayerTurns = true;

    private SpeedTellyControls() {}

    private static Path file() {
        return new java.io.File(Minecraft.getMinecraft().mcDataDir,
                "config/speed-telly-controls.properties").toPath();
    }

    static void load() {
        maxCps = DEFAULT_MAX_CPS;
        manualMouseTakeover = false;
        randomSingleplayerTurns = true;
        Path file = file();
        if (!Files.isRegularFile(file)) return;

        Properties values = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            values.load(input);
            maxCps = clamp(parseInt(values.getProperty("maxCps"), DEFAULT_MAX_CPS), 1, 30);
            manualMouseTakeover = Boolean.parseBoolean(values.getProperty("manualMouseTakeover", "false"));
            randomSingleplayerTurns = Boolean.parseBoolean(values.getProperty("randomSingleplayerTurns", "true"));
        } catch (IOException | SecurityException ex) {
            LogManager.getLogger("SpeedTelly").warn("Could not read camera/input settings {}", file, ex);
        }
    }

    static int maxCps() { return maxCps; }

    static void setMaxCps(int value) {
        int next = clamp(value, 1, 30);
        if (maxCps == next) return;
        maxCps = next;
        save();
    }

    static void setManualMouseTakeover(boolean value) {
        if (manualMouseTakeover == value) return;
        manualMouseTakeover = value;
        save();
    }

    static void setRandomSingleplayerTurns(boolean value) {
        if (randomSingleplayerTurns == value) return;
        randomSingleplayerTurns = value;
        save();
    }

    static boolean manualMouseTakeover() { return manualMouseTakeover; }

    static void toggleManualMouseTakeover() {
        manualMouseTakeover = !manualMouseTakeover;
        save();
    }

    static boolean randomSingleplayerTurns() { return randomSingleplayerTurns; }

    static void toggleRandomSingleplayerTurns() {
        randomSingleplayerTurns = !randomSingleplayerTurns;
        save();
    }

    static void save() {
        Path file = file();
        Properties values = new Properties();
        values.setProperty("maxCps", Integer.toString(maxCps));
        values.setProperty("manualMouseTakeover", Boolean.toString(manualMouseTakeover));
        values.setProperty("randomSingleplayerTurns", Boolean.toString(randomSingleplayerTurns));
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream output = Files.newOutputStream(file)) {
                values.store(output, "Speed Telly camera and input settings");
            }
        } catch (IOException | SecurityException ex) {
            LogManager.getLogger("SpeedTelly").warn("Could not save camera/input settings {}", file, ex);
        }
    }

    private static int parseInt(String value, int fallback) {
        try { return value == null ? fallback : Integer.parseInt(value.trim()); }
        catch (NumberFormatException ignored) { return fallback; }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}

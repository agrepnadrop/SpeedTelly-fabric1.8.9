package dev.sprintbridge.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.LogManager;

/** Explicit local look/input preferences. Values are deterministic and never emulate a human click pattern. */
final class SpeedTellyControls {
    private static final int DEFAULT_TURN_CURVE = 50;
    private static final int DEFAULT_MAX_CPS = 20;
    private static int turnCurve = DEFAULT_TURN_CURVE;
    private static int maxCps = DEFAULT_MAX_CPS;
    private static boolean manualMouseTakeover;

    private SpeedTellyControls() {}

    private static Path file() {
        return new java.io.File(Minecraft.getMinecraft().mcDataDir,
                "config/speed-telly-controls.properties").toPath();
    }

    static void load() {
        turnCurve = DEFAULT_TURN_CURVE;
        maxCps = DEFAULT_MAX_CPS;
        manualMouseTakeover = false;
        Path file = file();
        if (!Files.isRegularFile(file)) return;

        Properties values = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            values.load(input);
            turnCurve = clamp(parseInt(values.getProperty("turnCurve"), DEFAULT_TURN_CURVE), 0, 100);
            maxCps = clamp(parseInt(values.getProperty("maxCps"), DEFAULT_MAX_CPS), 1, 20);
            manualMouseTakeover = Boolean.parseBoolean(values.getProperty("manualMouseTakeover", "false"));
        } catch (IOException | SecurityException ex) {
            LogManager.getLogger("SpeedTelly").warn("Could not read camera/input settings {}", file, ex);
        }
    }

    static int turnCurve() { return turnCurve; }

    /** TurnPath timing adjustment: -0.10 to +0.10, with 50 as the unchanged profile default. */
    static double turnCurveOffset() { return (turnCurve - 50) / 500.0; }

    static void setTurnCurve(int value) {
        turnCurve = clamp(value, 0, 100);
    }

    static int maxCps() { return maxCps; }

    static void setMaxCps(int value) {
        maxCps = clamp(value, 1, 20);
    }

    static boolean manualMouseTakeover() { return manualMouseTakeover; }

    static void toggleManualMouseTakeover() {
        manualMouseTakeover = !manualMouseTakeover;
        save();
    }

    static void save() {
        Path file = file();
        Properties values = new Properties();
        values.setProperty("turnCurve", Integer.toString(turnCurve));
        values.setProperty("maxCps", Integer.toString(maxCps));
        values.setProperty("manualMouseTakeover", Boolean.toString(manualMouseTakeover));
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

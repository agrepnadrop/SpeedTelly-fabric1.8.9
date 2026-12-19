package dev.sprintbridge.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.apache.logging.log4j.LogManager;

/** Persists Speed Telly key assignments independently of the launcher's options.txt handling. */
final class KeybindPersistence {
    private static final String PREFIX = "key.sprintbridge.";
    private static Properties loaded;

    private KeybindPersistence() {}

    private static Path file() {
        return new java.io.File(Minecraft.getMinecraft().mcDataDir,
                "config/speed-telly-keybinds.properties").toPath();
    }

    private static Properties values() {
        if (loaded != null) return loaded;
        loaded = new Properties();
        Path file = file();
        if (!Files.isRegularFile(file)) return loaded;
        try (InputStream input = Files.newInputStream(file)) {
            loaded.load(input);
        } catch (IOException | SecurityException ex) {
            LogManager.getLogger("SpeedTelly").warn("Could not read key bindings {}", file, ex);
        }
        return loaded;
    }

    static int restore(String id, int fallback) {
        String value = values().getProperty(id);
        if (value == null) return fallback;
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    static void save(KeyBinding[] keys, String[] ids) {
        Properties values = new Properties();
        for (int i = 0; i < keys.length; i++) {
            if (keys[i] != null) values.setProperty(ids[i], Integer.toString(keys[i].getKeyCode()));
        }
        Path file = file();
        try {
            Files.createDirectories(file.getParent());
            try (OutputStream output = Files.newOutputStream(file)) {
                values.store(output, "Speed Telly custom key bindings");
            }
            loaded = values;
        } catch (IOException | SecurityException ex) {
            LogManager.getLogger("SpeedTelly").warn("Could not save key bindings {}", file, ex);
        }
    }
}

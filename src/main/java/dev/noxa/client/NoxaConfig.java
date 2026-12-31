package dev.noxa.client;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Feature switches, saved in config/noxa.properties. */
public final class NoxaConfig {
    private final Properties values = new Properties();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("noxa.properties");
    }

    public static NoxaConfig load() {
        NoxaConfig config = new NoxaConfig();
        if (Files.exists(file())) {
            try (Reader reader = Files.newBufferedReader(file())) {
                config.values.load(reader);
            } catch (IOException | IllegalArgumentException e) {
                System.err.println("[NOXA] Could not read settings: " + e.getMessage());
            }
        }
        return config;
    }

    public boolean on(Feature feature) {
        return Boolean.parseBoolean(
                values.getProperty(feature.name(), Boolean.toString(feature.defaultOn)));
    }

    public void toggle(Feature feature) {
        values.setProperty(feature.name(), Boolean.toString(!on(feature)));
        try (Writer writer = Files.newBufferedWriter(file())) {
            values.store(writer, "NOXA CLIENT settings");
        } catch (IOException e) {
            System.err.println("[NOXA] Could not save settings: " + e.getMessage());
        }
    }
}

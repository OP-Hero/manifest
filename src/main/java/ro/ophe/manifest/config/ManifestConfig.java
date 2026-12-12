package ro.ophe.manifest.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ManifestConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().
            getConfigDir()
            .resolve("manifest.json");

    private static ServerConfig current = new ServerConfig();

    public static ServerConfig get() {
        return current;
    }

    public static void load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                String json = Files.readString(CONFIG_PATH);
                ServerConfig loaded = GSON.fromJson(json, ServerConfig.class);
                if (loaded != null) {
                    current = loaded;
                }
            }
            save();

        } catch (IOException e) {
            throw new RuntimeException("Failed to load manifest server config", e);
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(current));
        } catch (IOException e) {
            throw new RuntimeException("Failed to save manifest server config", e);
        }
    }
}

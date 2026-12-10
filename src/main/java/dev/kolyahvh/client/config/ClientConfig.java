package dev.kolyahvh.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.kolyahvh.client.module.ClientModule;
import dev.kolyahvh.client.module.ClientSetting;
import dev.kolyahvh.client.module.ModuleRegistry;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ClientConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("kolyahvh.json");

    private ClientConfig() {
    }

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            JsonObject modules = new JsonObject();

            for (ClientModule module : ModuleRegistry.getModules()) {
                JsonObject moduleData = new JsonObject();
                moduleData.addProperty("enabled", module.isEnabled());
                moduleData.addProperty("keyCode", module.getKeyCode());

                JsonObject settings = new JsonObject();
                for (ClientSetting setting : module.getSettings()) {
                    String name = setting.getName();

                    if (setting instanceof ClientSetting.BooleanValue) {
                        settings.addProperty(name, ((ClientSetting.BooleanValue) setting).getValue());
                    } else if (setting instanceof ClientSetting.NumberValue) {
                        settings.addProperty(name, ((ClientSetting.NumberValue) setting).getValue());
                    } else if (setting instanceof ClientSetting.ModeValue) {
                        settings.addProperty(name, ((ClientSetting.ModeValue) setting).getIndex());
                    }
                }

                moduleData.add("settings", settings);
                modules.add(module.getName(), moduleData);
            }

            root.add("modules", modules);
            Files.createDirectories(FILE.getParent());
            Files.write(FILE, GSON.toJson(root).getBytes(StandardCharsets.UTF_8));
        } catch (IOException exception) {
            System.err.println("[KOLYAHVH] Could not save config: " + exception.getMessage());
        }
    }

    public static void load() {
        if (!Files.isRegularFile(FILE)) {
            return;
        }

        try {
            String json = new String(Files.readAllBytes(FILE), StandardCharsets.UTF_8);
            JsonElement parsed = new JsonParser().parse(json);
            if (!parsed.isJsonObject()) {
                return;
            }

            JsonObject root = parsed.getAsJsonObject();
            if (!root.has("modules") || !root.get("modules").isJsonObject()) {
                return;
            }

            JsonObject modules = root.getAsJsonObject("modules");
            for (ClientModule module : ModuleRegistry.getModules()) {
                if (!modules.has(module.getName()) || !modules.get(module.getName()).isJsonObject()) {
                    continue;
                }

                JsonObject moduleData = modules.getAsJsonObject(module.getName());
                if (moduleData.has("enabled")) {
                    module.setEnabled(moduleData.get("enabled").getAsBoolean());
                }
                if (moduleData.has("keyCode")) {
                    module.setKeyCode(moduleData.get("keyCode").getAsInt());
                }

                if (!moduleData.has("settings") || !moduleData.get("settings").isJsonObject()) {
                    continue;
                }

                JsonObject settings = moduleData.getAsJsonObject("settings");
                for (ClientSetting setting : module.getSettings()) {
                    if (!settings.has(setting.getName())) {
                        continue;
                    }

                    JsonElement value = settings.get(setting.getName());
                    if (setting instanceof ClientSetting.BooleanValue) {
                        ((ClientSetting.BooleanValue) setting).setValue(value.getAsBoolean());
                    } else if (setting instanceof ClientSetting.NumberValue) {
                        ((ClientSetting.NumberValue) setting).setValue(value.getAsDouble());
                    } else if (setting instanceof ClientSetting.ModeValue) {
                        ((ClientSetting.ModeValue) setting).setIndex(value.getAsInt());
                    }
                }
            }
        } catch (Exception exception) {
            System.err.println("[KOLYAHVH] Could not load config: " + exception.getMessage());
        }
    }
}

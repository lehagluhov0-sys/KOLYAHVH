package dev.kolyahvh.client;

import dev.kolyahvh.client.config.ClientConfig;
import dev.kolyahvh.client.gui.ClickGuiScreen;
import dev.kolyahvh.client.module.ClientModule;
import dev.kolyahvh.client.module.ModuleRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.IdentityHashMap;
import java.util.Map;

public final class KolyaClient implements ClientModInitializer {
    public static final String MOD_ID = "kolyahvh";
    public static final String VERSION = "0.1.0";

    private static KeyBinding openGuiKey;
    private static final Map<ClientModule, Boolean> KEY_STATES =
            new IdentityHashMap<ClientModule, Boolean>();

    @Override
    public void onInitializeClient() {
        ModuleRegistry.init();
        ClientConfig.load();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.kolyahvh.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.kolyahvh"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.openScreen(new ClickGuiScreen());
                }
            }

            if (client.currentScreen != null) {
                return;
            }

            long window = client.getWindow().getHandle();
            boolean changed = false;
            for (ClientModule module : ModuleRegistry.getModules()) {
                int keyCode = module.getKeyCode();
                if (keyCode < 0) {
                    KEY_STATES.put(module, false);
                    continue;
                }

                boolean down = GLFW.glfwGetKey(window, keyCode) == GLFW.GLFW_PRESS;
                boolean wasDown = Boolean.TRUE.equals(KEY_STATES.get(module));
                if (down && !wasDown) {
                    module.toggle();
                    changed = true;
                }
                KEY_STATES.put(module, down);
            }

            if (changed) {
                ClientConfig.save();
            }
        });
    }

    public static void saveConfig() {
        ClientConfig.save();
    }
}

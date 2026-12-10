package dev.kolyahvh.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Registry for visual and interface-only settings.
 *
 * These entries are UI placeholders: toggling them changes the ClickGUI state
 * and saved configuration only. They do not automate or alter gameplay actions.
 */
public final class ModuleRegistry {
    private static final List<ClientModule> MODULES = new ArrayList<ClientModule>();
    private static boolean initialized;

    private ModuleRegistry() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        MODULES.add(new ClientModule("Watermark", "Логотип и подпись клиента", ModuleCategory.INTERFACE)
                .addMode("Style", "Gradient", "Minimal", "Mono")
                .addBoolean("Show version", true));

        MODULES.add(new ClientModule("Array List", "Список элементов интерфейса", ModuleCategory.INTERFACE)
                .addMode("Alignment", "Right", "Left")
                .addNumber("Opacity", 30.0D, 100.0D, 5.0D, 85.0D));

        MODULES.add(new ClientModule("Notifications", "Всплывающие уведомления интерфейса", ModuleCategory.INTERFACE)
                .addNumber("Duration", 1.0D, 5.0D, 0.5D, 2.5D)
                .addBoolean("Sound", false));

        MODULES.add(new ClientModule("Compact Layout", "Расстояния между панелями", ModuleCategory.INTERFACE)
                .addNumber("Spacing", 4.0D, 16.0D, 1.0D, 8.0D));

        MODULES.add(new ClientModule("FPS Counter", "Вид счётчика кадров в макете HUD", ModuleCategory.RENDER)
                .addBoolean("Show label", true)
                .addMode("Format", "FPS 240", "240 FPS"));

        MODULES.add(new ClientModule("Coordinates", "Формат строки координат", ModuleCategory.RENDER)
                .addMode("Format", "XYZ", "X / Y / Z", "Compact")
                .addBoolean("Show label", true));

        MODULES.add(new ClientModule("Time Display", "Вид часов на экране", ModuleCategory.RENDER)
                .addMode("Format", "24-hour", "12-hour")
                .addBoolean("Show seconds", false));

        MODULES.add(new ClientModule("World Clock", "Демонстрационный индикатор времени", ModuleCategory.WORLD)
                .addMode("Style", "Digital", "Minimal", "Text"));

        MODULES.add(new ClientModule("Menu Blur", "Визуальный эффект фона меню", ModuleCategory.MISC)
                .addNumber("Intensity", 0.0D, 20.0D, 1.0D, 10.0D));

        MODULES.add(new ClientModule("UI Feedback", "Подсветка действий интерфейса", ModuleCategory.MISC)
                .addBoolean("Action highlight", true));
    }

    public static List<ClientModule> getModules() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<ClientModule> getModules(ModuleCategory category) {
        List<ClientModule> result = new ArrayList<ClientModule>();
        for (ClientModule module : MODULES) {
            if (module.getCategory() == category) {
                result.add(module);
            }
        }
        return result;
    }

    public static ClientModule getByName(String name) {
        for (ClientModule module : MODULES) {
            if (module.getName().equals(name)) {
                return module;
            }
        }
        return null;
    }
}

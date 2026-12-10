package dev.kolyahvh.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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

        MODULES.add(new ClientModule("Aim Assist", "Настройки наведения", ModuleCategory.COMBAT)
                .addNumber("Range", 1.0D, 6.0D, 0.1D, 3.5D)
                .addNumber("FOV", 10.0D, 180.0D, 1.0D, 90.0D)
                .addBoolean("Players only", true));

        MODULES.add(new ClientModule("Trigger Assist", "Параметры вспомогательного клика", ModuleCategory.COMBAT)
                .addNumber("CPS", 1.0D, 20.0D, 1.0D, 8.0D)
                .addBoolean("Players only", true));

        MODULES.add(new ClientModule("Velocity", "Параметры обработки отбрасывания", ModuleCategory.COMBAT)
                .addNumber("Horizontal", 0.0D, 100.0D, 1.0D, 80.0D)
                .addNumber("Vertical", 0.0D, 100.0D, 1.0D, 80.0D));

        MODULES.add(new ClientModule("Sprint", "Настройки бега", ModuleCategory.MOVEMENT)
                .addBoolean("Keep sprint", true)
                .addMode("Mode", "Legit", "Omni"));

        MODULES.add(new ClientModule("Safe Walk", "Настройки движения у края блоков", ModuleCategory.MOVEMENT)
                .addBoolean("Sneak at edge", true));

        MODULES.add(new ClientModule("Step", "Высота автоматического шага", ModuleCategory.MOVEMENT)
                .addNumber("Height", 0.5D, 2.5D, 0.1D, 1.0D));

        MODULES.add(new ClientModule("Auto Tool", "Выбор инструмента", ModuleCategory.PLAYER)
                .addBoolean("Only best tool", true)
                .addMode("Switch", "Silent", "Visible"));

        MODULES.add(new ClientModule("Full Bright", "Параметры яркости", ModuleCategory.RENDER)
                .addNumber("Brightness", 1.0D, 16.0D, 0.5D, 12.0D));

        MODULES.add(new ClientModule("Player ESP", "Визуальные параметры игроков", ModuleCategory.RENDER)
                .addNumber("Distance", 8.0D, 128.0D, 1.0D, 64.0D)
                .addBoolean("Show names", true)
                .addBoolean("Show invisible", false));

        MODULES.add(new ClientModule("HUD", "Экранные элементы клиента", ModuleCategory.RENDER)
                .addBoolean("Watermark", true)
                .addBoolean("Array list", true)
                .addBoolean("Coordinates", false));

        MODULES.add(new ClientModule("Time Changer", "Вариант отображения времени", ModuleCategory.WORLD)
                .addMode("Time", "Day", "Sunset", "Night"));

        MODULES.add(new ClientModule("Notifications", "Уведомления интерфейса", ModuleCategory.MISC)
                .addBoolean("Module notifications", true)
                .addBoolean("Sound", false));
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

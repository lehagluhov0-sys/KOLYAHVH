package fun.enoughvisuals.systems.modules.modules.visual;

import fun.enoughvisuals.systems.modules.Module;
import fun.enoughvisuals.systems.modules.api.Category;
import fun.enoughvisuals.systems.modules.api.Register;
import fun.enoughvisuals.systems.modules.settings.SliderSetting;

/**
 * Moves the first-person fire overlay down without removing it.
 * Adapted from the ZeroVisual 1.21.4 implementation for the EnoughVisuals
 * module framework.
 */
@Register(
        name = "Low Fire",
        id = "low_fire",
        description = "Опускает огненный оверлей от лица игрока",
        category = Category.VISUAL
)
public final class LowFire extends Module {
    private static LowFire INSTANCE;

    public final SliderSetting offset = add(new SliderSetting(
            "Смещение",
            "offset",
            "Насколько опустить огонь",
            0.3,
            0.05,
            0.6,
            0.05
    ));

    public LowFire() {
        INSTANCE = this;
    }

    public static LowFire getInstance() {
        return INSTANCE;
    }
}

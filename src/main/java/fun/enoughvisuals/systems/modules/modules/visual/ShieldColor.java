package fun.enoughvisuals.systems.modules.modules.visual;

import fun.enoughvisuals.systems.modules.Module;
import fun.enoughvisuals.systems.modules.api.Category;
import fun.enoughvisuals.systems.modules.api.Register;
import fun.enoughvisuals.systems.modules.settings.ColorSetting;
import fun.enoughvisuals.systems.modules.settings.SliderSetting;

@Register(name = "ShieldColor", id = "shield_color", description = "Меняет оттенок щита в руке от первого лица", category = Category.VISUAL)
public final class ShieldColor extends Module {
    private static ShieldColor INSTANCE;

    public final ColorSetting color = add(new ColorSetting(
            "Цвет", "color", "Цветовой оттенок щита", 0xFF9B5CFF
    ));
    public final SliderSetting strength = add(new SliderSetting(
            "Сила", "strength", "Интенсивность цветного оттенка",
            0.75, 0.05, 1.0, 0.05
    ));

    public ShieldColor() {
        INSTANCE = this;
    }

    public static ShieldColor active() {
        return INSTANCE != null && INSTANCE.isEnabled() ? INSTANCE : null;
    }
}

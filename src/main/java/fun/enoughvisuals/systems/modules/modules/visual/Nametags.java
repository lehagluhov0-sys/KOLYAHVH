package fun.enoughvisuals.systems.modules.modules.visual;

import fun.enoughvisuals.systems.modules.Module;
import fun.enoughvisuals.systems.modules.api.Category;
import fun.enoughvisuals.systems.modules.api.Register;
import fun.enoughvisuals.systems.modules.settings.BooleanSetting;
import fun.enoughvisuals.systems.modules.settings.ColorSetting;

@Register(name = "Nametags", id = "nametags", description = "Настраивает оформление стандартных имён игроков", category = Category.VISUAL)
public final class Nametags extends Module {
    private static Nametags INSTANCE;

    public final BooleanSetting icon = add(new BooleanSetting(
            "Значок", "icon", "Добавлять декоративный символ перед именем", true
    ));
    public final BooleanSetting colorize = add(new BooleanSetting(
            "Цвет имени", "colorize", "Окрашивать имя выбранным цветом", true
    ));
    public final ColorSetting color = add(new ColorSetting(
            "Цвет", "color", "Цвет имени и декоративного символа", 0xFFB36BFF
    ));

    public Nametags() {
        INSTANCE = this;
        color.visibleWhen(colorize::get);
    }

    public static Nametags active() {
        return INSTANCE != null && INSTANCE.isEnabled() ? INSTANCE : null;
    }
}

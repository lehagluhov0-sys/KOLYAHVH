package fun.enoughvisuals.systems.modules.modules.visual;

import com.mojang.blaze3d.systems.RenderSystem;
import fun.enoughvisuals.systems.modules.Module;
import fun.enoughvisuals.systems.modules.api.Category;
import fun.enoughvisuals.systems.modules.api.Register;
import fun.enoughvisuals.systems.modules.modules.client.CustomTheme;
import fun.enoughvisuals.systems.modules.settings.BooleanSetting;
import fun.enoughvisuals.systems.modules.settings.ColorSetting;
import fun.enoughvisuals.systems.modules.settings.SliderSetting;

/** Client-side tint for the vanilla enchantment glint. */
@Register(
        name = "Glint Color",
        id = "glint_color",
        description = "Меняет цвет зачарованного блеска предметов и брони",
        category = Category.VISUAL
)
public final class GlintColor extends Module {
    private static final float TEX_R = 157f / 249f;
    private static final float TEX_G = 80f / 249f;
    private static GlintColor INSTANCE;
    private boolean applied;

    public final BooleanSetting useAccent = add(new BooleanSetting(
            "Цвет темы", "use_accent", "Использовать акцентный цвет интерфейса", true
    ));
    public final ColorSetting color = add(new ColorSetting(
            "Свой цвет", "color", "Цвет зачарованного блеска", 0xFF9B5CFF
    ));
    public final SliderSetting brightness = add(new SliderSetting(
            "Яркость", "brightness", "Яркость цветного блеска", 1.0, 0.3, 1.8, 0.05
    ));
    public final BooleanSetting rainbow = add(new BooleanSetting(
            "Радуга", "rainbow", "Плавно менять цвет блеска", false
    ));

    public GlintColor() {
        INSTANCE = this;
        color.visibleWhen(() -> !useAccent.get() && !rainbow.get());
    }

    public static GlintColor active() {
        return INSTANCE != null && INSTANCE.isEnabled() ? INSTANCE : null;
    }

    public void apply() {
        int argb;
        if (rainbow.get()) {
            float hue = (System.currentTimeMillis() % 6000L) / 6000.0f;
            argb = java.awt.Color.HSBtoRGB(hue, 0.82f, 1.0f);
        } else {
            argb = useAccent.get() ? CustomTheme.hudAccent() : color.get();
        }

        float r = ((argb >> 16) & 0xFF) / 255.0f;
        float g = ((argb >> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;
        float gain = brightness.get().floatValue();

        RenderSystem.setShaderColor(
                Math.min(1.0f, r / TEX_R * gain),
                Math.min(1.0f, g / TEX_G * gain),
                Math.min(1.0f, b * gain),
                1.0f
        );
        applied = true;
    }

    public void reset() {
        if (!applied) return;
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        applied = false;
    }

    public static void resetActive() {
        if (INSTANCE != null) INSTANCE.reset();
    }

    @Override
    protected void onDisable() {
        reset();
    }
}

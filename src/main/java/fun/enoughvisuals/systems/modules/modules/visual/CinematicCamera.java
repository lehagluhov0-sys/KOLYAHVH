package fun.enoughvisuals.systems.modules.modules.visual;

import fun.enoughvisuals.systems.modules.Module;
import fun.enoughvisuals.systems.modules.api.Category;
import fun.enoughvisuals.systems.modules.api.Register;
import fun.enoughvisuals.systems.modules.settings.SliderSetting;

/**
 * Adds adjustable cinematic smoothing to the vanilla smooth-camera input.
 * Adapted from the ZeroVisual 1.21.4 implementation for the EnoughVisuals
 * module framework.
 */
@Register(
        name = "Cinematic Camera",
        id = "cinematic_camera",
        description = "Плавное сглаживание движения мыши для записи видео",
        category = Category.VISUAL
)
public final class CinematicCamera extends Module {
    private static CinematicCamera INSTANCE;
    private boolean previousSmoothCamera;

    public final SliderSetting smoothness = add(new SliderSetting(
            "Плавность",
            "smoothness",
            "Сила сглаживания движения камеры",
            1.0,
            0.3,
            4.0,
            0.1
    ));

    public CinematicCamera() {
        INSTANCE = this;
    }

    @Override
    protected void onEnable() {
        previousSmoothCamera = mc.options.smoothCameraEnabled;
        mc.options.smoothCameraEnabled = true;
    }

    @Override
    public void onTick() {
        if (!mc.options.smoothCameraEnabled) {
            mc.options.smoothCameraEnabled = true;
        }
    }

    @Override
    protected void onDisable() {
        mc.options.smoothCameraEnabled = previousSmoothCamera;
    }

    public static double smoothingTime(double time) {
        CinematicCamera module = INSTANCE;
        if (module == null || !module.isEnabled()) {
            return time;
        }
        return time / module.smoothness.get();
    }
}

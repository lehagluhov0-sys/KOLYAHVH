package fun.enoughvisuals.systems.modules.modules.utils;

import fun.enoughvisuals.systems.modules.Module;
import fun.enoughvisuals.systems.modules.api.Category;
import fun.enoughvisuals.systems.modules.api.Register;
import fun.enoughvisuals.systems.modules.settings.BooleanSetting;
import fun.enoughvisuals.systems.modules.settings.SliderSetting;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.particle.ParticlesMode;

@Register(
        name = "Optimization",
        id = "optimization",
        description = "Комплексная оптимизация клиента и плавности кадров",
        category = Category.UTILS
)
public final class Optimization extends Module {
    private static Optimization instance;

    public final BooleanSetting minecraftSettings = add(new BooleanSetting(
            "Настройки Minecraft", "minecraft_settings", "Применяет быстрые встроенные настройки графики", true));
    public final SliderSetting chunkDistance = add(new SliderSetting(
            "Прогрузка чанков", "chunk_distance", "Дальность прорисовки при активной оптимизации",
            8, 2, 32, 1, " чанков"));
    public final BooleanSetting fastGraphics = add(new BooleanSetting(
            "Быстрая графика", "fast_graphics", "Отключает AO и включает быстрый режим графики", true));
    public final BooleanSetting minimalParticles = add(new BooleanSetting(
            "Минимум частиц", "minimal_particles", "Уменьшает количество ванильных частиц", true));
    public final BooleanSetting limitParticles = add(new BooleanSetting(
            "Лимит частиц", "limit_particles", "Ограничивает дальность и число частиц за тик", true));
    public final SliderSetting particleDistance = add(new SliderSetting(
            "Дистанция частиц", "particle_distance", "Максимальная дистанция создания частиц",
            32, 8, 128, 4, " блоков"));
    public final SliderSetting particleCap = add(new SliderSetting(
            "Потолок частиц", "particle_cap", "Максимум новых частиц за игровой тик",
            1500, 100, 5000, 100));
    public final BooleanSetting simpleLeaves = add(new BooleanSetting(
            "Упрощённая листва", "simple_leaves", "Не рисует внутренние грани соседних листьев", true));
    public final SliderSetting entityDistance = add(new SliderSetting(
            "Дистанция сущностей", "entity_distance", "Множитель встроенной дистанции сущностей",
            50, 50, 100, 5, "%"));

    private Integer originalViewDistance;
    private Boolean originalAo;
    private GraphicsMode originalGraphicsMode;
    private ParticlesMode originalParticlesMode;
    private Double originalEntityDistance;

    private int tickCounter;
    private int currentParticleCount;

    public Optimization() {
        instance = this;
        chunkDistance.visibleWhen(minecraftSettings::get);
        fastGraphics.visibleWhen(minecraftSettings::get);
        minimalParticles.visibleWhen(minecraftSettings::get);
        simpleLeaves.visibleWhen(minecraftSettings::get);
        entityDistance.visibleWhen(minecraftSettings::get);
        particleDistance.visibleWhen(limitParticles::get);
        particleCap.visibleWhen(limitParticles::get);
    }

    @Override
    protected void onEnable() {
        instance = this;
        tickCounter = 0;
        currentParticleCount = 0;
        if (minecraftSettings.get()) applyMinecraftSettings();
    }

    @Override
    protected void onDisable() {
        restoreOptions();
    }

    @Override
    public void onTick() {
        tickCounter++;
        currentParticleCount = 0;

        if (minecraftSettings.get()) {
            if (tickCounter % 20 == 0) applyMinecraftSettings();
        } else {
            restoreOptions();
        }
    }

    public static boolean shouldSpawnParticle(double x, double y, double z) {
        Optimization optimization = instance;
        if (optimization == null || !optimization.isEnabled() || !optimization.limitParticles.get()) return true;
        if (mc.player == null) return true;
        double maxDistance = optimization.particleDistance.get();
        if (mc.player.squaredDistanceTo(x, y, z) > maxDistance * maxDistance) return false;
        if (optimization.currentParticleCount >= optimization.particleCap.get().intValue()) return false;
        optimization.currentParticleCount++;
        return true;
    }

    public static boolean useSimpleLeaves() {
        Optimization optimization = instance;
        return optimization != null && optimization.isEnabled()
                && optimization.minecraftSettings.get() && optimization.simpleLeaves.get();
    }

    private void captureOriginalOptions() {
        if (mc.options == null) return;
        if (originalViewDistance == null) originalViewDistance = mc.options.getViewDistance().getValue();
        if (originalAo == null) originalAo = mc.options.getAo().getValue();
        if (originalGraphicsMode == null) originalGraphicsMode = mc.options.getGraphicsMode().getValue();
        if (originalParticlesMode == null) originalParticlesMode = mc.options.getParticles().getValue();
        if (originalEntityDistance == null) originalEntityDistance = mc.options.getEntityDistanceScaling().getValue();
    }

    private void applyMinecraftSettings() {
        if (mc.options == null || !minecraftSettings.get()) return;
        captureOriginalOptions();
        boolean reloadRenderer = false;

        int viewDistance = chunkDistance.get().intValue();
        if (mc.options.getViewDistance().getValue() != viewDistance) {
            mc.options.getViewDistance().setValue(viewDistance);
            reloadRenderer = true;
        }
        if (fastGraphics.get()) {
            if (mc.options.getAo().getValue()) mc.options.getAo().setValue(false);
            if (mc.options.getGraphicsMode().getValue() != GraphicsMode.FAST) {
                mc.options.getGraphicsMode().setValue(GraphicsMode.FAST);
                reloadRenderer = true;
            }
        }
        if (minimalParticles.get() && mc.options.getParticles().getValue() != ParticlesMode.MINIMAL) {
            mc.options.getParticles().setValue(ParticlesMode.MINIMAL);
        }
        double distanceScale = entityDistance.get() / 100.0;
        if (Math.abs(mc.options.getEntityDistanceScaling().getValue() - distanceScale) > 0.001) {
            mc.options.getEntityDistanceScaling().setValue(distanceScale);
        }

        if (reloadRenderer && mc.worldRenderer != null) mc.worldRenderer.reload();
    }

    private void restoreOptions() {
        if (mc.options == null) return;
        boolean reloadRenderer = false;
        if (originalViewDistance != null) {
            mc.options.getViewDistance().setValue(originalViewDistance);
            reloadRenderer = true;
        }
        if (originalAo != null) mc.options.getAo().setValue(originalAo);
        if (originalGraphicsMode != null) {
            mc.options.getGraphicsMode().setValue(originalGraphicsMode);
            reloadRenderer = true;
        }
        if (originalParticlesMode != null) mc.options.getParticles().setValue(originalParticlesMode);
        if (originalEntityDistance != null) mc.options.getEntityDistanceScaling().setValue(originalEntityDistance);
        if (reloadRenderer && mc.worldRenderer != null) mc.worldRenderer.reload();

        originalViewDistance = null;
        originalAo = null;
        originalGraphicsMode = null;
        originalParticlesMode = null;
        originalEntityDistance = null;
    }
}

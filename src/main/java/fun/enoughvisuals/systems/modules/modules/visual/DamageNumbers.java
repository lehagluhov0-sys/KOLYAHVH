package fun.enoughvisuals.systems.modules.modules.visual;

import fun.enoughvisuals.systems.modules.Module;
import fun.enoughvisuals.systems.modules.api.Category;
import fun.enoughvisuals.systems.modules.api.Register;
import fun.enoughvisuals.systems.modules.settings.BooleanSetting;
import fun.enoughvisuals.systems.modules.settings.SliderSetting;
import fun.enoughvisuals.systems.modules.modules.client.CustomTheme;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.WeakHashMap;

/**
 * Floating health-change numbers above living entities.
 * Adapted from the ZeroVisual 1.21.4 implementation to the EnoughVisuals
 * module framework and theme system.
 */
@Register(
        name = "Damage Numbers",
        id = "damage_numbers",
        description = "Показывает всплывающие числа при изменении здоровья",
        category = Category.VISUAL
)
public final class DamageNumbers extends Module {
    private static final long LIFETIME_MS = 1100L;
    private static DamageNumbers INSTANCE;

    public final BooleanSetting healing = add(new BooleanSetting(
            "Лечение",
            "healing",
            "Показывать положительные изменения здоровья",
            true
    ));
    public final BooleanSetting self = add(new BooleanSetting(
            "Игрок",
            "self",
            "Показывать изменения здоровья собственного персонажа",
            false
    ));
    public final SliderSetting scale = add(new SliderSetting(
            "Масштаб",
            "scale",
            "Размер всплывающих чисел",
            1.0,
            0.5,
            2.0,
            0.1
    ));

    private final Map<LivingEntity, Float> lastHealth = new WeakHashMap<>();
    private final List<DamageNumber> numbers = new ArrayList<>();
    private final Random random = new Random();

    private record DamageNumber(Vec3d position, float amount, long startTime) {
    }

    public DamageNumbers() {
        INSTANCE = this;
    }

    public static void renderInWorld(WorldRenderContext context) {
        DamageNumbers module = INSTANCE;
        if (module == null || !module.isEnabled() || mc.player == null || mc.world == null
                || context == null || context.camera() == null) {
            return;
        }
        module.render(context);
    }

    @Override
    public void onTick() {
        if (mc.world == null || mc.player == null) {
            lastHealth.clear();
            return;
        }

        for (Entity entity : mc.world.getEntities()) {
            if (!(entity instanceof LivingEntity living)
                    || (living == mc.player && !self.get())
                    || living.squaredDistanceTo(mc.player) > 32.0 * 32.0) {
                continue;
            }

            float health = living.getHealth() + living.getAbsorptionAmount();
            Float previous = lastHealth.put(living, health);
            if (previous == null) {
                continue;
            }

            float diff = health - previous;
            if (diff < -0.01f || (healing.get() && diff > 0.49f)) {
                Vec3d position = living.getPos().add(
                        (random.nextDouble() - 0.5) * living.getWidth(),
                        living.getHeight() + 0.2,
                        (random.nextDouble() - 0.5) * living.getWidth()
                );
                numbers.add(new DamageNumber(position, diff, System.currentTimeMillis()));
            }
        }
    }

    private void render(WorldRenderContext context) {
        if (numbers.isEmpty()) {
            return;
        }

        Vec3d camera = context.camera().getPos();
        long now = System.currentTimeMillis();
        VertexConsumerProvider.Immediate consumers = mc.getBufferBuilders().getEntityVertexConsumers();
        TextRenderer renderer = mc.textRenderer;

        Iterator<DamageNumber> iterator = numbers.iterator();
        while (iterator.hasNext()) {
            DamageNumber number = iterator.next();
            float t = (now - number.startTime()) / (float) LIFETIME_MS;
            if (t >= 1.0f) {
                iterator.remove();
                continue;
            }

            float rise = (1.0f - (1.0f - t) * (1.0f - t)) * 0.7f;
            float pop = t < 0.15f
                    ? 0.6f + t / 0.15f * 0.6f
                    : 1.2f - (t - 0.15f) * 0.3f;
            float textScale = 0.025f * scale.get().floatValue() * pop;
            float alpha = t > 0.6f ? 1.0f - (t - 0.6f) / 0.4f : 1.0f;

            boolean damage = number.amount() < 0.0f;
            String label = String.format(
                    Locale.ROOT,
                    damage ? "%.1f" : "+%.1f",
                    Math.abs(number.amount())
            );

            int baseColor = damage
                    ? lerpColor(CustomTheme.hudAccentLight(), 0xFFFF4D5E,
                            Math.min(1.0f, Math.abs(number.amount()) / 8.0f))
                    : 0xFF5CFF8A;
            int color = withAlpha(baseColor, Math.max(0.05f, alpha));

            Text text = Text.literal(label);
            Matrix4f matrix = new Matrix4f()
                    .translate(
                            (float) (number.position().x - camera.x),
                            (float) (number.position().y - camera.y) + rise,
                            (float) (number.position().z - camera.z)
                    )
                    .rotate(context.camera().getRotation())
                    .scale(textScale, -textScale, textScale);

            renderer.draw(
                    text,
                    -renderer.getWidth(text) / 2.0f,
                    0.0f,
                    color,
                    true,
                    matrix,
                    consumers,
                    TextRenderer.TextLayerType.NORMAL,
                    0,
                    LightmapTextureManager.MAX_LIGHT_COORDINATE
            );
        }

        consumers.draw();
    }

    private static int lerpColor(int from, int to, float amount) {
        float t = Math.max(0.0f, Math.min(1.0f, amount));
        int a = (from >>> 24) & 0xFF;
        int r = (from >>> 16) & 0xFF;
        int g = (from >>> 8) & 0xFF;
        int b = from & 0xFF;
        int ta = (to >>> 24) & 0xFF;
        int tr = (to >>> 16) & 0xFF;
        int tg = (to >>> 8) & 0xFF;
        int tb = to & 0xFF;
        return (mix(a, ta, t) << 24) | (mix(r, tr, t) << 16)
                | (mix(g, tg, t) << 8) | mix(b, tb, t);
    }

    private static int mix(int from, int to, float t) {
        return Math.round(from + (to - from) * t);
    }

    private static int withAlpha(int color, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(255.0f * alpha)));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    @Override
    protected void onDisable() {
        lastHealth.clear();
        numbers.clear();
    }
}

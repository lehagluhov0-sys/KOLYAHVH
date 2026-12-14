package fun.enoughvisuals.systems.modules.modules.visual;

import fun.enoughvisuals.systems.modules.Module;
import fun.enoughvisuals.systems.modules.api.Category;
import fun.enoughvisuals.systems.modules.api.Register;
import fun.enoughvisuals.systems.modules.settings.SliderSetting;
import net.minecraft.screen.slot.Slot;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Enlarges the item hovered in an inventory.
 * Adapted from the ZeroVisual 1.21.4 implementation for the EnoughVisuals
 * module framework.
 */
@Register(
        name = "Item Zoom",
        id = "item_zoom",
        description = "Увеличивает предмет под курсором в инвентаре",
        category = Category.VISUAL
)
public final class ItemZoom extends Module {
    private static ItemZoom INSTANCE;
    private final Map<Slot, Float> animatedScales = new WeakHashMap<>();

    public final SliderSetting scale = add(new SliderSetting(
            "Масштаб",
            "scale",
            "Размер предмета под курсором",
            1.3,
            1.1,
            1.6,
            0.05
    ));

    public ItemZoom() {
        INSTANCE = this;
    }

    public static ItemZoom getInstance() {
        return INSTANCE;
    }

    public float scaleFor(Slot slot, boolean hovered) {
        if (!isEnabled() || slot == null || !slot.hasStack() && hovered) {
            return 1.0f;
        }

        float current = animatedScales.getOrDefault(slot, 1.0f);
        float target = hovered ? scale.get().floatValue() : 1.0f;
        current += (target - current) * 0.35f;

        if (!hovered && Math.abs(current - 1.0f) < 0.005f) {
            animatedScales.remove(slot);
            return 1.0f;
        }

        animatedScales.put(slot, current);
        return current;
    }

    @Override
    protected void onDisable() {
        animatedScales.clear();
    }
}

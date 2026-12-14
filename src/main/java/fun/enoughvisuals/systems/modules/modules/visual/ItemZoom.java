package fun.enoughvisuals.systems.modules.modules.visual;

import fun.enoughvisuals.systems.modules.Module;
import fun.enoughvisuals.systems.modules.api.Category;
import fun.enoughvisuals.systems.modules.api.Register;
import fun.enoughvisuals.systems.modules.settings.SliderSetting;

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

    public float scaleForHoveredItem() {
        return isEnabled() ? scale.get().floatValue() : 1.0f;
    }
}

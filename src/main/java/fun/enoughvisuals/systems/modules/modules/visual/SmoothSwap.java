package fun.enoughvisuals.systems.modules.modules.visual;

import fun.enoughvisuals.systems.modules.Module;
import fun.enoughvisuals.systems.modules.api.Category;
import fun.enoughvisuals.systems.modules.api.Register;
import fun.enoughvisuals.systems.modules.settings.SliderSetting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

import java.util.ArrayList;
import java.util.List;

/**
 * Animates item stacks moving between inventory slots.
 * Adapted from the ZeroVisual 1.21.4 implementation for the EnoughVisuals
 * module framework.
 */
@Register(
        name = "Smooth Swap",
        id = "smooth_swap",
        description = "Плавно анимирует перемещение предметов между слотами",
        category = Category.VISUAL
)
public final class SmoothSwap extends Module {
    private static SmoothSwap INSTANCE;

    public final SliderSetting duration = add(new SliderSetting(
            "Длительность",
            "duration",
            "Продолжительность анимации перемещения",
            160,
            60,
            400,
            10,
            " мс"
    ));

    private record Change(int slot, ItemStack stack) {
    }

    private record Flight(ItemStack stack, Slot from, Slot to, long start) {
    }

    private ScreenHandler currentHandler;
    private ItemStack[] previousStacks;
    private final List<Flight> flights = new ArrayList<>();

    public SmoothSwap() {
        INSTANCE = this;
    }

    public static SmoothSwap getInstance() {
        return INSTANCE;
    }

    public void update(ScreenHandler handler) {
        if (!isEnabled() || handler == null) {
            return;
        }

        List<Slot> slots = handler.slots;
        if (handler != currentHandler || previousStacks == null || previousStacks.length != slots.size()) {
            currentHandler = handler;
            flights.clear();
            snapshot(slots);
            return;
        }

        List<Change> lost = new ArrayList<>();
        List<Change> gained = new ArrayList<>();

        for (int i = 0; i < slots.size(); i++) {
            ItemStack before = previousStacks[i];
            ItemStack now = slots.get(i).getStack();

            if (ItemStack.areEqual(before, now)) {
                continue;
            }

            boolean sameItem = ItemStack.areItemsAndComponentsEqual(before, now);
            if (!before.isEmpty() && (!sameItem || now.getCount() < before.getCount())) {
                int count = sameItem ? before.getCount() - now.getCount() : before.getCount();
                lost.add(new Change(i, before.copyWithCount(count)));
            }
            if (!now.isEmpty() && (!sameItem || now.getCount() > before.getCount())) {
                int count = sameItem ? now.getCount() - before.getCount() : now.getCount();
                gained.add(new Change(i, now.copyWithCount(count)));
            }
        }

        // Avoid animating large container refreshes or inventory sorting bursts.
        if (!gained.isEmpty() && lost.size() + gained.size() <= 24) {
            long now = System.currentTimeMillis();
            for (Change gain : gained) {
                for (Change loss : lost) {
                    if (loss.slot() != gain.slot()
                            && ItemStack.areItemsAndComponentsEqual(loss.stack(), gain.stack())) {
                        flights.add(new Flight(
                                gain.stack(),
                                slots.get(loss.slot()),
                                slots.get(gain.slot()),
                                now
                        ));
                        break;
                    }
                }
            }
        }

        snapshot(slots);
    }

    private void snapshot(List<Slot> slots) {
        previousStacks = new ItemStack[slots.size()];
        for (int i = 0; i < slots.size(); i++) {
            previousStacks[i] = slots.get(i).getStack().copy();
        }
    }

    public boolean hides(Slot slot) {
        if (!isEnabled()) {
            return false;
        }
        for (Flight flight : flights) {
            if (flight.to() == slot) {
                return true;
            }
        }
        return false;
    }

    public void render(DrawContext context) {
        if (!isEnabled()) {
            return;
        }

        long now = System.currentTimeMillis();
        float durationMs = Math.max(1.0f, duration.get().floatValue());
        flights.removeIf(flight -> now - flight.start() >= durationMs);

        for (Flight flight : flights) {
            float t = Math.max(0.0f, Math.min(1.0f, (now - flight.start()) / durationMs));
            float eased = 1.0f - (1.0f - t) * (1.0f - t) * (1.0f - t);
            float x = flight.from().x + (flight.to().x - flight.from().x) * eased;
            float y = flight.from().y + (flight.to().y - flight.from().y) * eased;

            context.getMatrices().push();
            context.getMatrices().translate(x, y, 250.0);
            context.drawItem(flight.stack(), 0, 0);
            context.drawStackOverlay(mc.textRenderer, flight.stack(), 0, 0);
            context.getMatrices().pop();
        }
    }

    @Override
    protected void onDisable() {
        flights.clear();
        previousStacks = null;
        currentHandler = null;
    }
}

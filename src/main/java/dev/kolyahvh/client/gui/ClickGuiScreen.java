package dev.kolyahvh.client.gui;

import dev.kolyahvh.client.KolyaClient;
import dev.kolyahvh.client.module.ClientModule;
import dev.kolyahvh.client.module.ClientSetting;
import dev.kolyahvh.client.module.ModuleCategory;
import dev.kolyahvh.client.module.ModuleRegistry;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Locale;

public final class ClickGuiScreen extends Screen {
    private static final int MAIN_W = 420;
    private static final int MAIN_H = 316;
    private static final int SETTINGS_W = 210;
    private static final int HEADER_H = 38;
    private static final int SIDEBAR_W = 122;
    private static final int MODULE_ROW_H = 38;
    private static final int SETTING_ROW_H = 34;

    private static final int C_OVERLAY = 0x99000000;
    private static final int C_PANEL = 0xF3100E1A;
    private static final int C_PANEL_ALT = 0xF91B1729;
    private static final int C_PANEL_HOVER = 0xFF28233E;
    private static final int C_BORDER = 0xFF3B3654;
    private static final int C_ACCENT = 0xFFC6A7FF;
    private static final int C_ACCENT_DARK = 0xFF8061DF;
    private static final int C_TEXT = 0xFFF5F2FF;
    private static final int C_MUTED = 0xFFAAA5BD;
    private static final int C_GREEN = 0xFF79D8B2;
    private static final int C_RED = 0xFF777188;

    private ModuleCategory selectedCategory = ModuleCategory.INTERFACE;
    private ClientModule settingsModule;
    private ClientSetting.NumberValue draggingSetting;
    private boolean waitingForBind;
    private int moduleScroll;

    public ClickGuiScreen() {
        super(new LiteralText("KOLYAHVH ClickGUI"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private int groupWidth() {
        return MAIN_W + (settingsModule == null ? 0 : SETTINGS_W + 8);
    }

    private int mainX() {
        return Math.max(6, (width - groupWidth()) / 2);
    }

    private int mainY() {
        return Math.max(6, (height - MAIN_H) / 2);
    }

    private int settingsX() {
        int x = mainX() + MAIN_W + 8;
        if (x + SETTINGS_W > width - 6) {
            x = mainX() - SETTINGS_W - 8;
        }
        return Math.max(4, x);
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        fill(matrices, 0, 0, width, height, C_OVERLAY);
        drawAmbient(matrices);

        int x = mainX();
        int y = mainY();

        drawPanel(matrices, x, y, MAIN_W, MAIN_H, C_PANEL);
        drawMainHeader(matrices, x, y);
        drawCategories(matrices, x, y, mouseX, mouseY);
        drawModules(matrices, x, y, mouseX, mouseY);

        if (settingsModule != null) {
            drawSettings(matrices, mouseX, mouseY);
        }

        super.render(matrices, mouseX, mouseY, delta);
    }

    private void drawAmbient(MatrixStack matrices) {
        fill(matrices, width / 2 - 150, 0, width / 2 + 150, height, 0x12000000);
        fill(matrices, width / 2 - 1, 0, width / 2 + 1, height, 0x08762CFF);
    }

    private void drawPanel(MatrixStack matrices, int x, int y, int w, int h, int color) {
        fill(matrices, x, y, x + w, y + h, color);
        fill(matrices, x, y, x + w, y + 1, C_ACCENT);
        fill(matrices, x, y + h - 1, x + w, y + h, C_BORDER);
        fill(matrices, x, y, x + 1, y + h, C_BORDER);
        fill(matrices, x + w - 1, y, x + w, y + h, C_BORDER);
    }

    private void drawMainHeader(MatrixStack matrices, int x, int y) {
        fill(matrices, x + 1, y + 1, x + MAIN_W - 1, y + HEADER_H, C_PANEL_ALT);
        fill(matrices, x + SIDEBAR_W, y + HEADER_H, x + SIDEBAR_W + 1, y + MAIN_H - 1, C_BORDER);
        fill(matrices, x + 1, y + 1, x + MAIN_W - 1, y + 3, C_ACCENT);

        fill(matrices, x + 11, y + 9, x + 33, y + 31, C_ACCENT_DARK);
        textRenderer.drawWithShadow(matrices, "K", x + 18, y + 15, C_TEXT);
        textRenderer.drawWithShadow(matrices, "KOLYA", x + 41, y + 9, C_TEXT);
        textRenderer.drawWithShadow(matrices, "CLIENT", x + 83, y + 9, C_ACCENT);
        textRenderer.drawWithShadow(matrices, "VISUAL INTERFACE / 1.16.5", x + 41, y + 22, C_MUTED);

        String version = "V" + KolyaClient.VERSION;
        textRenderer.drawWithShadow(matrices, version,
                x + MAIN_W - textRenderer.getWidth(version) - 12, y + 14, C_MUTED);
    }

    private void drawCategories(MatrixStack matrices, int x, int y, int mouseX, int mouseY) {
        textRenderer.drawWithShadow(matrices, "CATEGORIES", x + 12, y + 49, C_MUTED);

        int rowY = y + 65;
        for (ModuleCategory category : ModuleCategory.values()) {
            boolean selected = category == selectedCategory;
            boolean hovered = mouseX >= x + 8 && mouseX < x + SIDEBAR_W - 8
                    && mouseY >= rowY && mouseY < rowY + 27;

            if (selected) {
                fill(matrices, x + 8, rowY, x + SIDEBAR_W - 8, rowY + 27, 0xFF28163A);
                fill(matrices, x + 8, rowY, x + 10, rowY + 27, C_ACCENT);
            } else if (hovered) {
                fill(matrices, x + 8, rowY, x + SIDEBAR_W - 8, rowY + 27, C_PANEL_HOVER);
            }

            int count = ModuleRegistry.getModules(category).size();
            textRenderer.drawWithShadow(matrices, category.getTitle(), x + 16, rowY + 9,
                    selected ? C_TEXT : C_MUTED);
            String countText = String.valueOf(count);
            textRenderer.drawWithShadow(matrices, countText,
                    x + SIDEBAR_W - textRenderer.getWidth(countText) - 16, rowY + 9, C_MUTED);
            rowY += 31;
        }

        textRenderer.drawWithShadow(matrices, "RIGHT SHIFT  /  ESC", x + 12, y + MAIN_H - 22, C_MUTED);
    }

    private void drawModules(MatrixStack matrices, int x, int y, int mouseX, int mouseY) {
        int contentX = x + SIDEBAR_W + 12;
        textRenderer.drawWithShadow(matrices, selectedCategory.getTitle().toUpperCase(Locale.ROOT),
                contentX, y + 50, C_TEXT);
        textRenderer.drawWithShadow(matrices, "VISUAL COMPONENTS",
                contentX, y + 63, C_MUTED);

        List<ClientModule> modules = ModuleRegistry.getModules(selectedCategory);
        int listY = y + 82;
        int visibleRows = Math.max(1, (MAIN_H - 91) / MODULE_ROW_H);
        int maxScroll = Math.max(0, modules.size() - visibleRows);
        moduleScroll = Math.max(0, Math.min(moduleScroll, maxScroll));

        for (int i = moduleScroll; i < modules.size() && i < moduleScroll + visibleRows; i++) {
            ClientModule module = modules.get(i);
            int rowY = listY + (i - moduleScroll) * MODULE_ROW_H;
            boolean hovered = mouseX >= contentX && mouseX < x + MAIN_W - 10
                    && mouseY >= rowY && mouseY < rowY + MODULE_ROW_H - 3;
            boolean selected = module == settingsModule;

            int rowColor = hovered || selected ? C_PANEL_HOVER : C_PANEL_ALT;
            fill(matrices, contentX, rowY, x + MAIN_W - 10, rowY + MODULE_ROW_H - 3, rowColor);
            fill(matrices, contentX, rowY, contentX + 3, rowY + MODULE_ROW_H - 3,
                    module.isEnabled() ? C_GREEN : C_BORDER);

            textRenderer.drawWithShadow(matrices, module.getName(), contentX + 10, rowY + 5,
                    module.isEnabled() ? C_TEXT : C_MUTED);
            textRenderer.drawWithShadow(matrices, module.getDescription(), contentX + 10, rowY + 18,
                    C_MUTED);

            String state = module.isEnabled() ? "ACTIVE" : "OFF";
            int stateColor = module.isEnabled() ? C_GREEN : C_MUTED;
            textRenderer.drawWithShadow(matrices, state,
                    x + MAIN_W - textRenderer.getWidth(state) - 17, rowY + 10, stateColor);
        }
    }

    private void drawSettings(MatrixStack matrices, int mouseX, int mouseY) {
        int x = settingsX();
        int y = mainY();
        int contentHeight = 48 + settingsModule.getSettings().size() * SETTING_ROW_H + 34;
        int panelHeight = Math.min(MAIN_H, Math.max(130, contentHeight));

        drawPanel(matrices, x, y, SETTINGS_W, panelHeight, C_PANEL);
        fill(matrices, x + 1, y + 1, x + SETTINGS_W - 1, y + 35, C_PANEL_ALT);

        textRenderer.drawWithShadow(matrices, settingsModule.getName(), x + 10, y + 9, C_TEXT);
        textRenderer.drawWithShadow(matrices, "SETTINGS", x + 10, y + 22, C_MUTED);

        int rowY = y + 43;
        for (ClientSetting setting : settingsModule.getSettings()) {
            drawSettingRow(matrices, x, rowY, setting, mouseX, mouseY);
            rowY += SETTING_ROW_H;
        }

        boolean bindHovered = mouseX >= x + 8 && mouseX < x + SETTINGS_W - 8
                && mouseY >= rowY && mouseY < rowY + 28;
        fill(matrices, x + 8, rowY, x + SETTINGS_W - 8, rowY + 27,
                bindHovered ? C_PANEL_HOVER : C_PANEL_ALT);

        String bindText;
        if (waitingForBind) {
            bindText = "PRESS A KEY...";
        } else if (settingsModule.getKeyCode() < 0) {
            bindText = "Key: NONE";
        } else {
            String keyName = GLFW.glfwGetKeyName(settingsModule.getKeyCode(), 0);
            bindText = keyName == null ? "Key: " + settingsModule.getKeyCode() : "Key: " + keyName.toUpperCase(Locale.ROOT);
        }
        textRenderer.drawWithShadow(matrices, bindText, x + 15, rowY + 9,
                waitingForBind ? C_ACCENT : C_MUTED);
    }

    private void drawSettingRow(MatrixStack matrices, int panelX, int y,
                                ClientSetting setting, int mouseX, int mouseY) {
        boolean hovered = mouseX >= panelX + 8 && mouseX < panelX + SETTINGS_W - 8
                && mouseY >= y && mouseY < y + SETTING_ROW_H - 2;
        fill(matrices, panelX + 8, y, panelX + SETTINGS_W - 8, y + SETTING_ROW_H - 2,
                hovered ? C_PANEL_HOVER : C_PANEL_ALT);

        textRenderer.drawWithShadow(matrices, setting.getName(), panelX + 14, y + 5, C_TEXT);

        if (setting instanceof ClientSetting.BooleanValue) {
            boolean value = ((ClientSetting.BooleanValue) setting).getValue();
            int switchX = panelX + SETTINGS_W - 43;
            fill(matrices, switchX, y + 8, switchX + 27, y + 21,
                    value ? C_ACCENT_DARK : C_BORDER);
            fill(matrices, value ? switchX + 15 : switchX + 3, y + 10,
                    value ? switchX + 24 : switchX + 12, y + 19, C_TEXT);
        } else if (setting instanceof ClientSetting.ModeValue) {
            String value = ((ClientSetting.ModeValue) setting).getValue();
            textRenderer.drawWithShadow(matrices, value,
                    panelX + SETTINGS_W - textRenderer.getWidth(value) - 15, y + 5, C_ACCENT);
            fill(matrices, panelX + 14, y + 25, panelX + SETTINGS_W - 14, y + 27, C_BORDER);
        } else if (setting instanceof ClientSetting.NumberValue) {
            ClientSetting.NumberValue number = (ClientSetting.NumberValue) setting;
            String value = String.format(Locale.ROOT, "%.2f", number.getValue());
            textRenderer.drawWithShadow(matrices, value,
                    panelX + SETTINGS_W - textRenderer.getWidth(value) - 15, y + 5, C_ACCENT);

            int trackX = panelX + 14;
            int trackW = SETTINGS_W - 28;
            int trackY = y + 25;
            fill(matrices, trackX, trackY, trackX + trackW, trackY + 3, C_BORDER);
            double range = number.getMax() - number.getMin();
            double progress = range <= 0.0D ? 0.0D :
                    (number.getValue() - number.getMin()) / range;
            int filled = (int) Math.round(trackW * progress);
            fill(matrices, trackX, trackY, trackX + filled, trackY + 3, C_ACCENT);
            fill(matrices, trackX + filled - 2, trackY - 2, trackX + filled + 2, trackY + 5, C_TEXT);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = mainX();
        int y = mainY();

        if (settingsModule != null && button == 0 && handleSettingsClick((int) mouseX, (int) mouseY)) {
            return true;
        }

        if (mouseX >= x + 8 && mouseX < x + SIDEBAR_W - 8
                && mouseY >= y + 65 && mouseY < y + 65 + ModuleCategory.values().length * 31) {
            int index = ((int) mouseY - (y + 65)) / 31;
            if (index >= 0 && index < ModuleCategory.values().length) {
                selectedCategory = ModuleCategory.values()[index];
                moduleScroll = 0;
                settingsModule = null;
                waitingForBind = false;
                return true;
            }
        }

        int contentX = x + SIDEBAR_W + 12;
        List<ClientModule> modules = ModuleRegistry.getModules(selectedCategory);
        int listY = y + 82;
        int visibleRows = Math.max(1, (MAIN_H - 91) / MODULE_ROW_H);
        int maxScroll = Math.max(0, modules.size() - visibleRows);
        moduleScroll = Math.max(0, Math.min(moduleScroll, maxScroll));

        if (mouseX >= contentX && mouseX < x + MAIN_W - 10 && mouseY >= listY) {
            int row = ((int) mouseY - listY) / MODULE_ROW_H + moduleScroll;
            int rowTop = listY + (row - moduleScroll) * MODULE_ROW_H;
            if (row >= 0 && row < modules.size() && mouseY < rowTop + MODULE_ROW_H - 3) {
                ClientModule module = modules.get(row);
                if (button == 0) {
                    module.toggle();
                    KolyaClient.saveConfig();
                } else if (button == 1) {
                    settingsModule = settingsModule == module ? null : module;
                    waitingForBind = false;
                }
                return true;
            }
        }

        return true;
    }

    private boolean handleSettingsClick(int mouseX, int mouseY) {
        int x = settingsX();
        int y = mainY();
        if (mouseX < x + 8 || mouseX >= x + SETTINGS_W - 8) {
            return false;
        }

        int rowY = y + 43;
        int index = (mouseY - rowY) / SETTING_ROW_H;
        if (mouseY >= rowY && index >= 0 && index < settingsModule.getSettings().size()) {
            ClientSetting setting = settingsModule.getSettings().get(index);
            if (setting instanceof ClientSetting.BooleanValue) {
                ((ClientSetting.BooleanValue) setting).toggle();
                KolyaClient.saveConfig();
            } else if (setting instanceof ClientSetting.ModeValue) {
                ((ClientSetting.ModeValue) setting).cycle();
                KolyaClient.saveConfig();
            } else if (setting instanceof ClientSetting.NumberValue) {
                draggingSetting = (ClientSetting.NumberValue) setting;
                updateDraggedSetting(mouseX);
                KolyaClient.saveConfig();
            }
            return true;
        }

        int bindY = rowY + settingsModule.getSettings().size() * SETTING_ROW_H;
        if (mouseY >= bindY && mouseY < bindY + 28) {
            waitingForBind = true;
            return true;
        }
        return false;
    }

    private void updateDraggedSetting(int mouseX) {
        if (draggingSetting == null) {
            return;
        }
        int trackX = settingsX() + 14;
        int trackW = SETTINGS_W - 28;
        double progress = Math.max(0.0D, Math.min(1.0D, (mouseX - trackX) / (double) trackW));
        double value = draggingSetting.getMin()
                + (draggingSetting.getMax() - draggingSetting.getMin()) * progress;
        draggingSetting.setValue(value);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button == 0 && draggingSetting != null) {
            updateDraggedSetting((int) mouseX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggingSetting != null) {
            draggingSetting = null;
            KolyaClient.saveConfig();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        int x = mainX();
        int y = mainY();
        if (mouseX >= x + SIDEBAR_W && mouseX < x + MAIN_W
                && mouseY >= y + 78 && mouseY < y + MAIN_H - 8) {
            moduleScroll = Math.max(0, moduleScroll + (amount < 0 ? 1 : -1));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, amount);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waitingForBind && settingsModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                waitingForBind = false;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                settingsModule.setKeyCode(-1);
            } else {
                settingsModule.setKeyCode(keyCode);
            }
            waitingForBind = false;
            KolyaClient.saveConfig();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

}

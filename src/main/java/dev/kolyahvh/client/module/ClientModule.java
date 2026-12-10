package dev.kolyahvh.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ClientModule {
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private final List<ClientSetting> settings = new ArrayList<ClientSetting>();

    private boolean enabled;
    private int keyCode = -1;

    public ClientModule(String name, String description, ModuleCategory category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public ClientModule addBoolean(String name, boolean value) {
        settings.add(new ClientSetting.BooleanValue(name, value));
        return this;
    }

    public ClientModule addNumber(String name, double min, double max, double step, double value) {
        settings.add(new ClientSetting.NumberValue(name, min, max, step, value));
        return this;
    }

    public ClientModule addMode(String name, String... modes) {
        settings.add(new ClientSetting.ModeValue(name, modes));
        return this;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public ModuleCategory getCategory() {
        return category;
    }

    public List<ClientSetting> getSettings() {
        return Collections.unmodifiableList(settings);
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void toggle() {
        enabled = !enabled;
    }

    public int getKeyCode() {
        return keyCode;
    }

    public void setKeyCode(int keyCode) {
        this.keyCode = keyCode;
    }
}

package dev.kolyahvh.client.module;

public enum ModuleCategory {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    PLAYER("Player"),
    RENDER("Render"),
    WORLD("World"),
    MISC("Misc");

    private final String title;

    ModuleCategory(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}

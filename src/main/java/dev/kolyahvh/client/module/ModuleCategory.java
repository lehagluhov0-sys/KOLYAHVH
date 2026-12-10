package dev.kolyahvh.client.module;

public enum ModuleCategory {
    INTERFACE("Interface"),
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

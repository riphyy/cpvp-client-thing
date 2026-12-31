package dev.crystalfps;

import java.util.List;

public final class Module {
    public enum Category { COMBAT, PERFORMANCE, RENDER, MISC }

    /** What must be refreshed when the module changes. */
    public enum Refresh { NONE, CHUNKS, TEXTURES }

    public final String id, name, description;
    public final Category category;
    public final Refresh refresh;
    public final List<Setting> settings;
    public boolean enabled;
    public int key = -1;

    Module(String id, String name, Category category, Refresh refresh, String description, Setting... settings) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.refresh = refresh;
        this.description = description;
        this.settings = List.of(settings);
    }

    /** True if the module is on and the given toggle setting is on. */
    public boolean has(Setting s) { return enabled && s.on(); }

    public void toggle() {
        enabled = !enabled;
        VanillaOptions.apply(this);
        Refresher.request(refresh);
    }
}

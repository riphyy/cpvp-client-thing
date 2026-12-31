package dev.crystalfps;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** JSON config at config/crystalfps.json. */
public final class Config {
    public static final int DEFAULT_GUI_KEY = 261; // GLFW_KEY_DELETE
    public static int guiKey = DEFAULT_GUI_KEY;
    /** Vanilla option values saved before a module overrode them. */
    public static JsonObject backups = new JsonObject();

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("crystalfps.json");
    }

    public static void load() {
        if (!Files.exists(file())) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            if (root.has("guiKey")) guiKey = root.get("guiKey").getAsInt();
            if (root.has("backups")) backups = root.getAsJsonObject("backups");
            JsonObject modules = root.has("modules") ? root.getAsJsonObject("modules") : new JsonObject();
            for (Module m : Modules.ALL) {
                if (!modules.has(m.id)) continue;
                JsonObject o = modules.getAsJsonObject(m.id);
                if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
                if (o.has("key")) m.key = o.get("key").getAsInt();
                for (Setting s : m.settings) {
                    if (o.has(s.name)) s.set(o.get(s.name).getAsDouble());
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("[CrystalFPS] Could not read config: " + e);
        }
    }

    public static void save() {
        JsonObject root = new JsonObject();
        root.addProperty("guiKey", guiKey);
        root.add("backups", backups);
        JsonObject modules = new JsonObject();
        for (Module m : Modules.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("enabled", m.enabled);
            o.addProperty("key", m.key);
            for (Setting s : m.settings) o.addProperty(s.name, s.get());
            modules.add(m.id, o);
        }
        root.add("modules", modules);
        try {
            Path tmp = file().resolveSibling("crystalfps.json.tmp");
            Files.writeString(tmp, new GsonBuilder().setPrettyPrinting().create().toJson(root));
            Files.move(tmp, file(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("[CrystalFPS] Could not save config: " + e);
        }
    }

    private Config() {}
}

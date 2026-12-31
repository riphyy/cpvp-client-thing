package dev.crystalfps;

import com.google.gson.JsonObject;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

/** Modules that drive vanilla video settings, and restore them when turned off. */
public final class VanillaOptions {
    public static void apply(Module m) {
        if (m != Modules.LOW_GRAPHICS && m != Modules.BOOSTER) return;
        Minecraft mc = Minecraft.getInstance();
        Options o = mc.options;
        JsonObject b = Config.backups;

        if (m == Modules.LOW_GRAPHICS) {
            if (m.enabled && !b.has("graphics")) {
                b.addProperty("graphics", o.graphicsMode().get().name());
                b.addProperty("clouds", o.cloudStatus().get().name());
                b.addProperty("shadows", o.entityShadows().get());
                b.addProperty("blend", o.biomeBlendRadius().get());
                o.graphicsMode().set(GraphicsStatus.FAST);
                o.cloudStatus().set(CloudStatus.OFF);
                o.entityShadows().set(false);
                o.biomeBlendRadius().set(0);
            } else if (!m.enabled && b.has("graphics")) {
                o.graphicsMode().set(GraphicsStatus.valueOf(b.remove("graphics").getAsString()));
                o.cloudStatus().set(CloudStatus.valueOf(b.remove("clouds").getAsString()));
                o.entityShadows().set(b.remove("shadows").getAsBoolean());
                o.biomeBlendRadius().set(b.remove("blend").getAsInt());
            }
        } else {
            if (m.enabled && !b.has("vsync")) {
                b.addProperty("vsync", o.enableVsync().get());
                b.addProperty("maxFps", o.framerateLimit().get());
                b.addProperty("bob", o.bobView().get());
                o.enableVsync().set(false);
                o.framerateLimit().set(260); // 260 is vanilla's "Unlimited"
                o.bobView().set(false);
            } else if (!m.enabled && b.has("vsync")) {
                o.enableVsync().set(b.remove("vsync").getAsBoolean());
                o.framerateLimit().set(b.remove("maxFps").getAsInt());
                o.bobView().set(b.remove("bob").getAsBoolean());
            }
        }
        o.save();
        Config.save();
    }

    private VanillaOptions() {}
}

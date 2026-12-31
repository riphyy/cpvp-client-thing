package dev.crystalfps;

import net.minecraft.client.Minecraft;

/** Batches expensive rebuilds so they run once, after the menu closes. */
public final class Refresher {
    private static boolean chunks, textures;

    public static void request(Module.Refresh r) {
        if (r == Module.Refresh.CHUNKS) chunks = true;
        if (r == Module.Refresh.TEXTURES) textures = true;
    }

    /** Called every client tick. */
    public static void tick(Minecraft mc) {
        if (mc.screen != null || mc.getOverlay() != null) return;
        if (textures) {
            textures = false;
            chunks = false;
            mc.reloadResourcePacks();
        } else if (chunks) {
            chunks = false;
            if (mc.level != null) mc.levelRenderer.allChanged();
        }
    }

    private Refresher() {}
}

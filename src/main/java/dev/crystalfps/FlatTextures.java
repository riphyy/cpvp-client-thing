package dev.crystalfps;

import com.mojang.blaze3d.platform.NativeImage;

/** Rewrites a block texture to one solid color, keeping its alpha (cutouts stay cutouts). */
public final class FlatTextures {
    public static void process(String path, NativeImage image) {
        if (!path.startsWith("block/")) return;
        boolean potato = Modules.POTATO.has(Modules.POTATO_FLAT);
        boolean anchor = Modules.ANCHOR.has(Modules.ANCHOR_FLAT) && path.startsWith("block/respawn_anchor");
        if (!potato && !anchor) return;

        long r = 0, g = 0, b = 0, n = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int c = image.getPixelRGBA(x, y); // packed as ABGR
                if ((c >>> 24) < 16) continue;
                r += c & 0xFF;
                g += (c >> 8) & 0xFF;
                b += (c >> 16) & 0xFF;
                n++;
            }
        }
        if (n == 0) return;

        int rgb = switch (path) {
            case "block/grass_block_side" -> 0x5B8C3A;
            case "block/stone" -> 0x7F7F7F;
            case "block/dirt" -> 0x86603C;
            default -> (int) ((r / n) << 16 | (g / n) << 8 | (b / n));
        };
        int bgr = (rgb & 0xFF) << 16 | (rgb & 0xFF00) | (rgb >> 16 & 0xFF);

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int c = image.getPixelRGBA(x, y);
                image.setPixelRGBA(x, y, (c & 0xFF000000) | bgr);
            }
        }
    }

    private FlatTextures() {}
}

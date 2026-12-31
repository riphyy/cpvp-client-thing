package dev.crystalfps;

import net.fabricmc.api.ClientModInitializer;

public final class CrystalFps implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Runs before textures are stitched, so Potato Mode applies on the first load.
        Config.load();
    }
}

package dev.crystalfps.mixin;

import dev.crystalfps.Modules;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossHealthOverlay.class)
public class BossHealthOverlayMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void crystalfps$boss(CallbackInfo ci) {
        if (Modules.HUD.has(Modules.HUD_BOSS)) ci.cancel();
    }
}

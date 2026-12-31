package dev.crystalfps.mixin;

import dev.crystalfps.Modules;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
    @Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
    private void crystalfps$effects(CallbackInfo ci) {
        if (Modules.HUD.has(Modules.HUD_EFFECTS)) ci.cancel();
    }

    @Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void crystalfps$scoreboard(CallbackInfo ci) {
        if (Modules.HUD.has(Modules.HUD_SCOREBOARD)) ci.cancel();
    }

    @Inject(method = "renderVignette", at = @At("HEAD"), cancellable = true)
    private void crystalfps$vignette(CallbackInfo ci) {
        if (Modules.HUD.has(Modules.HUD_VIGNETTE)) ci.cancel();
    }
}

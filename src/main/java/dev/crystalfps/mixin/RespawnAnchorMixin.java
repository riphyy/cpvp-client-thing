package dev.crystalfps.mixin;

import dev.crystalfps.Modules;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RespawnAnchorBlock.class)
public class RespawnAnchorMixin {
    @Inject(method = "animateTick", at = @At("HEAD"), cancellable = true)
    private void crystalfps$quiet(CallbackInfo ci) {
        if (Modules.ANCHOR.has(Modules.ANCHOR_PARTICLES)) ci.cancel();
    }
}

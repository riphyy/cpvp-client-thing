package dev.crystalfps.mixin;

import dev.crystalfps.Modules;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public class ClientLevelMixin {
    /** Skips the random block sampling that drives ambient particles and sounds each tick. */
    @Inject(method = "animateTick(III)V", at = @At("HEAD"), cancellable = true)
    private void crystalfps$ambient(CallbackInfo ci) {
        if (Modules.BLOCKS.has(Modules.BLOCK_AMBIENT)) ci.cancel();
    }

    @Inject(method = "getShade", at = @At("HEAD"), cancellable = true)
    private void crystalfps$shade(CallbackInfoReturnable<Float> cir) {
        if (Modules.POTATO.has(Modules.POTATO_SHADE)) cir.setReturnValue(1.0f);
    }
}

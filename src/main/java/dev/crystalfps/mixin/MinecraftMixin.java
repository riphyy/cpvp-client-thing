package dev.crystalfps.mixin;

import dev.crystalfps.Modules;
import dev.crystalfps.Refresher;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void crystalfps$tick(CallbackInfo ci) {
        Refresher.tick((Minecraft) (Object) this);
    }

    @Inject(method = "useAmbientOcclusion", at = @At("HEAD"), cancellable = true)
    private static void crystalfps$ao(CallbackInfoReturnable<Boolean> cir) {
        if (Modules.POTATO.has(Modules.POTATO_SHADE)) cir.setReturnValue(false);
    }
}

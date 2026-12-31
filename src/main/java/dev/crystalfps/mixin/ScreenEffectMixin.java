package dev.crystalfps.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.crystalfps.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectMixin {
    @Inject(method = "renderFire", at = @At("HEAD"), cancellable = true)
    private static void crystalfps$fireStart(Minecraft mc, PoseStack pose, CallbackInfo ci) {
        if (Modules.FIRE.has(Modules.FIRE_HIDE)) {
            ci.cancel();
            return;
        }
        pose.pushPose();
        if (Modules.FIRE.enabled) pose.translate(0f, -(float) Modules.FIRE_LOWER.get(), 0f);
    }

    @Inject(method = "renderFire", at = @At("RETURN"))
    private static void crystalfps$fireEnd(Minecraft mc, PoseStack pose, CallbackInfo ci) {
        // A cancel at HEAD returns before this injector, so push and pop stay balanced.
        pose.popPose();
    }
}

package dev.crystalfps.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.crystalfps.CrystalVisuals;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.debug.DebugRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A convenient per-frame world render hook with camera coordinates. */
@Mixin(DebugRenderer.class)
public class DebugRendererMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void crystalfps$ghosts(PoseStack pose, MultiBufferSource.BufferSource buffers,
                                   double x, double y, double z, CallbackInfo ci) {
        CrystalVisuals.renderGhosts(pose, buffers, x, y, z);
    }
}

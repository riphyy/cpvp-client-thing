package dev.crystalfps.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.crystalfps.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public class BlockEntityDispatcherMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private <E extends BlockEntity> void crystalfps$cull(E be, float partial, PoseStack pose,
                                                         MultiBufferSource buffers, CallbackInfo ci) {
        if (!Modules.BLOCKS.enabled) return;
        double max = Modules.BLOCK_ENTITY_DISTANCE.get();
        var cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (be.getBlockPos().distToCenterSqr(cam.x, cam.y, cam.z) > max * max) ci.cancel();
    }
}

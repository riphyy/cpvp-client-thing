package dev.crystalfps.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.crystalfps.CrystalVisuals;
import dev.crystalfps.Modules;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EndCrystalRenderer;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EndCrystalRenderer.class)
public class EndCrystalRendererMixin {
    @Inject(method = "render(Lnet/minecraft/world/entity/boss/enderdragon/EndCrystal;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("HEAD"), cancellable = true)
    private void crystalfps$render(EndCrystal crystal, float yaw, float partial, PoseStack pose,
                                   MultiBufferSource buffers, int light, CallbackInfo ci) {
        // Dragon-fight beams keep the vanilla renderer.
        if (!Modules.CRYSTALS.enabled || crystal.getBeamTarget() != null) return;
        float age = crystal.time + partial;
        float height = -1.4f;
        if (!Modules.CRYSTAL_BOB.on()) {
            float wave = (float) Math.sin(age * 0.2f) / 2f + 0.5f;
            height = (wave * wave + wave) * 0.4f - 1.4f;
        }
        CrystalVisuals.draw(pose, buffers, light, age * (float) Modules.CRYSTAL_SPIN.get(), height,
                crystal.showsBottom() && !Modules.CRYSTAL_BASE.on());
        ci.cancel();
    }
}

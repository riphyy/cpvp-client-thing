package dev.crystalfps.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import dev.crystalfps.FlatTextures;
import dev.crystalfps.Modules;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.SpriteTicker;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpriteContents.class)
public class SpriteContentsMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void crystalfps$flatten(ResourceLocation name, FrameSize size, NativeImage image,
                                    ResourceMetadata metadata, CallbackInfo ci) {
        // Edited before mipmaps are generated, so every mip level is flat too.
        FlatTextures.process(name.getPath(), image);
    }

    @Inject(method = "createTicker", at = @At("HEAD"), cancellable = true)
    private void crystalfps$freeze(CallbackInfoReturnable<SpriteTicker> cir) {
        if (Modules.BOOSTER.has(Modules.BOOST_ANIMATIONS)) cir.setReturnValue(null);
    }
}

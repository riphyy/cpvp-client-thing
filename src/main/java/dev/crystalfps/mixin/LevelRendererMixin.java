package dev.crystalfps.mixin;

import dev.crystalfps.Modules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
    @Inject(method = {"renderSnowAndRain", "tickRain"}, at = @At("HEAD"), cancellable = true)
    private void crystalfps$weather(CallbackInfo ci) {
        if (Modules.WEATHER.enabled) ci.cancel();
    }

    @Inject(method = {"renderSky", "renderClouds"}, at = @At("HEAD"), cancellable = true)
    private void crystalfps$sky(CallbackInfo ci) {
        if (Modules.POTATO.has(Modules.POTATO_SKY)) ci.cancel();
    }

    /** Event 2002 with water color is the XP bottle (or water bottle) splash. */
    @Inject(method = "levelEvent", at = @At("HEAD"), cancellable = true)
    private void crystalfps$splash(int type, BlockPos pos, int data, CallbackInfo ci) {
        if (type != 2002 || (data & 0xFFFFFF) != 0x385DC6 || !Modules.XP.has(Modules.XP_SPLASH)) return;
        if (Minecraft.getInstance().level != null) {
            Minecraft.getInstance().level.playLocalSound(pos, SoundEvents.SPLASH_POTION_BREAK,
                    SoundSource.NEUTRAL, 1f, 1f, false);
        }
        ci.cancel();
    }
}

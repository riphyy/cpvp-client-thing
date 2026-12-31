package dev.crystalfps.mixin;

import dev.crystalfps.Modules;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.ThreadLocalRandom;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Shadow
    public abstract Particle createParticle(ParticleOptions options, double x, double y, double z,
                                            double dx, double dy, double dz);

    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void crystalfps$filter(ParticleOptions options, double x, double y, double z,
                                   double dx, double dy, double dz, CallbackInfoReturnable<Particle> cir) {
        var type = options.getType();
        // Vanilla firework code uses the returned particle, so returning null there would crash.
        if (type == ParticleTypes.FIREWORK || type == ParticleTypes.FLASH) return;

        if (Modules.EXPLOSIONS.enabled) {
            if (type == ParticleTypes.EXPLOSION_EMITTER) {
                cir.setReturnValue(Modules.EXPLOSION_PUFF.on()
                        ? createParticle(ParticleTypes.EXPLOSION, x, y, z, 1.0, 0, 0) : null);
                return;
            }
            if (type == ParticleTypes.EXPLOSION) return; // keep the puff from being filtered below
        }
        if (Modules.PARTICLES.enabled
                && ThreadLocalRandom.current().nextInt(100) >= (int) Modules.PARTICLE_KEEP.get()) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = {"destroy", "crack"}, at = @At("HEAD"), cancellable = true)
    private void crystalfps$blockBits(CallbackInfo ci) {
        if (Modules.PARTICLES.has(Modules.PARTICLE_BLOCKS)) ci.cancel();
    }
}

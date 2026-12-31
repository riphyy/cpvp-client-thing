package dev.crystalfps.mixin;

import dev.crystalfps.CrystalVisuals;
import dev.crystalfps.Modules;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownExperienceBottle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class EntityDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void crystalfps$cull(E e, Frustum frustum, double camX, double camY, double camZ,
                                                    CallbackInfoReturnable<Boolean> cir) {
        double dist = e.distanceToSqr(camX, camY, camZ);
        boolean skip = false;
        if (e instanceof EndCrystal) {
            skip = CrystalVisuals.isHidden(e.getId());
        } else if (e instanceof ExperienceOrb && Modules.XP.enabled) {
            skip = beyond(dist, Modules.XP_ORBS.get());
        } else if (e instanceof ThrownExperienceBottle && Modules.XP.has(Modules.XP_BOTTLES)) {
            skip = true;
        } else if (e instanceof ItemEntity && Modules.ITEMS.enabled) {
            skip = beyond(dist, Modules.ITEM_DISTANCE.get());
        }
        if (!skip && Modules.ENTITIES.enabled && !(e instanceof Player) && !(e instanceof EndCrystal)) {
            skip = beyond(dist, Modules.ENTITY_DISTANCE.get());
        }
        if (skip) cir.setReturnValue(false);
    }

    private static boolean beyond(double distanceSquared, double limit) {
        return distanceSquared > limit * limit;
    }

    @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private static void crystalfps$shadow(CallbackInfo ci) {
        if (Modules.ENTITIES.has(Modules.ENTITY_SHADOWS) || Modules.POTATO.has(Modules.POTATO_SHADE)) ci.cancel();
    }
}

package dev.crystalfps.mixin;

import dev.crystalfps.CrystalVisuals;
import dev.crystalfps.Modules;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Observes attacks and placements for visuals only. Never changes or cancels them. */
@Mixin(MultiPlayerGameMode.class)
public class GameModeMixin {
    @Inject(method = "attack", at = @At("HEAD"))
    private void crystalfps$attack(Player player, Entity target, CallbackInfo ci) {
        if (target instanceof EndCrystal c && Modules.CRYSTALS.has(Modules.CRYSTAL_HIDE)) {
            CrystalVisuals.attacked(c);
        }
    }

    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void crystalfps$place(LocalPlayer player, InteractionHand hand, BlockHitResult hit,
                                  CallbackInfoReturnable<InteractionResult> cir) {
        if (!Modules.CRYSTALS.has(Modules.CRYSTAL_GHOST) || !cir.getReturnValue().consumesAction()) return;
        BlockState state = player.level().getBlockState(hit.getBlockPos());
        // In creative the stack is unchanged; in survival a last crystal leaves the hand empty.
        boolean crystal = player.getItemInHand(hand).is(Items.END_CRYSTAL) || player.getItemInHand(hand).isEmpty();
        if (crystal && (state.is(Blocks.OBSIDIAN) || state.is(Blocks.BEDROCK))) {
            CrystalVisuals.placed(hit.getBlockPos());
        }
    }
}

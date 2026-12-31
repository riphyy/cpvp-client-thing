package dev.crystalfps.mixin;

import dev.crystalfps.Modules;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public class ItemStackMixin {
    @Inject(method = "hasFoil", at = @At("HEAD"), cancellable = true)
    private void crystalfps$glint(CallbackInfoReturnable<Boolean> cir) {
        if (Modules.ITEMS.has(Modules.ITEM_GLINT)) cir.setReturnValue(false);
    }
}

package dev.crystalfps.mixin;

import dev.crystalfps.*;
import dev.crystalfps.Module;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyboardMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    private void crystalfps$keys(long window, int key, int scan, int action, int mods, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        if (action != 1 || window != mc.getWindow().getWindow() || mc.screen != null || key < 0) return;
        if (key == Config.guiKey) {
            mc.setScreen(new ClickGui());
            ci.cancel(); // otherwise the new screen receives this press and closes again
            return;
        }
        for (Module m : Modules.ALL) {
            if (m.key == key) {
                m.toggle();
                Config.save();
            }
        }
    }
}

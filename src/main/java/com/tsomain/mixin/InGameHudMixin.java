package com.tsomain.mixin;

import com.tsomain.Overlay;
import com.tsomain.Trailer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void tsomain$render(DrawContext ctx, float delta, CallbackInfo ci) {
        if (!Trailer.running) return;
        Overlay.draw(ctx, delta);
        ci.cancel();
    }
}

package com.tsomain.mixin;

import com.tsomain.Shot;
import com.tsomain.Trailer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void tsomain$fov(Camera camera, float delta, boolean changing, CallbackInfoReturnable<Double> cir) {
        if (Trailer.running && changing) cir.setReturnValue(Shot.now(delta).fov());
    }
}

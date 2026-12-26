package com.tsomain.mixin;

import com.tsomain.Trailer;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecraftClient.class)
public class ClientMixin {
    @Inject(method = "isHudEnabled", at = @At("HEAD"), cancellable = true)
    private static void tsomain$noNames(CallbackInfoReturnable<Boolean> cir) {
        if (Trailer.running) cir.setReturnValue(false);
    }
}

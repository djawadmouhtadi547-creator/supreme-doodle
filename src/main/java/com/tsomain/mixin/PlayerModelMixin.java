package com.tsomain.mixin;

import com.tsomain.Trailer;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityModel.class)
public abstract class PlayerModelMixin<T extends LivingEntity> extends BipedEntityModel<T> {
    @Shadow @Final public ModelPart leftSleeve;
    @Shadow @Final public ModelPart rightSleeve;

    private PlayerModelMixin(ModelPart root) {
        super(root);
    }

    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void tsomain$pose(T entity, float a, float b, float c, float d, float e, CallbackInfo ci) {
        if (!Trailer.running || entity != Trailer.actor) return;
        float t = Trailer.t;
        if (t >= 230 && t < 330) {
            float p = Math.min(1f, (t - 230) / 12f);
            rightArm.pitch = -1.5f * p;
            rightArm.yaw = -0.5f * p;
            leftArm.pitch = -1.35f * p;
            leftArm.yaw = 0.55f * p;
        } else if (t >= 450 && t < 520) {
            boolean odd = ((int) (t - 450) / 7) % 2 == 1;
            float swing = -2.4f + ((t - 450) % 7) * 0.35f;
            (odd ? leftArm : rightArm).pitch = swing;
            (odd ? rightArm : leftArm).pitch = 0.9f;
        } else if (t >= 520) {
            rightArm.pitch = -1.6f;
            rightArm.yaw = -0.9f;
        }
        leftSleeve.copyTransform(leftArm);
        rightSleeve.copyTransform(rightArm);
    }
}

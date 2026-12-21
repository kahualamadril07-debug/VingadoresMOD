package com.sentinela.mixin;

import com.sentinela.client.ClientState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pose de voo de super-heroi aplicada ao modelo do jogador enquanto o poder estiver ativo. */
@Mixin(PlayerEntityModel.class)
public abstract class PlayerFlightPoseMixin {
    @Inject(method = "setAngles", at = @At("TAIL"))
    private void sentinela$flightPose(PlayerEntity player, float limbAngle, float limbDistance,
                                      float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        if (!ClientState.flight || !player.getAbilities().flying) return;

        PlayerEntityModel<?> model = (PlayerEntityModel<?>)(Object)this;
        float speed = (float)Math.min(1.0, player.getVelocity().horizontalLength());
        float armPitch = -1.18f - speed * 0.28f;
        model.body.pitch = 0.10f;
        model.rightArm.pitch = armPitch;
        model.leftArm.pitch = armPitch;
        model.rightArm.yaw = -0.16f;
        model.leftArm.yaw = 0.16f;
        model.rightArm.roll = -0.12f;
        model.leftArm.roll = 0.12f;
        model.rightLeg.pitch = 0.42f;
        model.leftLeg.pitch = 0.42f;
        model.rightLeg.yaw = -0.08f;
        model.leftLeg.yaw = 0.08f;
    }
}

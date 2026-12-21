package com.sentinela.mixin;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Pose de voo de super-heroi aplicada ao modelo do jogador enquanto ele estiver voando.
 * Usa so o estado do proprio jogador renderizado (abilities.flying): antes usava o
 * ClientState.flight (que e do jogador local), entao quando voce voava, TODOS os
 * jogadores ficavam na pose, e quando voce nao voava, ninguem ficava.
 */
@Mixin(PlayerEntityModel.class)
public abstract class PlayerFlightPoseMixin {
    // Fix do hang: nome solto de metodo e ambiguo (setAngles tem bridge + override
    // generico) e o defaultRequire:1 fazia o Mixin lancar InvalidInjectionException
    // durante o carregamento, deixando o jogo preso na tela da Mojang.
    // Descriptor completo + require = 0: se o alvo mudar, a pose simplesmente nao
    // acontece — o jogo NUNCA trava por causa deste mixin.
    @Inject(method = "setAngles(Lnet/minecraft/entity/player/PlayerEntity;FFFFF)V", at = @At("TAIL"), require = 0)
    private void sentinela$flightPose(PlayerEntity player, float limbAngle, float limbDistance,
                                      float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
        if (!player.getAbilities().flying) return;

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

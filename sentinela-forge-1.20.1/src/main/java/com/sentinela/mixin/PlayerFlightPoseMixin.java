package com.sentinela.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Pose de voo de super-heroi aplicada ao modelo do jogador enquanto ele estiver voando.
 * Usa so o estado do proprio jogador renderizado (abilities.flying): antes usava o
 * ClientState.flight (que e do jogador local), entao quando voce voava, TODOS os
 * jogadores ficavam na pose, e quando voce nao voava, ninguem ficava.
 *
 * Fix do hang (Forge): o alvo e o metodo REAL setupAnim(LivingEntity,...) do
 * HumanoidModel (o bridge sintetico setupAnim(Entity,...) fazia o nome solto ser
 * ambiguo no Fabric e travava o loading). Aqui o mixin mira no HumanoidModel e
 * filtra jogadores com instanceof; com require = 0, se o alvo mudar num update,
 * a pose simplesmente nao acontece — o jogo NUNCA trava por causa deste mixin.
 */
@Mixin(HumanoidModel.class)
public abstract class PlayerFlightPoseMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"), require = 0)
	private void sentinela$flightPose(LivingEntity entity, float limbSwing, float limbSwingAmount,
									  float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
		if (!(entity instanceof Player player) || !player.getAbilities().flying) {
			return;
		}

		HumanoidModel<?> model = (HumanoidModel<?>)(Object)this;
		float speed = (float) Math.min(1.0, player.getDeltaMovement().horizontalDistance());
		float armPitch = -1.18f - speed * 0.28f;
		model.body.xRot = 0.10f;
		model.rightArm.xRot = armPitch;
		model.leftArm.xRot = armPitch;
		model.rightArm.yRot = -0.16f;
		model.leftArm.yRot = 0.16f;
		model.rightArm.zRot = -0.12f;
		model.leftArm.zRot = 0.12f;
		model.rightLeg.xRot = 0.42f;
		model.leftLeg.xRot = 0.42f;
		model.rightLeg.yRot = -0.08f;
		model.leftLeg.yRot = 0.08f;
	}
}

package com.sentinela.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

/**
 * Poses de voo de super-heroi no modelo do jogador (referencia: MAN OF TOMORROW /
 * mods de heroi com Player Animator — aqui sem dependencia nova, via mixin direto).
 *
 * - HOVER: corpo levemente inclinado, bracos abertos a frente, pernas suspensas;
 * - CRUZEIRO (voando rapido): estilo Superman, corpo quase horizontal, bracos
 *   esticados a frente, pernas para tras;
 * - Transicoes SUAVES (interpolar por jogador, nunca snap).
 *
 * Alvo: metodo REAL setupAnim(LivingEntity,...) do HumanoidModel (o bridge
 * sintetico era ambiguo). Com require = 0, se o alvo mudar o jogo nunca trava.
 * As mangas/capuz seguem a pose porque o PlayerModel copia os bracos DEPOIS do
 * super.setupAnim.
 */
@Mixin(HumanoidModel.class)
public abstract class PlayerFlightPoseMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"), require = 0)
	private void sentinela$flightPose(LivingEntity entity, float limbSwing, float limbSwingAmount,
									  float animationProgress, float headYaw, float headPitch, CallbackInfo ci) {
		if (!(entity instanceof Player player) || !player.getAbilities().flying) {
			LAST.remove(entity.getUUID());
			return;
		}

		HumanoidModel<?> model = (HumanoidModel<?>)(Object)this;
		float speed = (float) Math.min(1.0, player.getDeltaMovement().horizontalDistance());
		// k = 0 (hover) .. 1 (cruzeiro), com curva suave
		float k = Mth.clamp(speed * 2.2f, 0.0f, 1.0f);
		k = k * k * (3.0f - 2.0f * k);

		float[] cur = LAST.computeIfAbsent(entity.getUUID(), u -> new float[8]);
		float f = 0.26f; // velocidade da interpolacao

		cur[0] = lerp(cur[0], 0.22f + k * 1.03f, f);        // body.xRot: reto -> horizontal
		cur[1] = lerp(cur[1], -0.95f - k * 0.50f, f);       // braco.xRot: a frente -> esticado
		cur[2] = lerp(cur[2], 0.16f - k * 0.28f, f);        // braco.yRot: aberto -> junto
		cur[3] = lerp(cur[3], 0.28f - k * 0.22f, f);        // braco.zRot: aberto -> reto
		cur[4] = lerp(cur[4], 0.38f - k * 0.43f, f);        // perna.xRot: suspensa -> para tras
		cur[5] = lerp(cur[5], 0.10f - k * 0.16f, f);        // perna.yRot
		cur[6] = lerp(cur[6], -0.55f * k, f);               // cabeca: olhar pra frente no cruzeiro
		cur[7] = lerp(cur[7], 0.06f + k * 0.10f, f);        // inclinacao lateral (bank)

		model.body.xRot = cur[0];
		model.body.zRot = cur[7] * (float) Math.sin(animationProgress * 0.03f) * 0.35f;
		model.head.xRot += cur[6];
		model.rightArm.xRot = cur[1];
		model.leftArm.xRot = cur[1];
		model.rightArm.yRot = -cur[2];
		model.leftArm.yRot = cur[2];
		model.rightArm.zRot = -cur[3];
		model.leftArm.zRot = cur[3];
		model.rightLeg.xRot = cur[4];
		model.leftLeg.xRot = cur[4];
		model.rightLeg.yRot = -cur[5];
		model.leftLeg.yRot = cur[5];
		model.rightLeg.zRot = 0.0f;
		model.leftLeg.zRot = 0.0f;
	}

	private static float lerp(float cur, float target, float f) {
		return cur + (target - cur) * f;
	}

	/** Angulos atuais por jogador (para interpolacao suave entre poses). */
	private static final Map<java.util.UUID, float[]> LAST = new HashMap<>();
}

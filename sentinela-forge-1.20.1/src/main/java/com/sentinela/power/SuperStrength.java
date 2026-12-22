package com.sentinela.power;

import com.sentinela.SentinelaMod;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/**
 * SUPER FORCA do Sentinela (passiva): golpes corpo a corpo com capacete heroi
 * causam mais dano e mandam o alvo voando (referencia: Super Punch dos mods de heroi).
 */
@Mod.EventBusSubscriber(modid = SentinelaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SuperStrength {
	private SuperStrength() {}

	@SubscribeEvent
	public static void onHurt(LivingHurtEvent event) {
		if (!(event.getSource().getEntity() instanceof ServerPlayer p)) {
			return;
		}
		if (event.getSource().getDirectEntity() != p) {
			return; // so corpo a corpo direto
		}
		if (!(p.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof com.sentinela.template.TemplateHelmetItem)) {
			return;
		}
		event.setAmount(event.getAmount() * 1.45f);
		LivingEntity target = event.getEntity();
		target.knockback(0.9, target.getX() - p.getX(), target.getZ() - p.getZ());
		target.setDeltaMovement(target.getDeltaMovement().add(0, 0.22, 0));
		if (target.level() instanceof ServerLevel sl) {
			sl.sendParticles(new DustParticleOptions(new Vector3f(1.0f, 0.85f, 0.25f), 1.8f),
					target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
					8, 0.2, 0.2, 0.2, 0.1);
		}
		p.level().playSound(null, target.getX(), target.getY(), target.getZ(),
				SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.PLAYERS, 0.9f, 0.85f);
	}
}

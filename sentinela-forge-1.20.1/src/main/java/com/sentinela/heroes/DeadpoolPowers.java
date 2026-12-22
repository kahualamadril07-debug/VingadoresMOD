package com.sentinela.heroes;

import com.sentinela.entity.MissileEntity;
import com.sentinela.registry.ModParticles;
import com.sentinela.template.TemplateHelmetItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Poderes do Deadpool — moveset do PLANO-PROJETO.md.
 *
 * Ativos APENAS com o capacete sentinela:helmet_deadpool equipado.
 * O Deadpool não tem energia: tudo funciona por recarga (cooldown).
 * Sem voo, sem segurar a Terra 2, sem devolver míssil (fraquezas do plano).
 *
 * As mesmas teclas do Sentinela viram os poderes dele:
 *   G = Chimichanga (cura + velocidade)
 *   V = Pulo Duplo (só no ar)
 *   B = Ult Quarta Parede
 *   H (segurar) = Dança das Katanas (giro que quebra projéteis pequenos)
 *   R = Pistolas Malucas (rajada no inimigo perto)
 *   F = Provocação (inimigos vêm atrás dele; cura acelerada)
 *   C = Blink do Cinto (teleporte curtinho)
 *
 * TODO PLANO: "revive amigo mais rápido" — não existe sistema de revive ainda.
 */
public final class DeadpoolPowers {
	private DeadpoolPowers() {}

	/** Estado por jogador (recargas, durações e alvos). */
	private static final class S {
		int combatTicks;      // levou dano recentemente (cura lenta)
		int healCounter;
		boolean katana;
		int katanaSwing;
		int burstTicks;       // tiros restantes das Pistolas Malucas
		UUID burstTarget;
		int tauntTicks;
		int ultTicks;
		int chimichangaCd;
		int blinkCd;
		int puloCd;
		int pistolasCd;
		int provocacaoCd;
		int ultCd;
	}

	private static final Map<UUID, S> STATES = new HashMap<>();

	private static S state(ServerPlayer p) {
		return STATES.computeIfAbsent(p.getUUID(), id -> new S());
	}

	/** O jogador está com o capacete do Deadpool? (trocou o capacete, trocou o herói). */
	public static boolean isDeadpool(ServerPlayer p) {
		ItemStack stack = p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
		return stack.getItem() instanceof TemplateHelmetItem helmet
				&& "deadpool".equals(helmet.heroId());
	}

	/** Roteia uma tecla de poder para o moveset do Deadpool. */
	public static void handle(ServerPlayer p, int action) {
		S s = state(p);
		switch (action) {
			case com.sentinela.net.ActionPayload.FLIGHT -> chimichanga(p, s);
			case com.sentinela.net.ActionPayload.RETURN_MISSILE -> puloDuplo(p, s);
			case com.sentinela.net.ActionPayload.TOTAL_MODE -> ultQuartaParede(p, s);
			case com.sentinela.net.ActionPayload.HOLD_START -> s.katana = true;
			case com.sentinela.net.ActionPayload.HOLD_STOP -> s.katana = false;
			case com.sentinela.net.ActionPayload.ENERGY_BLAST -> pistolasMalucas(p, s);
			case com.sentinela.net.ActionPayload.FORCE_FIELD -> provocacao(p, s);
			case com.sentinela.net.ActionPayload.NOVA_DASH -> blinkDoCinto(p, s);
			default -> { }
		}
	}

	/** Chamado quando o Deadpool leva dano (cura em combate fica lenta). */
	public static void onHurt(ServerPlayer p) {
		if (isDeadpool(p)) {
			state(p).combatTicks = 100; // 5 s em "combate"
		}
	}

	/** Limpa o estado do jogador no logout (sem vazamento de memória entre sessões). */
	public static void remove(java.util.UUID playerId) {
		STATES.remove(playerId);
	}

	// ------------------------------------------------------------- passiva + ticks

	/** Tick principal (chamado do PowerManager.tick quando o capacete é do Deadpool). */
	public static void tick(ServerPlayer p) {
		S s = state(p);
		ServerLevel level = p.serverLevel();

		// --- Passiva Fator de Cura: fora de combate cura bem mais rápido.
		if (s.combatTicks > 0) {
			s.combatTicks--;
		}
		int interval = s.combatTicks > 0 ? 60 : 20;
		if (s.tauntTicks > 0) {
			interval = 10; // provocação acelera a cura
		}
		s.healCounter++;
		if (s.healCounter >= interval && p.getHealth() < p.getMaxHealth()) {
			s.healCounter = 0;
			p.heal(1.0f);
		}

		// --- Pistolas Malucas: dispara os tiros agendados no alvo.
		if (s.burstTicks > 0) {
			s.burstTicks--;
			Entity target = s.burstTarget == null ? null : level.getEntity(s.burstTarget);
			if (target instanceof LivingEntity living && living.isAlive()
					&& living.distanceTo(p) <= 20.0) {
				living.hurt(p.damageSources().playerAttack(p), 1.5f);
				living.knockback(0.15, living.getX() - p.getX(), living.getZ() - p.getZ());
				level.sendParticles(ModParticles.FX_SPARK.get(),
						living.getX(), living.getY() + living.getBbHeight() * 0.6, living.getZ(),
						6, 0.2, 0.2, 0.2, 0.05);
				// Rastro do tiro (textura propria fx_streak) entre o jogador e o alvo.
				for (double t = 0.25; t <= 1.0; t += 0.25) {
					level.sendParticles(ModParticles.FX_STREAK.get(),
							p.getX() + (living.getX() - p.getX()) * t,
							p.getY() + 1.2 + ((living.getY() + living.getBbHeight() * 0.6) - (p.getY() + 1.2)) * t,
							p.getZ() + (living.getZ() - p.getZ()) * t,
							1, 0, 0, 0, 0);
				}
				level.playSound(null, living.getX(), living.getY(), living.getZ(),
						SoundEvents.DISPENSER_LAUNCH, SoundSource.PLAYERS, 0.6f, 1.4f);
			}
		}

		// --- Dança das Katanas: segurar = girar em volta (dano em área + quebra projéteis).
		if (s.katana) {
			if (--s.katanaSwing <= 0) {
				s.katanaSwing = 10;
				for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
						p.getBoundingBox().inflate(3.5), e -> e != p && e.isAlive())) {
					target.hurt(p.damageSources().playerAttack(p), 2.0f);
					target.knockback(0.4, target.getX() - p.getX(), target.getZ() - p.getZ());
				}
				level.sendParticles(ModParticles.FX_RING.get(), p.getX(), p.getY() + 1.0, p.getZ(),
						3, 0.3, 0.15, 0.3, 0.0);
				level.sendParticles(ModParticles.FX_SPARK.get(), p.getX(), p.getY() + 1.0, p.getZ(),
						8, 2.2, 0.6, 2.2, 0.15);
				level.playSound(null, p.getX(), p.getY(), p.getZ(),
						SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.8f, 1.1f);
				p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20, 0, false, true));
			}
			// Quebra projéteis pequenos por perto (NÃO mexe no míssil da Terra 2).
			for (Projectile proj : level.getEntitiesOfClass(Projectile.class,
					p.getBoundingBox().inflate(4.0), e -> e.isAlive() && !(e instanceof MissileEntity))) {
				proj.discard();
				level.sendParticles(ModParticles.FX_SPARK.get(),
						proj.getX(), proj.getY(), proj.getZ(), 8, 0.2, 0.2, 0.2, 0.1);
				level.playSound(null, proj.getX(), proj.getY(), proj.getZ(),
						SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 0.5f, 1.6f);
			}
		}

		// --- Provocação: inimigos perto passam a mirar nele.
		if (s.tauntTicks > 0) {
			s.tauntTicks--;
			if (s.tauntTicks % 10 == 0) {
				for (Monster mob : level.getEntitiesOfClass(Monster.class,
						p.getBoundingBox().inflate(24.0), e -> e.isAlive())) {
					mob.setTarget(p);
				}
			}
			if (s.tauntTicks % 20 == 0) {
				p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 0, false, true));
				p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, false, true));
			}
			if (s.tauntTicks == 0) {
				p.displayClientMessage(Component.translatable("msg.sentinela.deadpool.provocacao_fim"), true);
			}
		}

		// --- Ult Quarta Parede: buffs nele, erros nos inimigos, legendas engraçadas.
		if (s.ultTicks > 0) {
			s.ultTicks--;
			if (s.ultTicks % 40 == 0) {
				p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, false, true));
				p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 0, false, true));
				for (Monster mob : level.getEntitiesOfClass(Monster.class,
						p.getBoundingBox().inflate(16.0), e -> e.isAlive())) {
					mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, false, true));
					mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 0, false, true));
				}
			}
			if (s.ultTicks % 100 == 0) {
				p.displayClientMessage(Component.translatable("msg.sentinela.deadpool.ult_"
						+ (1 + (s.ultTicks / 100) % 3)), true);
			}
			if (s.ultTicks == 0) {
				p.displayClientMessage(Component.translatable("msg.sentinela.deadpool.ult_fim"), true);
			}
		}

		// Recargas.
		if (s.chimichangaCd > 0) s.chimichangaCd--;
		if (s.blinkCd > 0) s.blinkCd--;
		if (s.puloCd > 0) s.puloCd--;
		if (s.pistolasCd > 0) s.pistolasCd--;
		if (s.provocacaoCd > 0) s.provocacaoCd--;
		if (s.ultCd > 0) s.ultCd--;
	}

	// ------------------------------------------------------------- poderes ativos

	/** G — Chimichanga: cura um pouco e dá velocidade curta. */
	private static void chimichanga(ServerPlayer p, S s) {
		if (s.chimichangaCd > 0) {
			cooldown(p, s.chimichangaCd);
			return;
		}
		s.chimichangaCd = 20 * 30;
		p.heal(6.0f);
		p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 8, 1, false, true));
		p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 20 * 10, 0, false, true));
		p.level().playSound(null, p.getX(), p.getY(), p.getZ(),
				SoundEvents.GENERIC_EAT, SoundSource.PLAYERS, 1.0f, 1.0f);
		((ServerLevel) p.level()).sendParticles(ParticleTypes.HEART,
				p.getX(), p.getY() + 1.2, p.getZ(), 8, 0.4, 0.4, 0.4, 0.1);
		p.displayClientMessage(Component.translatable("msg.sentinela.deadpool.chimichanga"), true);
	}

	/** V (no ar) — Pulo Duplo acrobático. */
	private static void puloDuplo(ServerPlayer p, S s) {
		if (p.onGround() || s.puloCd > 0) {
			return;
		}
		s.puloCd = 20;
		Vec3 look = p.getLookAngle();
		p.setDeltaMovement(p.getDeltaMovement().x * 1.1 + look.x * 0.5,
				0.55,
				p.getDeltaMovement().z * 1.1 + look.z * 0.5);
		p.hurtMarked = true;
		((ServerLevel) p.level()).sendParticles(ModParticles.FX_SMOKE.get(),
				p.getX(), p.getY() + 0.2, p.getZ(), 8, 0.3, 0.1, 0.3, 0.05);
		p.displayClientMessage(Component.translatable("msg.sentinela.deadpool.pulo"), true);
	}

	/** B — Ult Quarta Parede: velocidade/tiros sobem, inimigos erram mais. */
	private static void ultQuartaParede(ServerPlayer p, S s) {
		if (s.ultCd > 0) {
			cooldown(p, s.ultCd);
			return;
		}
		s.ultCd = 20 * 60;
		s.ultTicks = 20 * 20;
		p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 1, false, true));
		p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 0, false, true));
		p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 0, false, true));
		p.level().playSound(null, p.getX(), p.getY(), p.getZ(),
				SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 0.7f, 1.2f);
		for (int h = 0; h < 6; h++) {
			((ServerLevel) p.level()).sendParticles(ModParticles.FX_GLOW.get(),
					p.getX(), p.getY() + 0.4 + h * 0.55, p.getZ(), 2, 0.35, 0.1, 0.35, 0.02);
		}
		p.displayClientMessage(Component.translatable("msg.sentinela.deadpool.ult"), true);
	}

	/** R — Pistolas Malucas: rajada rápida no inimigo mais perto à frente. */
	private static void pistolasMalucas(ServerPlayer p, S s) {
		if (s.pistolasCd > 0) {
			cooldown(p, s.pistolasCd);
			return;
		}
		LivingEntity target = nearestEnemy(p, 16.0);
		if (target == null) {
			p.displayClientMessage(Component.translatable("msg.sentinela.deadpool.sem_alvo"), true);
			return;
		}
		s.pistolasCd = 20 * 3;
		s.burstTicks = 5;
		s.burstTarget = target.getUUID();
		((ServerLevel) p.level()).sendParticles(ModParticles.FX_GLOW.get(), p.getX(), p.getY() + 1.25, p.getZ(), 3, 0.25, 0.15, 0.25, 0.1);
		p.level().playSound(null, p.getX(), p.getY(), p.getZ(),
				SoundEvents.DISPENSER_LAUNCH, SoundSource.PLAYERS, 1.0f, 0.9f);
		p.displayClientMessage(Component.translatable("msg.sentinela.deadpool.pistolas"), true);
	}

	/** F — Provocação: inimigos atacam ele; cura acelera durante. */
	private static void provocacao(ServerPlayer p, S s) {
		if (s.provocacaoCd > 0) {
			cooldown(p, s.provocacaoCd);
			return;
		}
		s.provocacaoCd = 20 * 20;
		s.tauntTicks = 20 * 10;
		p.level().playSound(null, p.getX(), p.getY(), p.getZ(),
				SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 0.8f, 1.4f);
		p.displayClientMessage(Component.translatable("msg.sentinela.deadpool.provocacao"), true);
	}

	/** C — Blink do Cinto: teleporte curtinho na direção da mira. */
	private static void blinkDoCinto(ServerPlayer p, S s) {
		if (s.blinkCd > 0) {
			cooldown(p, s.blinkCd);
			return;
		}
		s.blinkCd = 20 * 3;
		ServerLevel level = (ServerLevel) p.level();
		Vec3 start = p.position().add(0, p.getEyeHeight(), 0);
		Vec3 end = start.add(p.getLookAngle().scale(8.0));
		BlockHitResult hit = level.clip(new ClipContext(start, end,
				ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
		Vec3 dest = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation();

		// Acha um espaço seguro (2 blocos livres) perto do destino.
		double bestY = dest.y;
		for (double dy = 0; dy <= 3.0; dy += 1.0) {
			AABB box = p.getBoundingBox().move(dest.x - p.getX(), (dest.y + dy) - p.getY(), dest.z - p.getZ());
			if (level.noCollision(p, box)) {
				bestY = dest.y + dy;
				break;
			}
		}
		level.sendParticles(ModParticles.FX_SPARK.get(), p.getX(), p.getY() + 1.0, p.getZ(), 24, 0.5, 0.8, 0.5, 0.2);
		p.teleportTo(dest.x, bestY, dest.z);
		level.sendParticles(ModParticles.FX_SPARK.get(), dest.x, bestY + 1.0, dest.z, 24, 0.5, 0.8, 0.5, 0.2);
		level.sendParticles(ModParticles.FX_GLOW.get(), dest.x, bestY + 1.0, dest.z, 3, 0.2, 0.4, 0.2, 0.05);
		level.playSound(null, dest.x, bestY, dest.z,
				SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8f, 1.1f);
		p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 15, 0, false, false));
		p.displayClientMessage(Component.translatable("msg.sentinela.deadpool.blink"), true);
	}

	// ------------------------------------------------------------- utilidades

	/** Inimigo vivo mais perto do jogador (monstros primeiro, até 24 blocos). */
	private static LivingEntity nearestEnemy(ServerPlayer p, double range) {
		LivingEntity best = null;
		double bestDist = range * range;
		for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class,
				p.getBoundingBox().inflate(range), e -> e != p && e.isAlive()
						&& !(e instanceof net.minecraft.world.entity.player.Player))) {
			double d = e.distanceToSqr(p);
			if (d < bestDist) {
				bestDist = d;
				best = e;
			}
		}
		return best;
	}

	private static void cooldown(ServerPlayer p, int ticksLeft) {
		p.displayClientMessage(Component.translatable("msg.sentinela.deadpool.cooldown",
				String.format("%.1f", ticksLeft / 20.0)), true);
	}
}

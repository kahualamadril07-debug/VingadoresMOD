package com.sentinela.power;

import com.sentinela.registry.ModParticles;

import com.sentinela.Config;
import com.sentinela.block.CorruptionHelper;
import com.sentinela.entity.MissileEntity;
import com.sentinela.incursion.IncursionManager;
import com.sentinela.net.ActionPayload;
import com.sentinela.net.Payloads;
import com.sentinela.net.PowerSyncPayload;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import org.joml.Vector3f;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Todos os poderes do Sentinela, rodando no servidor. */
public final class PowerManager {
	private PowerManager() {}

	private static final Map<UUID, PowerState> STATES = new HashMap<>();
	private static final ParticleOptions GOLD = new net.minecraft.core.particles.DustParticleOptions(new Vector3f(1.0f, 0.78f, 0.1f), 1.3f);

	private static final float FLY_SPEED_NORMAL = 0.07f;
	private static final float FLY_SPEED_TOTAL = 0.18f;

	public static PowerState get(ServerPlayer player) {
		return STATES.computeIfAbsent(player.getUUID(), id -> new PowerState());
	}

	public static boolean isTotal(ServerPlayer player) {
		return get(player).totalTicks > 0;
	}

	public static void remove(UUID id) {
		STATES.remove(id);
	}

	public static void reset() {
		STATES.clear();
	}

	public static void refill(ServerPlayer player) {
		get(player).energy = Config.ENERGY_MAX;
	}

	/** Zera estados temporarios no respawn (nada de "segurar" ou escudo atravessando a morte). */
	public static void onPlayerRespawn(ServerPlayer player) {
		PowerState s = get(player);
		s.holding = false;
		s.shieldTicks = 0;
	}

	/** Reenvia o estado dos poderes para o cliente (login, respawn e troca de dimensao). */
	public static void syncState(ServerPlayer player) {
		PowerState s = get(player);
		Payloads.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
				new PowerSyncPayload(s.energy, s.flight, s.totalTicks, s.holding, s.speed, s.shieldTicks));
	}

	// ------------------------------------------------- persistencia (relogar/reiniciar)

	/** Carrega energia/voo salvos do jogador. Chamado no login ANTES do syncAbilities. */
	public static void loadFrom(ServerPlayer player) {
		net.minecraft.nbt.CompoundTag tag = player.getPersistentData().getCompound("sentinela_power");
		if (tag.contains("energy", 99)) {
			PowerState s = get(player);
			s.energy = Math.max(0.0f, Math.min(Config.ENERGY_MAX, tag.getFloat("energy")));
			s.flight = tag.getBoolean("flight");
		}
	}

	/** Salva energia/voo no jogador (logout, autosave e clone). */
	public static void saveTo(ServerPlayer player) {
		PowerState s = get(player);
		net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
		tag.putFloat("energy", s.energy);
		tag.putBoolean("flight", s.flight);
		player.getPersistentData().put("sentinela_power", tag);
	}

	/** No respawn: copia os dados salvos e zera estados temporarios. */
	public static void copyOnClone(net.minecraft.world.entity.player.Player oldPlayer, net.minecraft.world.entity.player.Player newPlayer) {
		if (oldPlayer.getPersistentData().contains("sentinela_power", 10)) {
			newPlayer.getPersistentData().put("sentinela_power",
					oldPlayer.getPersistentData().getCompound("sentinela_power").copy());
		}
		PowerState s = get((ServerPlayer) newPlayer);
		s.holding = false;
		s.shieldTicks = 0;
	}

	/**
	 * Chamado quando o jogador entra: se o estado novo diz que ele nao esta voando,
	 * desliga o voo do jogo (evita "voo fantasma" salvo da sessao anterior).
	 */
	public static void syncAbilities(ServerPlayer player) {
		PowerState s = get(player);
		if (!s.flight && s.totalTicks <= 0 && !player.getAbilities().instabuild && !player.isSpectator()) {
			Abilities abilities = player.getAbilities();
			if (abilities.mayfly || abilities.flying) {
				abilities.mayfly = false;
				abilities.flying = false;
				abilities.setFlyingSpeed(0.05f);
				player.onUpdateAbilities();
			}
		}
	}

	// ------------------------------------------------------------------ acoes

	public static void handleAction(ServerPlayer player, int action) {
		PowerState s = get(player);
		switch (action) {
			case ActionPayload.FLIGHT -> toggleFlight(player, s);
			case ActionPayload.RETURN_MISSILE -> returnMissile(player, s);
			case ActionPayload.TOTAL_MODE -> startTotal(player, s);
			case ActionPayload.HOLD_START -> startHold(player, s);
			case ActionPayload.HOLD_STOP -> s.holding = false;
			case ActionPayload.ENERGY_BLAST -> energyBlast(player, s);
			case ActionPayload.FORCE_FIELD -> forceField(player, s);
			case ActionPayload.NOVA_DASH -> novaDash(player, s);
			case ActionPayload.RAIO_START -> com.sentinela.power.RaioBeam.start(player);
			case ActionPayload.RAIO_STOP -> com.sentinela.power.RaioBeam.stop(player);
			case ActionPayload.SPEED_TOGGLE -> toggleSpeed(player, s);
			case ActionPayload.PUNCH_START -> s.charging = true;
			case ActionPayload.PUNCH_STOP -> doPunch(player, s);
			default -> { }
		}
	}

	private static void toggleFlight(ServerPlayer p, PowerState s) {
		// Durante o Modo Total o voo fica travado: desligar no meio do Total
		// fazia o jogador cair no meio da transformacao.
		if (s.totalTicks > 0) {
			s.flight = true;
			applyFlight(p, s);
			return;
		}
		s.flight = !s.flight;
		applyFlight(p, s);
		p.displayClientMessage(Component.translatable(s.flight ? "msg.sentinela.flight_on" : "msg.sentinela.flight_off"), true);
	}

	private static void applyFlight(ServerPlayer p, PowerState s) {
		Abilities abilities = p.getAbilities();
		if (s.flight || s.totalTicks > 0) {
			abilities.mayfly = true;
			abilities.flying = true;
			abilities.setFlyingSpeed(s.totalTicks > 0 ? FLY_SPEED_TOTAL : FLY_SPEED_NORMAL);
		} else if (!abilities.instabuild && !p.isSpectator()) {
			abilities.mayfly = false;
			abilities.flying = false;
			abilities.setFlyingSpeed(0.05f);
		}
		p.onUpdateAbilities();
	}

	// ---------------------------------------------------------- rajada de energia

	private static void energyBlast(ServerPlayer p, PowerState s) {
		if (s.blastCooldown > 0 || !spendEnergy(p, s, 18.0f)) return;
		ServerLevel level = p.serverLevel();
		Vec3 eye = p.getEyePosition();
		Vec3 look = p.getViewVector(1.0f).normalize();
		int hits = 0;
		for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
				p.getBoundingBox().expandTowards(look.scale(24.0)).inflate(3.0),
				e -> e != p && e.isAlive())) {
			Vec3 delta = target.getBoundingBox().getCenter().subtract(eye);
			double distance = delta.length();
			if (distance > 24.0 || distance < 0.01 || delta.normalize().dot(look) < 0.88) continue;
			if (target.hurt(level.damageSources().playerAttack(p), s.totalTicks > 0 ? 28.0f : 16.0f)) {
				Vec3 push = look.scale(1.35).add(0, 0.25, 0);
				target.setDeltaMovement(target.getDeltaMovement().add(push));
				target.hasImpulse = true;
				target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), 40));
				hits++;
			}
		}
		Vec3 end = eye.add(look.scale(5.0));
		level.sendParticles(ModParticles.FX_RING.get(), end.x, end.y, end.z, 2, 0.3, 0.3, 0.3, 0);
		level.sendParticles(ModParticles.FX_GLOW.get(), end.x, end.y, end.z, 14, 0.45, 0.45, 0.45, 0.12);
		level.sendParticles(ModParticles.FX_STREAK.get(), end.x, end.y, end.z, 8, 0.35, 0.35, 0.35, 0.16);
		level.playSound(null, p.blockPosition(), SoundEvents.GUARDIAN_ATTACK, SoundSource.PLAYERS, 1.4f, 0.65f);
		s.blastCooldown = 40;
		p.displayClientMessage(Component.literal(hits > 0 ? "Rajada de energia!" : "Rajada disparada!"), true);
	}

	// ---------------------------------------------------------- campo de forca

	private static void forceField(ServerPlayer p, PowerState s) {
		if (s.shieldTicks > 0) {
			// Desligar na mao: a recarga comeca agora (10 s), nao na ativacao.
			s.shieldTicks = 0;
			s.shieldCooldown = 20 * 10;
			p.displayClientMessage(Component.literal("Campo de força desativado."), true);
			return;
		}
		if (s.shieldCooldown > 0 || !spendEnergy(p, s, 24.0f)) return;
		s.shieldTicks = 20 * 8;
		// A recarga de 10 s comeca quando o campo termina (ver tick), nao agora.
		ServerLevel level = p.serverLevel();
		level.sendParticles(ModParticles.FX_RING.get(), p.getX(), p.getY() + 1, p.getZ(), 2, 0.2, 0.2, 0.2, 0);
		level.sendParticles(ModParticles.FX_GLOW.get(), p.getX(), p.getY() + 1, p.getZ(), 22, 1.1, 1.0, 1.1, 0.08);
		level.playSound(null, p.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0f, 1.6f);
		p.displayClientMessage(Component.literal("Campo de força ativado por 8 segundos."), true);
	}

	// ---------------------------------------------------------- investida nova

	private static void novaDash(ServerPlayer p, PowerState s) {
		if (s.dashCooldown > 0 || !spendEnergy(p, s, 12.0f)) return;
		Vec3 look = p.getViewVector(1.0f).normalize();
		Vec3 velocity = look.scale(s.totalTicks > 0 ? 3.5 : 2.5).add(0, 0.22, 0);
		p.setDeltaMovement(velocity);
		p.hasImpulse = true;
		p.fallDistance = 0;
		ServerLevel level = p.serverLevel();
		level.sendParticles(ModParticles.FX_RING.get(), p.getX(), p.getY() + 1, p.getZ(), 2, 0.2, 0.2, 0.2, 0);
		level.sendParticles(ModParticles.FX_GLOW.get(), p.getX(), p.getY() + 0.8, p.getZ(), 10, 0.45, 0.65, 0.45, 0.12);
		level.sendParticles(ModParticles.FX_STREAK.get(), p.getX(), p.getY() + 0.8, p.getZ(), 10, 0.35, 0.5, 0.35, 0.18);
		level.playSound(null, p.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.1f, 0.8f);
		s.dashCooldown = 30;
	}

	private static boolean spendEnergy(ServerPlayer p, PowerState s, float cost) {
		if (s.totalTicks > 0) return true;
		if (s.energy < cost) {
			p.displayClientMessage(Component.translatable("msg.sentinela.no_energy"), true);
			return false;
		}
		s.energy -= cost;
		return true;
	}

	// ---------------------------------------------------------- devolver missil

	private static void returnMissile(ServerPlayer p, PowerState s) {
		if (s.returnCooldown > 0) {
			return;
		}
		boolean total = s.totalTicks > 0;
		if (!total && s.energy < Config.RETURN_COST) {
			p.displayClientMessage(Component.translatable("msg.sentinela.no_energy"), true);
			return;
		}

		ServerLevel level = p.serverLevel();
		Vec3 eye = p.getEyePosition();
		Vec3 look = p.getViewVector(1.0f);
		List<MissileEntity> candidates = level.getEntitiesOfClass(
				MissileEntity.class,
				p.getBoundingBox().inflate(Config.RETURN_RANGE),
				m -> !m.isReturned() && m.position().subtract(eye).normalize().dot(look) > 0.5);

		Optional<MissileEntity> target = candidates.stream().min(Comparator.comparingDouble(m -> m.distanceToSqr(p)));
		if (target.isEmpty()) {
			p.displayClientMessage(Component.translatable("msg.sentinela.no_missile"), true);
			return;
		}

		MissileEntity missile = target.get();
		Vec3 direction = IncursionManager.isActive() ? Config.skyDir(IncursionManager.closeness()) : look;
		missile.redirect(p, direction);

		if (!total) {
			s.energy -= Config.RETURN_COST;
		}
		s.returnCooldown = Config.RETURN_COOLDOWN;

		level.sendParticles(ModParticles.FX_RING.get(), missile.getX(), missile.getY(), missile.getZ(), 2, 0.4, 0.4, 0.4, 0);
		level.sendParticles(ModParticles.FX_GLOW.get(), missile.getX(), missile.getY(), missile.getZ(), 10, 0.5, 0.5, 0.5, 0.0);
		level.playSound(null, p.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.2f, 1.2f);
		p.displayClientMessage(Component.translatable("msg.sentinela.missile_returned"), true);
	}

	// ---------------------------------------------------------- modo total

	private static void startTotal(ServerPlayer p, PowerState s) {
		if (!gastar(p, s, 25.0f)) return;
		if (s.totalTicks > 0) {
			return;
		}
		if (s.energy < Config.ENERGY_MAX - 0.01f) {
			p.displayClientMessage(Component.translatable("msg.sentinela.total_need_full"), true);
			return;
		}
		s.totalTicks = Config.TOTAL_DURATION;
		s.flight = true;
		applyFlight(p, s);

		ServerLevel level = p.serverLevel();
		level.sendParticles(ModParticles.FX_SMOKE.get(), p.getX(), p.getY() + 1.0, p.getZ(), 6, 1.0, 0.8, 1.0, 0.05);
		level.sendParticles(ModParticles.FX_RING.get(), p.getX(), p.getY() + 1.0, p.getZ(), 4, 0.6, 0.4, 0.6, 0);
		level.sendParticles(ModParticles.FX_GLOW.get(), p.getX(), p.getY() + 1.0, p.getZ(), 26, 1.5, 1.0, 1.5, 0.1);
		level.playSound(null, p.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 2.0f, 1.4f);

		// onda de choque: empurra tudo em volta
		for (Entity e : level.getEntities(p, p.getBoundingBox().inflate(10.0), x -> x instanceof LivingEntity)) {
			Vec3 push = e.position().subtract(p.position()).multiply(1.0, 0.0, 1.0);
			push = push.lengthSqr() > 1.0E-4 ? push.normalize() : new Vec3(0, 0, 1);
			e.setDeltaMovement(e.getDeltaMovement().add(push.x * 1.6, 0.7, push.z * 1.6));
			e.hasImpulse = true;
		}
		p.displayClientMessage(Component.translatable("msg.sentinela.total_start"), true);
	}

	private static final net.minecraft.world.entity.ai.attributes.AttributeModifier SPEED_MOD =
			new net.minecraft.world.entity.ai.attributes.AttributeModifier(
					java.util.UUID.fromString("9f1c1d5e-5a4e-4f7a-9d2b-6c8e0a1b3c7d"),
					"sentinela_speed", 3.2,
					net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION);

	private static void toggleSpeed(ServerPlayer p, PowerState s) {
		s.speed = !s.speed;
		var attr = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
		if (s.speed) {
			if (!gastar(p, s, 10.0f)) {
				s.speed = false;
				return;
			}
			attr.addTransientModifier(SPEED_MOD);
			p.level().playSound(null, p.getX(), p.getY(), p.getZ(),
					SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.5f, 1.5f);
			p.displayClientMessage(Component.translatable("msg.sentinela.velocidade_on"), true);
		} else {
			attr.removeModifier(SPEED_MOD);
			p.displayClientMessage(Component.translatable("msg.sentinela.velocidade_off"), true);
		}
		syncState(p);
	}

	private static void doPunch(ServerPlayer p, PowerState s) {
		int charge = s.punchCharge;
		s.punchCharge = 0;
		s.charging = false;
		float k = Math.min(1.0f, charge / 60.0f);
		if (!gastar(p, s, 12.0f + 10.0f * k)) {
			return;
		}
		net.minecraft.world.phys.Vec3 look = p.getViewVector(1.0f);
		net.minecraft.world.phys.Vec3 from = p.getEyePosition();
		LivingEntity target = null;
		double best = 4.5;
		for (Entity e : p.level().getEntities(p, p.getBoundingBox().inflate(5), e2 -> e2 instanceof LivingEntity)) {
			net.minecraft.world.phys.Vec3 d = e.position().add(0, e.getBbHeight() / 2.0, 0).subtract(from);
			double dist = d.length();
			if (dist > 0.1 && dist < best && d.normalize().dot(look) > 0.72) {
				best = dist;
				target = (LivingEntity) e;
			}
		}
		ServerLevel level = p.serverLevel();
		p.level().playSound(null, p.getX(), p.getY(), p.getZ(),
				SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.0f, 0.7f);
		if (target != null) {
			target.hurt(p.damageSources().playerAttack(p), 8.0f + 26.0f * k);
			target.knockback(1.2 + 5.5 * k, target.getX() - p.getX(), target.getZ() - p.getZ());
			target.setDeltaMovement(target.getDeltaMovement().add(0, 0.45 + 0.85 * k, 0));
			level.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY() + 1.0, target.getZ(), 1, 0, 0, 0, 0);
			for (int i = 0; i < 16 + (int) (20 * k); i++) {
				double a = 2 * Math.PI * i / (16 + 20 * k);
				level.sendParticles(GOLD,
						target.getX() + Math.cos(a) * (1.2 + 2.5 * k),
						target.getY() + 0.3,
						target.getZ() + Math.sin(a) * (1.2 + 2.5 * k),
						1, 0.05, 0.05, 0.05, 0.15);
			}
			level.playSound(null, target.getX(), target.getY(), target.getZ(),
					SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 0.8f, 0.6f);
		}
		syncState(p);
	}

	private static boolean gastar(ServerPlayer p, PowerState s, float custo) {
		if (s.energy < custo) {
			p.displayClientMessage(Component.translatable("msg.sentinela.sem_energia"), true);
			return false;
		}
		s.energy -= custo;
		return true;
	}

	private static void tickTotal(ServerPlayer p, PowerState s, ServerLevel level) {
		s.totalTicks--;
		s.energy = Config.ENERGY_MAX;

		if (s.totalTicks % 10 == 0) {
			p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 3, false, false, true));
			p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 2, false, false, true));
			p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 3, false, false, true));
			p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 1, false, false, true));
			CorruptionHelper.purify(level, p.blockPosition(), Config.PURIFY_RADIUS);
			for (Monster mob : level.getEntitiesOfClass(Monster.class, p.getBoundingBox().inflate(6.0), m -> true)) {
				mob.setSecondsOnFire(3);
			}
		}

		if (s.totalTicks <= 0) {
			s.totalTicks = 0;
			s.energy = 20.0f;
			if (s.flight) {
				applyFlight(p, s);
			}
			p.displayClientMessage(Component.translatable("msg.sentinela.total_end"), true);
		}
	}

	// ---------------------------------------------------- segurar a Terra 2

	private static void startHold(ServerPlayer p, PowerState s) {
		// So no Overworld: sem se esconder no Espaco para empurrar a Terra 2 de gratis.
		if (p.serverLevel().dimension() != net.minecraft.world.level.Level.OVERWORLD) {
			p.displayClientMessage(Component.translatable("msg.sentinela.hold_only_overworld"), true);
			return;
		}
		if (!IncursionManager.isActive()) {
			p.displayClientMessage(Component.translatable("msg.sentinela.no_incursion"), true);
			return;
		}
		if (IncursionManager.closeness() < Config.HOLD_MIN_CLOSENESS) {
			p.displayClientMessage(Component.translatable("msg.sentinela.too_far"), true);
			return;
		}
		if (p.getXRot() > -10.0f) {
			p.displayClientMessage(Component.translatable("msg.sentinela.look_up"), true);
			return;
		}
		if (s.totalTicks <= 0 && s.energy <= 0.0f) {
			p.displayClientMessage(Component.translatable("msg.sentinela.no_energy"), true);
			return;
		}
		s.holding = true;
	}

	private static void tickHold(ServerPlayer p, PowerState s, ServerLevel level) {
		if (!s.holding) {
			return;
		}
		// Fora do Overworld o empurrao pausa (anti-exploit), mas segurar continua.
		if (p.serverLevel().dimension() != net.minecraft.world.level.Level.OVERWORLD) {
			return;
		}
		boolean total = s.totalTicks > 0;
		if (!IncursionManager.isActive()) {
			s.holding = false;
			return;
		}
		// Olhou para baixo: pausa o empurrao, mas NAO cancela o segurar.
		// Antes, um toque rapido para baixo obrigava a apertar H de novo
		// mesmo com a tecla ainda presa.
		if (p.getXRot() > -10.0f) {
			return;
		}
		if (!total && s.energy <= 0.0f) {
			s.holding = false;
			p.displayClientMessage(Component.translatable("msg.sentinela.no_energy"), true);
			return;
		}
		if (!total) {
			s.energy = Math.max(0.0f, s.energy - Config.HOLD_COST);
		}
		IncursionManager.push(total ? Config.PUSH_TOTAL : Config.PUSH_BASE);

		Vec3 eye = p.getEyePosition();
		Vec3 look = p.getViewVector(1.0f);
		level.sendParticles(ModParticles.FX_GLOW.get(), eye.x + look.x, eye.y + look.y - 0.4, eye.z + look.z, 3, 0.3, 0.3, 0.3, 0.02);
		level.sendParticles(ModParticles.FX_STREAK.get(), eye.x + look.x * 2, eye.y + look.y * 2, eye.z + look.z * 2, 1, 0.2, 0.2, 0.2, 0.05);
	}

	// ------------------------------------------------------------------ tick

	public static void tick(MinecraftServer server) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			PowerState s = get(p);
			if (!p.isAlive()) {
				s.holding = false;
				s.totalTicks = 0;
				s.shieldTicks = 0;
				continue;
			}
			ServerLevel level = p.serverLevel();

			// Sentinela: heroísmo cósmico — muito mais resistente, sem dano de queda.
			p.fallDistance = 0.0f;
			if (p.tickCount % 40 == 0) {
				p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 1, false, true));
				p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1, false, true));
			}
			// Energia: regeneracao + fraqueza quando quase vazia (mecanica de traje dos mods de heroi).
			if (!s.holding && s.totalTicks == 0 && s.energy < Config.ENERGY_MAX) {
				s.energy = Math.min(Config.ENERGY_MAX, s.energy + 0.25f);
			}
			if (s.energy < Config.ENERGY_MAX * 0.2f) {
				p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, true));
				p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 0, false, true));
			}
			// Regeneracao do Sentinela.
			if (p.tickCount % 40 == 0 && p.getHealth() < p.getMaxHealth()) {
				p.heal(1.0f);
			}
			// Super velocidade: drena energia; sem energia desliga.
			if (s.speed) {
				var attrSpd = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
				if (!attrSpd.hasModifier(SPEED_MOD)) {
					attrSpd.addTransientModifier(SPEED_MOD);
				}
				s.energy = Math.max(0.0f, s.energy - 0.5f);
				if (s.energy <= 0.0f) {
					toggleSpeed(p, s);
				}
			}
			// Carga do soco.
			if (s.charging && s.punchCharge < 60) {
				s.punchCharge++;
			}

			if (s.returnCooldown > 0) s.returnCooldown--;
			if (s.blastCooldown > 0) s.blastCooldown--;
			if (s.shieldCooldown > 0) s.shieldCooldown--;
			if (s.dashCooldown > 0) s.dashCooldown--;
			if (s.shieldTicks > 0) {
				s.shieldTicks--;
				// Aplica o efeito 1x por segundo (dura 40 ticks), nao todo tick:
				// todo tick criava um objeto novo e piscava o efeito.
				if (s.shieldTicks % 20 == 0) {
					p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 40, 3, false, false, true));
				}
				if (p.tickCount % 3 == 0) {
					level.sendParticles(ModParticles.FX_GLOW.get(), p.getX(), p.getY() + 1.0, p.getZ(), 5, 0.75, 1.0, 0.75, 0.02);
					level.sendParticles(ModParticles.FX_RING.get(), p.getX(), p.getY() + 1.0, p.getZ(), 1, 0.7, 0.8, 0.7, 0.01);
				}
				if (s.shieldTicks == 0) {
					s.shieldCooldown = 20 * 10;
					p.displayClientMessage(Component.literal("Campo de força encerrado."), true);
				}
			}
			// reaplica o voo depois de respawn / troca de dimensao
			if (s.flight && !p.getAbilities().mayfly) {
				applyFlight(p, s);
			}

			if (s.totalTicks > 0) {
				tickTotal(p, s, level);
			}
			tickHold(p, s, level);

			if (!s.holding && s.totalTicks <= 0) {
				s.energy = Math.min(Config.ENERGY_MAX, s.energy + Config.ENERGY_REGEN);
			}

			boolean total = s.totalTicks > 0;
			if ((s.flight && p.getAbilities().flying) || total) {
				aura(p, total, level);
			}

			if (server.getTickCount() % 5 == 0) {
				Payloads.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p),
						new PowerSyncPayload(s.energy, s.flight, s.totalTicks, s.holding, s.speed, s.shieldTicks));
			}
			// Autosave a cada 10s: energia/voo nunca viram "recarga gratis" ao relogar.
			if (server.getTickCount() % 200 == 0) {
				saveTo(p);
			}
		}
	}

	private static void aura(ServerPlayer p, boolean total, ServerLevel level) {
		if (p.tickCount % 2 != 0) {
			return;
		}
		level.sendParticles(ModParticles.FX_GLOW.get(), p.getX(), p.getY() + 0.9, p.getZ(), total ? 8 : 3, 0.35, 0.6, 0.35, 0.0);
		if (total) {
			level.sendParticles(ModParticles.FX_STREAK.get(), p.getX(), p.getY() + 1.0, p.getZ(), 2, 0.5, 0.8, 0.5, 0.03);
		}
	}
}

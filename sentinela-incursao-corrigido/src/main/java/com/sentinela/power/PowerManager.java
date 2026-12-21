package com.sentinela.power;

import com.sentinela.Config;
import com.sentinela.block.CorruptionHelper;
import com.sentinela.entity.MissileEntity;
import com.sentinela.incursion.IncursionManager;
import com.sentinela.net.ActionPayload;
import com.sentinela.net.PowerSyncPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerAbilities;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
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
	private static final DustParticleEffect GOLD = new DustParticleEffect(new Vector3f(1.0f, 0.78f, 0.1f), 1.3f);

	private static final float FLY_SPEED_NORMAL = 0.07f;
	private static final float FLY_SPEED_TOTAL = 0.18f;

	public static PowerState get(ServerPlayerEntity player) {
		return STATES.computeIfAbsent(player.getUuid(), id -> new PowerState());
	}

	public static boolean isTotal(ServerPlayerEntity player) {
		return get(player).totalTicks > 0;
	}

	public static void remove(UUID id) {
		STATES.remove(id);
	}

	public static void reset() {
		STATES.clear();
	}

	public static void refill(ServerPlayerEntity player) {
		get(player).energy = Config.ENERGY_MAX;
	}

	/**
	 * Chamado quando o jogador entra: se o estado novo diz que ele nao esta voando,
	 * desliga o voo do jogo (evita "voo fantasma" salvo da sessao anterior).
	 */
	public static void syncAbilities(ServerPlayerEntity player) {
		PowerState s = get(player);
		if (!s.flight && s.totalTicks <= 0 && !player.isCreative() && !player.isSpectator()) {
			PlayerAbilities abilities = player.getAbilities();
			if (abilities.allowFlying || abilities.flying) {
				abilities.allowFlying = false;
				abilities.flying = false;
				abilities.setFlySpeed(0.05f);
				player.sendAbilitiesUpdate();
			}
		}
	}

	// ------------------------------------------------------------------ acoes

	public static void handleAction(ServerPlayerEntity player, int action) {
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
			default -> { }
		}
	}

	private static void toggleFlight(ServerPlayerEntity p, PowerState s) {
		// Durante o Modo Total o voo fica travado: desligar no meio do Total
		// fazia o jogador cair no meio da transformacao.
		if (s.totalTicks > 0) {
			s.flight = true;
			applyFlight(p, s);
			return;
		}
		s.flight = !s.flight;
		applyFlight(p, s);
		p.sendMessage(Text.translatable(s.flight ? "msg.sentinela.flight_on" : "msg.sentinela.flight_off"), true);
	}

	private static void applyFlight(ServerPlayerEntity p, PowerState s) {
		PlayerAbilities abilities = p.getAbilities();
		if (s.flight || s.totalTicks > 0) {
			abilities.allowFlying = true;
			abilities.flying = true;
			abilities.setFlySpeed(s.totalTicks > 0 ? FLY_SPEED_TOTAL : FLY_SPEED_NORMAL);
		} else if (!p.isCreative() && !p.isSpectator()) {
			abilities.allowFlying = false;
			abilities.flying = false;
			abilities.setFlySpeed(0.05f);
		}
		p.sendAbilitiesUpdate();
	}

	// ---------------------------------------------------------- rajada de energia

	private static void energyBlast(ServerPlayerEntity p, PowerState s) {
		if (s.blastCooldown > 0 || !spendEnergy(p, s, 18.0f)) return;
		ServerWorld world = p.getServerWorld();
		Vec3d eye = p.getEyePos();
		Vec3d look = p.getRotationVec(1.0f).normalize();
		int hits = 0;
		for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class,
				p.getBoundingBox().stretch(look.multiply(24.0)).expand(3.0),
				e -> e != p && e.isAlive())) {
			Vec3d delta = target.getBoundingBox().getCenter().subtract(eye);
			double distance = delta.length();
			if (distance > 24.0 || distance < 0.01 || delta.normalize().dotProduct(look) < 0.88) continue;
			if (target.damage(world.getDamageSources().playerAttack(p), s.totalTicks > 0 ? 28.0f : 16.0f)) {
				Vec3d push = look.multiply(1.35).add(0, 0.25, 0);
				target.addVelocity(push.x, push.y, push.z);
				target.velocityModified = true;
				target.setFireTicks(Math.max(target.getFireTicks(), 40));
				hits++;
			}
		}
		Vec3d end = eye.add(look.multiply(5.0));
		world.spawnParticles(ParticleTypes.FLASH, end.x, end.y, end.z, 1, 0, 0, 0, 0);
		world.spawnParticles(GOLD, end.x, end.y, end.z, 35, 0.45, 0.45, 0.45, 0.12);
		world.spawnParticles(ParticleTypes.END_ROD, end.x, end.y, end.z, 18, 0.35, 0.35, 0.35, 0.16);
		world.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_GUARDIAN_ATTACK, SoundCategory.PLAYERS, 1.4f, 0.65f);
		s.blastCooldown = 40;
		p.sendMessage(Text.literal(hits > 0 ? "Rajada de energia!" : "Rajada disparada!"), true);
	}

	// ---------------------------------------------------------- campo de forca

	private static void forceField(ServerPlayerEntity p, PowerState s) {
		if (s.shieldTicks > 0) {
			// Desligar na mao: a recarga comeca agora (10 s), nao na ativacao.
			s.shieldTicks = 0;
			s.shieldCooldown = 20 * 10;
			p.sendMessage(Text.literal("Campo de força desativado."), true);
			return;
		}
		if (s.shieldCooldown > 0 || !spendEnergy(p, s, 24.0f)) return;
		s.shieldTicks = 20 * 8;
		// A recarga de 10 s comeca quando o campo termina (ver tick), nao agora.
		ServerWorld world = p.getServerWorld();
		world.spawnParticles(ParticleTypes.FLASH, p.getX(), p.getY() + 1, p.getZ(), 1, 0, 0, 0, 0);
		world.spawnParticles(GOLD, p.getX(), p.getY() + 1, p.getZ(), 65, 1.1, 1.0, 1.1, 0.08);
		world.playSound(null, p.getBlockPos(), SoundEvents.ITEM_TOTEM_USE, SoundCategory.PLAYERS, 1.0f, 1.6f);
		p.sendMessage(Text.literal("Campo de força ativado por 8 segundos."), true);
	}

	// ---------------------------------------------------------- investida nova

	private static void novaDash(ServerPlayerEntity p, PowerState s) {
		if (s.dashCooldown > 0 || !spendEnergy(p, s, 12.0f)) return;
		Vec3d look = p.getRotationVec(1.0f).normalize();
		Vec3d velocity = look.multiply(s.totalTicks > 0 ? 3.5 : 2.5).add(0, 0.22, 0);
		p.setVelocity(velocity);
		p.velocityModified = true;
		p.fallDistance = 0;
		ServerWorld world = p.getServerWorld();
		world.spawnParticles(ParticleTypes.FLASH, p.getX(), p.getY() + 1, p.getZ(), 1, 0, 0, 0, 0);
		world.spawnParticles(GOLD, p.getX(), p.getY() + 0.8, p.getZ(), 28, 0.45, 0.65, 0.45, 0.12);
		world.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 0.8, p.getZ(), 16, 0.35, 0.5, 0.35, 0.18);
		world.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_FIREWORK_ROCKET_LAUNCH, SoundCategory.PLAYERS, 1.1f, 0.8f);
		s.dashCooldown = 30;
	}

	private static boolean spendEnergy(ServerPlayerEntity p, PowerState s, float cost) {
		if (s.totalTicks > 0) return true;
		if (s.energy < cost) {
			p.sendMessage(Text.translatable("msg.sentinela.no_energy"), true);
			return false;
		}
		s.energy -= cost;
		return true;
	}

	// ---------------------------------------------------------- devolver missil

	private static void returnMissile(ServerPlayerEntity p, PowerState s) {
		if (s.returnCooldown > 0) {
			return;
		}
		boolean total = s.totalTicks > 0;
		if (!total && s.energy < Config.RETURN_COST) {
			p.sendMessage(Text.translatable("msg.sentinela.no_energy"), true);
			return;
		}

		ServerWorld world = p.getServerWorld();
		Vec3d eye = p.getEyePos();
		Vec3d look = p.getRotationVec(1.0f);
		List<MissileEntity> candidates = world.getEntitiesByClass(
				MissileEntity.class,
				p.getBoundingBox().expand(Config.RETURN_RANGE),
				m -> !m.isReturned() && m.getPos().subtract(eye).normalize().dotProduct(look) > 0.5);

		Optional<MissileEntity> target = candidates.stream().min(Comparator.comparingDouble(m -> m.squaredDistanceTo(p)));
		if (target.isEmpty()) {
			p.sendMessage(Text.translatable("msg.sentinela.no_missile"), true);
			return;
		}

		MissileEntity missile = target.get();
		Vec3d direction = IncursionManager.isActive() ? Config.skyDir(IncursionManager.closeness()) : look;
		missile.redirect(p, direction);

		if (!total) {
			s.energy -= Config.RETURN_COST;
		}
		s.returnCooldown = Config.RETURN_COOLDOWN;

		world.spawnParticles(ParticleTypes.FLASH, missile.getX(), missile.getY(), missile.getZ(), 1, 0, 0, 0, 0);
		world.spawnParticles(GOLD, missile.getX(), missile.getY(), missile.getZ(), 20, 0.5, 0.5, 0.5, 0.0);
		world.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_BLAZE_SHOOT, SoundCategory.PLAYERS, 1.2f, 1.2f);
		p.sendMessage(Text.translatable("msg.sentinela.missile_returned"), true);
	}

	// ---------------------------------------------------------- modo total

	private static void startTotal(ServerPlayerEntity p, PowerState s) {
		if (s.totalTicks > 0) {
			return;
		}
		if (s.energy < Config.ENERGY_MAX - 0.01f) {
			p.sendMessage(Text.translatable("msg.sentinela.total_need_full"), true);
			return;
		}
		s.totalTicks = Config.TOTAL_DURATION;
		s.flight = true;
		applyFlight(p, s);

		ServerWorld world = p.getServerWorld();
		world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, p.getX(), p.getY() + 1.0, p.getZ(), 1, 0, 0, 0, 0);
		world.spawnParticles(ParticleTypes.FLASH, p.getX(), p.getY() + 1.0, p.getZ(), 1, 0, 0, 0, 0);
		world.spawnParticles(GOLD, p.getX(), p.getY() + 1.0, p.getZ(), 80, 1.5, 1.0, 1.5, 0.1);
		world.playSound(null, p.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, SoundCategory.PLAYERS, 2.0f, 1.4f);

		// onda de choque: empurra tudo em volta
		for (Entity e : world.getOtherEntities(p, p.getBoundingBox().expand(10.0), x -> x instanceof LivingEntity)) {
			Vec3d push = e.getPos().subtract(p.getPos()).multiply(1.0, 0.0, 1.0);
			push = push.lengthSquared() > 1.0E-4 ? push.normalize() : new Vec3d(0, 0, 1);
			e.addVelocity(push.x * 1.6, 0.7, push.z * 1.6);
			e.velocityModified = true;
		}
		p.sendMessage(Text.translatable("msg.sentinela.total_start"), true);
	}

	private static void tickTotal(ServerPlayerEntity p, PowerState s, ServerWorld world) {
		s.totalTicks--;
		s.energy = Config.ENERGY_MAX;

		if (s.totalTicks % 10 == 0) {
			p.addStatusEffect(new StatusEffectInstance(StatusEffects.STRENGTH, 40, 3, false, false, true));
			p.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 40, 2, false, false, true));
			p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 3, false, false, true));
			p.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 40, 1, false, false, true));
			CorruptionHelper.purify(world, p.getBlockPos(), Config.PURIFY_RADIUS);
			for (HostileEntity mob : world.getEntitiesByClass(HostileEntity.class, p.getBoundingBox().expand(6.0), m -> true)) {
				mob.setOnFireFor(3.0f);
			}
		}

		if (s.totalTicks <= 0) {
			s.totalTicks = 0;
			s.energy = 20.0f;
			if (s.flight) {
				applyFlight(p, s);
			}
			p.sendMessage(Text.translatable("msg.sentinela.total_end"), true);
		}
	}

	// ---------------------------------------------------- segurar a Terra 2

	private static void startHold(ServerPlayerEntity p, PowerState s) {
		if (!IncursionManager.isActive()) {
			p.sendMessage(Text.translatable("msg.sentinela.no_incursion"), true);
			return;
		}
		if (IncursionManager.closeness() < Config.HOLD_MIN_CLOSENESS) {
			p.sendMessage(Text.translatable("msg.sentinela.too_far"), true);
			return;
		}
		if (p.getPitch() > -10.0f) {
			p.sendMessage(Text.translatable("msg.sentinela.look_up"), true);
			return;
		}
		if (s.totalTicks <= 0 && s.energy <= 0.0f) {
			p.sendMessage(Text.translatable("msg.sentinela.no_energy"), true);
			return;
		}
		s.holding = true;
	}

	private static void tickHold(ServerPlayerEntity p, PowerState s, ServerWorld world) {
		if (!s.holding) {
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
		if (p.getPitch() > -10.0f) {
			return;
		}
		if (!total && s.energy <= 0.0f) {
			s.holding = false;
			p.sendMessage(Text.translatable("msg.sentinela.no_energy"), true);
			return;
		}
		if (!total) {
			s.energy = Math.max(0.0f, s.energy - Config.HOLD_COST);
		}
		IncursionManager.push(total ? Config.PUSH_TOTAL : Config.PUSH_BASE);

		Vec3d eye = p.getEyePos();
		Vec3d look = p.getRotationVec(1.0f);
		world.spawnParticles(GOLD, eye.x + look.x, eye.y + look.y - 0.4, eye.z + look.z, 3, 0.3, 0.3, 0.3, 0.02);
		world.spawnParticles(ParticleTypes.END_ROD, eye.x + look.x * 2, eye.y + look.y * 2, eye.z + look.z * 2, 1, 0.2, 0.2, 0.2, 0.05);
	}

	// ------------------------------------------------------------------ tick

	public static void tick(MinecraftServer server) {
		for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
			PowerState s = get(p);
			if (!p.isAlive()) {
				s.holding = false;
				s.totalTicks = 0;
				s.shieldTicks = 0;
				continue;
			}
			ServerWorld world = p.getServerWorld();

			if (s.returnCooldown > 0) s.returnCooldown--;
			if (s.blastCooldown > 0) s.blastCooldown--;
			if (s.shieldCooldown > 0) s.shieldCooldown--;
			if (s.dashCooldown > 0) s.dashCooldown--;
			if (s.shieldTicks > 0) {
				s.shieldTicks--;
				// Aplica o efeito 1x por segundo (dura 40 ticks), nao todo tick:
				// todo tick criava um objeto novo e piscava o efeito.
				if (s.shieldTicks % 20 == 0) {
					p.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 40, 3, false, false, true));
				}
				if (p.age % 3 == 0) {
					world.spawnParticles(GOLD, p.getX(), p.getY() + 1.0, p.getZ(), 5, 0.75, 1.0, 0.75, 0.02);
					world.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 2, 0.7, 0.8, 0.7, 0.01);
				}
				if (s.shieldTicks == 0) {
					s.shieldCooldown = 20 * 10;
					p.sendMessage(Text.literal("Campo de força encerrado."), true);
				}
			}
			// reaplica o voo depois de respawn / troca de dimensao
			if (s.flight && !p.getAbilities().allowFlying) {
				applyFlight(p, s);
			}

			if (s.totalTicks > 0) {
				tickTotal(p, s, world);
			}
			tickHold(p, s, world);

			if (!s.holding && s.totalTicks <= 0) {
				s.energy = Math.min(Config.ENERGY_MAX, s.energy + Config.ENERGY_REGEN);
			}

			boolean total = s.totalTicks > 0;
			if ((s.flight && p.getAbilities().flying) || total) {
				aura(p, total, world);
			}

			if (server.getTicks() % 4 == 0) {
				ServerPlayNetworking.send(p, new PowerSyncPayload(s.energy, s.flight, s.totalTicks, s.holding));
			}
		}
	}

	private static void aura(ServerPlayerEntity p, boolean total, ServerWorld world) {
		if (p.age % 2 != 0) {
			return;
		}
		world.spawnParticles(GOLD, p.getX(), p.getY() + 0.9, p.getZ(), total ? 8 : 3, 0.35, 0.6, 0.35, 0.0);
		if (total) {
			world.spawnParticles(ParticleTypes.END_ROD, p.getX(), p.getY() + 1.0, p.getZ(), 2, 0.5, 0.8, 0.5, 0.03);
		}
	}
}

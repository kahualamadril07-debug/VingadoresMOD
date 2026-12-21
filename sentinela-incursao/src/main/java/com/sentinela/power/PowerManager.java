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

	// ------------------------------------------------------------------ acoes

	public static void handleAction(ServerPlayerEntity player, int action) {
		PowerState s = get(player);
		switch (action) {
			case ActionPayload.FLIGHT -> toggleFlight(player, s);
			case ActionPayload.RETURN_MISSILE -> returnMissile(player, s);
			case ActionPayload.TOTAL_MODE -> startTotal(player, s);
			case ActionPayload.HOLD_START -> startHold(player, s);
			case ActionPayload.HOLD_STOP -> s.holding = false;
			default -> { }
		}
	}

	private static void toggleFlight(ServerPlayerEntity p, PowerState s) {
		s.flight = !s.flight;
		applyFlight(p, s);
		p.sendMessage(Text.translatable(s.flight ? "msg.sentinela.flight_on" : "msg.sentinela.flight_off"), true);
	}

	private static void applyFlight(ServerPlayerEntity p, PowerState s) {
		PlayerAbilities abilities = p.getAbilities();
		if (s.flight) {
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
		if (!IncursionManager.isActive() || p.getPitch() > -10.0f) {
			s.holding = false;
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
				continue;
			}
			ServerWorld world = p.getServerWorld();

			if (s.returnCooldown > 0) {
				s.returnCooldown--;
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

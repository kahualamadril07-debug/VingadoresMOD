package com.sentinela.power;

import com.sentinela.SentinelaMod;
import com.sentinela.registry.ModParticles;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * RAIO DO SENTINELA — poder tipo "heat vision"/raio de energia dos mods de heroi
 * (referencia: MAN OF TOMORROW, Viltrumite Kryptonians).
 *
 * Segurar a tecla X dispara um feixe de energia dourada dos olhos na direcao
 * do olhar (ate 60 blocos): dano continuo no que estiver na linha + particulas
 * no feixe + estouro no impacto. Duracao maxima 10s, recarga 5s.
 */
@Mod.EventBusSubscriber(modid = SentinelaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RaioBeam {
	private RaioBeam() {}

	private static final Set<UUID> CASTING = ConcurrentHashMap.newKeySet();
	private static final Map<UUID, Integer> COOLDOWN = new HashMap<>();
	private static final Map<UUID, Integer> DURATION = new HashMap<>();
	private static final ParticleOptions GOLD =
			new DustParticleOptions(new Vector3f(1.0f, 0.85f, 0.25f), 1.6f);
	private static final ParticleOptions GOLD_SOFT =
			new DustParticleOptions(new Vector3f(1.0f, 0.72f, 0.15f), 2.6f);

	public static final int MAX_TICKS = 200;   // 10s de feixe
	public static final int COOLDOWN_TICKS = 100; // 5s de recarga

	public static void start(ServerPlayer p) {
		int cd = COOLDOWN.getOrDefault(p.getUUID(), 0);
		if (cd > 0) {
			p.displayClientMessage(Component.translatable("msg.sentinela.raio_cd", String.format("%.1f", cd / 20.0)), true);
			return;
		}
		CASTING.add(p.getUUID());
		DURATION.put(p.getUUID(), 0);
		p.level().playSound(null, p.getX(), p.getY(), p.getZ(),
				SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.7f, 1.6f);
	}

	public static void stop(ServerPlayer p) {
		if (CASTING.remove(p.getUUID())) {
			DURATION.remove(p.getUUID());
			COOLDOWN.put(p.getUUID(), COOLDOWN_TICKS);
		}
	}

	public static boolean isCasting(UUID id) {
		return CASTING.contains(id);
	}

	@SubscribeEvent
	public static void onLogout(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
		UUID id = event.getEntity().getUUID();
		CASTING.remove(id);
		DURATION.remove(id);
		COOLDOWN.remove(id);
	}

	@SubscribeEvent
	public static void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		MinecraftServer server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
		if (server == null) {
			return;
		}
		// recargas
		for (Map.Entry<UUID, Integer> e : COOLDOWN.entrySet()) {
			if (e.getValue() > 0) {
				e.setValue(e.getValue() - 1);
			}
		}
		for (UUID id : Set.copyOf(CASTING)) {
			ServerPlayer p = server.getPlayerList().getPlayer(id);
			if (p == null || !p.isAlive()) {
				CASTING.remove(id);
				DURATION.remove(id);
				continue;
			}
			int ticks = DURATION.merge(id, 1, Integer::sum);
			if (ticks > MAX_TICKS) {
				stop(p);
				p.displayClientMessage(Component.translatable("msg.sentinela.raio_fim"), true);
				continue;
			}
			runBeam(p, ticks);
		}
	}

	private static void runBeam(ServerPlayer p, int ticks) {
		ServerLevel level = p.serverLevel();
		PowerState ps = PowerManager.get(p);
		ps.energy = Math.max(0.0f, ps.energy - 1.5f);
		if (ps.energy <= 0.0f) {
			stop(p);
			p.displayClientMessage(Component.translatable("msg.sentinela.sem_energia"), true);
			return;
		}
		Vec3 eye = p.getEyePosition();
		Vec3 look = p.getViewVector(1.0f);
		Vec3 end = eye.add(look.scale(60));
		HitResult hit = level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p));
		if (hit.getType() != HitResult.Type.MISS) {
			end = hit.getLocation();
		}

		// dano: entidades vivas perto da linha do feixe
		if (ticks % 2 == 0) {
			AABB box = new AABB(eye, end).inflate(1.6);
			DamageSource src = p.damageSources().playerAttack(p);
			for (Entity e : level.getEntities(p, box, e -> e instanceof LivingEntity && e.isAlive())) {
				Vec3 pos = e.getEyePosition();
				if (distanceToRay(eye, look, pos) < 1.35 + e.getBbWidth() * 0.5) {
					e.hurt(src, 3.5f);
					e.setSecondsOnFire(2);
					((LivingEntity) e).knockback(0.25, eye.x - e.getX(), eye.z - e.getZ());
				}
			}
		}

		// particulas no feixe + impacto (visiveis pra todos)
		for (int i = 1; i <= 5; i++) {
			Vec3 pt = eye.add(look.scale(i * (eye.distanceTo(end) / 6.0)));
			level.sendParticles(GOLD, pt.x, pt.y, pt.z, 1, 0.03, 0.03, 0.03, 0);
		}
		level.sendParticles(GOLD_SOFT, end.x, end.y, end.z, 4, 0.15, 0.15, 0.15, 0);
		if (ticks % 20 == 0) {
			level.playSound(null, p.getX(), p.getY(), p.getZ(),
					SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 0.55f, 1.4f);
		}
	}

	private static double distanceToRay(Vec3 origin, Vec3 dir, Vec3 point) {
		Vec3 v = point.subtract(origin);
		double t = v.dot(dir);
		if (t < 0) {
			return v.length();
		}
		Vec3 closest = origin.add(dir.scale(t));
		return point.distanceTo(closest);
	}
}

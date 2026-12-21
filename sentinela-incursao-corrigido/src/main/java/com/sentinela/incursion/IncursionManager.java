package com.sentinela.incursion;

import com.sentinela.Config;
import com.sentinela.block.CorruptionHelper;
import com.sentinela.entity.MissileEntity;
import com.sentinela.entity.EarthSoldierEntity;
import com.sentinela.entity.VoidEntity;
import com.sentinela.net.IncursionSyncPayload;
import com.sentinela.power.PowerManager;
import com.sentinela.registry.ModEntities;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;

import java.util.List;

/**
 * Controla a incursao. "closeness" vai de 0 (Terra 2 longe) a 1 (impacto).
 * Sozinha ela sobe ate 1 em {@link Config#DURATION_TICKS}; os jogadores empurram de volta
 * segurando a Terra 2 ou devolvendo misseis. Se chegar a {@link Config#VICTORY_CLOSENESS}, voce vence.
 */
public final class IncursionManager {
	private IncursionManager() {}

	private enum Outcome { VICTORY, IMPACT, CANCEL }

	private static boolean active;
	private static float closeness;
	private static int phase;
	private static int maxPhase;
	private static int tick;
	private static int missileTimer;

	public static boolean isActive() {
		return active;
	}

	public static float closeness() {
		return closeness;
	}

	public static int phase() {
		return phase;
	}

	public static void reset() {
		active = false;
		closeness = 0.0f;
		phase = 0;
		maxPhase = 0;
		tick = 0;
		missileTimer = 0;
	}

	// ------------------------------------------------------------ controle

	public static void start(MinecraftServer server) {
		if (active) {
			return;
		}
		active = true;
		closeness = Config.START_CLOSENESS;
		phase = 0;
		maxPhase = 0;
		tick = 0;
		missileTimer = 200;
		title(server, Text.translatable("msg.sentinela.incursion_start"), Text.translatable("msg.sentinela.incursion_start_sub"));
		playAll(server, SoundEvents.ENTITY_WITHER_SPAWN, 0.6f);
		syncAll(server);
	}

	public static void cancel(MinecraftServer server) {
		if (active) {
			end(server, Outcome.CANCEL);
		}
	}

	/** Usado pelo comando /incursao set. Inicia a incursao se ela ainda nao estava ativa. */
	public static void setCloseness(MinecraftServer server, float value) {
		if (!active) {
			start(server);
		}
		// Nunca deixa o comando disparar a vitoria na hora: o minimo e um pouco
		// acima do limiar de vitoria (antes, /incursao set 0 vencia instantaneamente).
		closeness = MathHelper.clamp(value, Config.VICTORY_CLOSENESS + 0.01f, 1.0f);
		syncAll(server);
	}

	/** Empurra a Terra 2 para longe (valor positivo = recua). */
	public static void push(float amount) {
		if (active) {
			closeness = Math.max(0.0f, closeness - amount);
		}
	}

	// ---------------------------------------------------------------- tick

	public static void tick(MinecraftServer server) {
		if (!active) {
			return;
		}
		tick++;
		closeness += (1.0f - Config.START_CLOSENESS) / Config.DURATION_TICKS;

		int newPhase = 0;
		for (float threshold : Config.PHASE_THRESHOLDS) {
			if (closeness >= threshold) {
				newPhase++;
			}
		}
		phase = newPhase;
		if (phase > maxPhase) {
			maxPhase = phase;
			onPhase(server, phase);
		}

		// misseis caindo, cada vez mais rapido
		if (closeness >= 0.3f && --missileTimer <= 0) {
			ServerWorld overworld = server.getOverworld();
			List<ServerPlayerEntity> players = overworld.getPlayers();
			if (!players.isEmpty()) {
				spawnMissileNear(players.get(overworld.getRandom().nextInt(players.size())));
			}
			missileTimer = (int) MathHelper.lerp(closeness, 140.0f, 30.0f);
		}

		// corrupcao brotando perto dos jogadores
		if (closeness >= 0.3f && tick % 60 == 0) {
			for (ServerPlayerEntity p : server.getOverworld().getPlayers()) {
				CorruptionHelper.seed(p.getServerWorld(), p.getBlockPos(), 28, 1 + (int) (closeness * 3.0f));
			}
		}

		if (tick % 5 == 0) {
			syncAll(server);
		}

		if (closeness >= 1.0f) {
			end(server, Outcome.IMPACT);
		} else if (closeness <= Config.VICTORY_CLOSENESS) {
			end(server, Outcome.VICTORY);
		}
	}

	private static void onPhase(MinecraftServer server, int newPhase) {
		for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
			p.sendMessage(Text.translatable("msg.sentinela.phase", newPhase), true);
		}
		playAll(server, SoundEvents.ENTITY_ENDER_DRAGON_GROWL, 0.5f);
		for (ServerPlayerEntity p : server.getOverworld().getPlayers()) {
			CorruptionHelper.seed(p.getServerWorld(), p.getBlockPos(), 24, 6);
		}
		// Ondas reais de soldados: cada fase aumenta a quantidade e a ameaca.
		// O teto total (Config.MAX_SOLDIERS) evita 40+ soldados com muitos jogadores.
		int soldiersPerPlayer = 2 + newPhase * 2;
		for (ServerPlayerEntity player : server.getOverworld().getPlayers()) {
			for (int i = 0; i < soldiersPerPlayer; i++) {
				if (countSoldiers(server) >= Config.MAX_SOLDIERS) {
					break;
				}
				EarthSoldierEntity mob = ModEntities.EARTH_SOLDIER.create(server.getOverworld());
				if (mob != null) {
					double angle = (Math.PI * 2.0 * i) / soldiersPerPlayer;
					double x = player.getX() + Math.cos(angle) * (9 + newPhase * 2);
					double z = player.getZ() + Math.sin(angle) * (9 + newPhase * 2);
					double y = safeSpawnY(server.getOverworld(), x, z, player.getY() + 1);
					mob.refreshPositionAndAngles(x, y, z,
							(float) (angle * 180.0 / Math.PI), 0);
					mob.setPersistent();
					server.getOverworld().spawnEntity(mob);
				}
			}
		}
		// O Vazio: UM chefe por incursao (antes nascia um por jogador).
		if (newPhase >= 3 && server.getOverworld().getEntitiesByType(ModEntities.VOID, e -> true).isEmpty()) {
			List<ServerPlayerEntity> players = server.getOverworld().getPlayers();
			if (!players.isEmpty()) {
				ServerPlayerEntity player = players.get(0);
				VoidEntity boss = ModEntities.VOID.create(server.getOverworld());
				if (boss != null) {
					double x = player.getX() + 14;
					double z = player.getZ() + 14;
					double y = safeSpawnY(server.getOverworld(), x, z, player.getY() + 2);
					boss.refreshPositionAndAngles(x, y, z, 0, 0);
					boss.setPersistent();
					server.getOverworld().spawnEntity(boss);
					for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
						p.sendMessage(Text.literal("O VAZIO atravessou a incursao!"), false);
					}
				}
			}
		}
	}

	private static int countSoldiers(MinecraftServer server) {
		return server.getOverworld().getEntitiesByType(ModEntities.EARTH_SOLDIER, e -> true).size();
	}

	/** Acha um Y seguro para nascer (acima da superficie), em vez de dentro de um bloco. */
	private static double safeSpawnY(ServerWorld world, double x, double z, double fallbackY) {
		int bx = (int) Math.floor(x);
		int bz = (int) Math.floor(z);
		if (!world.isChunkLoaded(bx >> 4, bz >> 4)) {
			return fallbackY;
		}
		BlockPos top = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(bx, 0, bz));
		return top.getY() + 1.0;
	}

	/** Faz um missil cair do ceu em direcao a um jogador. Tambem usado pelo comando /incursao missil. */
	public static void spawnMissileNear(ServerPlayerEntity player) {
		ServerWorld world = player.getServerWorld();
		if (world.getEntitiesByType(ModEntities.MISSILE, e -> true).size() >= Config.MAX_MISSILES) {
			return;
		}
		Random random = world.getRandom();
		// Nasce acima da superficie (e nao dentro da montanha) e 70 blocos acima do jogador.
		double surfaceY = safeSpawnY(world, player.getX(), player.getZ(), player.getY());
		double spawnY = Math.max(player.getY() + 70.0, surfaceY + 10.0);
		Vec3d from = new Vec3d(player.getX() + random.nextBetween(-45, 45), spawnY,
				player.getZ() + random.nextBetween(-45, 45));
		Vec3d to = player.getPos().add(random.nextBetween(-8, 8), 0.0, random.nextBetween(-8, 8));

		MissileEntity missile = new MissileEntity(ModEntities.MISSILE, world);
		missile.setPosition(from);
		missile.aim(to.subtract(from), 1.3);
		world.spawnEntity(missile);
	}

	// ----------------------------------------------------------------- fim

	private static void end(MinecraftServer server, Outcome outcome) {
		active = false;
		switch (outcome) {
			case VICTORY -> {
				title(server, Text.translatable("msg.sentinela.victory"), Text.translatable("msg.sentinela.victory_sub"));
				playAll(server, SoundEvents.ITEM_TOTEM_USE, 1.0f);
				for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
					PowerManager.refill(p);
					CorruptionHelper.purify(p.getServerWorld(), p.getBlockPos(), 24);
				}
			}
			case IMPACT -> {
				title(server, Text.translatable("msg.sentinela.impact"), Text.empty());
				playAll(server, SoundEvents.ENTITY_DRAGON_FIREBALL_EXPLODE, 0.5f);
				for (ServerPlayerEntity p : List.copyOf(server.getOverworld().getPlayers())) {
					// Se IMPACT_KILLS, o impacto causa dano antes do teleporte.
					// Quem esta no Modo Total sobrevive (e o premio do Total).
					if (Config.IMPACT_KILLS && !PowerManager.isTotal(p) && !p.isCreative()) {
						p.damage(server.getOverworld().getDamageSources().explosion(null), 20.0f);
					}
					// A colisao leva todos os jogadores para o ceu de fragmentos, inclusive quem
					// estava no Modo Total ou em criativo: o impacto muda a fase da aventura.
					server.getCommandManager().executeWithPrefix(
							server.getCommandSource().withEntity(p),
							"execute in sentinela:espaco run tp @s 0 120 0");
					p.sendMessage(Text.literal("A Terra 2 colidiu. Voce foi arremessado para o Espaco."), false);
				}
			}
			case CANCEL -> title(server, Text.translatable("msg.sentinela.stopped"), Text.empty());
		}
		// Limpa os inimigos/misseis da incursao: antes eles ficavam para sempre no mundo.
		cleanupEntities(server);
		syncAll(server);
	}

	private static void cleanupEntities(MinecraftServer server) {
		ServerWorld overworld = server.getOverworld();
		for (var e : overworld.getEntitiesByType(ModEntities.EARTH_SOLDIER, x -> true)) {
			e.discard();
		}
		for (var e : overworld.getEntitiesByType(ModEntities.VOID, x -> true)) {
			e.discard();
		}
		for (var e : overworld.getEntitiesByType(ModEntities.MISSILE, x -> true)) {
			e.discard();
		}
	}

	// ------------------------------------------------------------- helpers

	public static void syncTo(ServerPlayerEntity player) {
		ServerPlayNetworking.send(player, new IncursionSyncPayload(active, closeness, phase));
	}

	private static void syncAll(MinecraftServer server) {
		IncursionSyncPayload payload = new IncursionSyncPayload(active, closeness, phase);
		for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
			ServerPlayNetworking.send(p, payload);
		}
	}

	private static void title(MinecraftServer server, Text title, Text subtitle) {
		for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
			p.networkHandler.sendPacket(new TitleFadeS2CPacket(10, 70, 20));
			p.networkHandler.sendPacket(new SubtitleS2CPacket(subtitle));
			p.networkHandler.sendPacket(new TitleS2CPacket(title));
		}
	}

	private static void playAll(MinecraftServer server, SoundEvent sound, float pitch) {
		for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
			p.playSoundToPlayer(sound, SoundCategory.MASTER, 1.0f, pitch);
		}
	}
}

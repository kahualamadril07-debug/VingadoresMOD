package com.sentinela.incursion;

import com.sentinela.Config;
import com.sentinela.block.CorruptionHelper;
import com.sentinela.entity.EarthSoldierEntity;
import com.sentinela.entity.MissileEntity;
import com.sentinela.entity.VoidEntity;
import com.sentinela.net.IncursionSyncPayload;
import com.sentinela.net.Payloads;
import com.sentinela.power.PowerManager;
import com.sentinela.registry.ModEntities;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

import java.util.List;

/**
 * Controla a incursao. "closeness" vai de 0 (Terra 2 longe) a 1 (impacto).
 * Sozinha ela sobe ate 1 em {@link Config#DURATION_TICKS}; os jogadores empurram de volta
 * segurando a Terra 2 ou devolvendo misseis. Se chegar a {@link Config#VICTORY_CLOSENESS}, voce vence.
 */
public final class IncursionManager {
	private IncursionManager() {}

	private enum Outcome { VICTORY, IMPACT, CANCEL }

	/** Caixa que cobre os limites de coordenadas do mundo (para listar entidades por tipo). */
	private static final AABB WHOLE_LEVEL = new AABB(-3.0E7, -3.0E7, -3.0E7, 3.0E7, 3.0E7, 3.0E7);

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
		title(server, Component.translatable("msg.sentinela.incursion_start"), Component.translatable("msg.sentinela.incursion_start_sub"));
		playAll(server, SoundEvents.WITHER_SPAWN, 0.6f);
		syncAll(server);
		saveState(server);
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
		closeness = Mth.clamp(value, Config.VICTORY_CLOSENESS + 0.01f, 1.0f);
		syncAll(server);
		saveState(server);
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
			ServerLevel overworld = server.overworld();
			List<ServerPlayer> players = overworld.players();
			if (!players.isEmpty()) {
				spawnMissileNear(players.get(overworld.getRandom().nextInt(players.size())));
			}
			missileTimer = (int) Mth.lerp(closeness, 140.0f, 30.0f);
		}

		// corrupcao brotando perto dos jogadores
		if (closeness >= 0.3f && tick % 60 == 0) {
			for (ServerPlayer p : server.overworld().players()) {
				CorruptionHelper.seed(p.serverLevel(), p.blockPosition(), 28, 1 + (int) (closeness * 3.0f));
			}
		}

		if (tick % 10 == 0) {
			syncAll(server);
		}
		if (tick % 100 == 0) {
			saveState(server);
		}

		if (closeness >= 1.0f) {
			end(server, Outcome.IMPACT);
		} else if (closeness <= Config.VICTORY_CLOSENESS) {
			end(server, Outcome.VICTORY);
		}
	}

	private static void onPhase(MinecraftServer server, int newPhase) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			p.displayClientMessage(Component.translatable("msg.sentinela.phase", newPhase), true);
		}
		playAll(server, SoundEvents.ENDER_DRAGON_GROWL, 0.5f);
		for (ServerPlayer p : server.overworld().players()) {
			CorruptionHelper.seed(p.serverLevel(), p.blockPosition(), 24, 6);
		}
		// Ondas reais de soldados: cada fase aumenta a quantidade e a ameaca.
		// O teto total (Config.MAX_SOLDIERS) evita 40+ soldados com muitos jogadores.
		int soldiersPerPlayer = 2 + newPhase * 2;
		for (ServerPlayer player : server.overworld().players()) {
			for (int i = 0; i < soldiersPerPlayer; i++) {
				if (countSoldiers(server) >= Config.MAX_SOLDIERS) {
					break;
				}
				EarthSoldierEntity mob = ModEntities.EARTH_SOLDIER.get().create(server.overworld());
				if (mob != null) {
					double angle = (Math.PI * 2.0 * i) / soldiersPerPlayer;
					double x = player.getX() + Math.cos(angle) * (9 + newPhase * 2);
					double z = player.getZ() + Math.sin(angle) * (9 + newPhase * 2);
					double y = safeSpawnY(server.overworld(), x, z, player.getY() + 1);
					mob.moveTo(x, y, z, (float) (angle * 180.0 / Math.PI), 0);
					mob.setPersistenceRequired();
					server.overworld().addFreshEntity(mob);
				}
			}
		}
		// O Vazio: UM chefe por incursao (antes nascia um por jogador).
		if (newPhase >= 3 && server.overworld().getEntities(ModEntities.VOID.get(), WHOLE_LEVEL, e -> true).isEmpty()) {
			List<ServerPlayer> players = server.overworld().players();
			if (!players.isEmpty()) {
				ServerPlayer player = players.get(0);
				VoidEntity boss = ModEntities.VOID.get().create(server.overworld());
				if (boss != null) {
					double x = player.getX() + 14;
					double z = player.getZ() + 14;
					double y = safeSpawnY(server.overworld(), x, z, player.getY() + 2);
					boss.moveTo(x, y, z, 0, 0);
					boss.setPersistenceRequired();
					server.overworld().addFreshEntity(boss);
					for (ServerPlayer p : server.getPlayerList().getPlayers()) {
						p.displayClientMessage(Component.literal("O VAZIO atravessou a incursao!"), false);
					}
				}
			}
		}
	}

	private static int countSoldiers(MinecraftServer server) {
		return server.overworld().getEntities(ModEntities.EARTH_SOLDIER.get(), WHOLE_LEVEL, e -> true).size();
	}

	/** Acha um Y seguro para nascer (acima da superficie), em vez de dentro de um bloco. */
	private static double safeSpawnY(ServerLevel level, double x, double z, double fallbackY) {
		int bx = (int) Math.floor(x);
		int bz = (int) Math.floor(z);
		if (!level.hasChunk(bx >> 4, bz >> 4)) {
			return fallbackY;
		}
		BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(bx, 0, bz));
		return top.getY() + 1.0;
	}

	/** Faz um missil cair do ceu em direcao a um jogador. Tambem usado pelo comando /incursao missil. */
	public static void spawnMissileNear(ServerPlayer player) {
		ServerLevel level = player.serverLevel();
		if (level.getEntities(ModEntities.MISSILE.get(), WHOLE_LEVEL, e -> true).size() >= Config.MAX_MISSILES) {
			return;
		}
		RandomSource random = level.getRandom();
		// Nasce acima da superficie (e nao dentro da montanha) e 70 blocos acima do jogador.
		double surfaceY = safeSpawnY(level, player.getX(), player.getZ(), player.getY());
		double spawnY = Math.max(player.getY() + 70.0, surfaceY + 10.0);
		Vec3 from = new Vec3(player.getX() + (random.nextInt(91) - 45), spawnY,
				player.getZ() + (random.nextInt(91) - 45));
		Vec3 to = player.position().add(random.nextInt(17) - 8, 0.0, random.nextInt(17) - 8);

		MissileEntity missile = new MissileEntity(ModEntities.MISSILE.get(), level);
		missile.setPos(from);
		missile.aim(to.subtract(from), 1.3);
		level.addFreshEntity(missile);
	}

	// ----------------------------------------------------------------- fim

	private static void end(MinecraftServer server, Outcome outcome) {
		active = false;
		switch (outcome) {
			case VICTORY -> {
				title(server, Component.translatable("msg.sentinela.victory"), Component.translatable("msg.sentinela.victory_sub"));
				playAll(server, SoundEvents.TOTEM_USE, 1.0f);
				for (ServerPlayer p : server.getPlayerList().getPlayers()) {
					PowerManager.refill(p);
					CorruptionHelper.purify(p.serverLevel(), p.blockPosition(), 24);
				}
			}
			case IMPACT -> {
				title(server, Component.translatable("msg.sentinela.impact"), Component.empty());
				playAll(server, SoundEvents.DRAGON_FIREBALL_EXPLODE, 0.5f);
				for (ServerPlayer p : List.copyOf(server.overworld().players())) {
					// Se IMPACT_KILLS, o impacto causa dano antes do teleporte.
					// Quem esta no Modo Total sobrevive (e o premio do Total).
				if (Config.IMPACT_KILLS && !PowerManager.isTotal(p) && !p.getAbilities().instabuild) {
					// generic(): fonte de dano segura (explosion(null) podia estourar em alguns loaders).
					p.hurt(server.overworld().damageSources().generic(), 20.0f);
				}
					// A colisao leva todos os jogadores para o ceu de fragmentos, inclusive quem
					// estava no Modo Total ou em criativo: o impacto muda a fase da aventura.
					server.getCommands().performPrefixedCommand(
							server.createCommandSourceStack().withEntity(p),
							"execute in sentinela:espaco run tp @s 0 120 0");
					p.displayClientMessage(Component.literal("A Terra 2 colidiu. Voce foi arremessado para o Espaco."), false);
				}
			}
			case CANCEL -> title(server, Component.translatable("msg.sentinela.stopped"), Component.empty());
		}
		// Limpa os inimigos/misseis da incursao: antes eles ficavam para sempre no mundo.
		cleanupEntities(server);
		syncAll(server);
		saveState(server);
	}

	private static void cleanupEntities(MinecraftServer server) {
		ServerLevel overworld = server.overworld();
		for (var e : overworld.getEntities(ModEntities.EARTH_SOLDIER.get(), WHOLE_LEVEL, x -> true)) {
			e.discard();
		}
		for (var e : overworld.getEntities(ModEntities.VOID.get(), WHOLE_LEVEL, x -> true)) {
			e.discard();
		}
		for (var e : overworld.getEntities(ModEntities.MISSILE.get(), WHOLE_LEVEL, x -> true)) {
			e.discard();
		}
	}

	// ------------------------------------------------------------- helpers

	public static void syncTo(ServerPlayer player) {
		Payloads.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
				new IncursionSyncPayload(active, closeness, phase));
	}

	// ------------------------------------------------- persistencia em disco

	private static IncursionSavedData data(MinecraftServer server) {
		return server.overworld().getDataStorage()
				.computeIfAbsent(IncursionSavedData::load, IncursionSavedData::new, "sentinela_incursion");
	}

	/** Grava o estado atual da incursao no disco (sobrevive a reinicio do servidor). */
	public static void saveState(MinecraftServer server) {
		IncursionSavedData d = data(server);
		d.active = active;
		d.closeness = closeness;
		d.phase = phase;
		d.maxPhase = maxPhase;
		d.tick = tick;
		d.missileTimer = missileTimer;
		d.setDirty();
	}

	/** Chamado ao ligar o servidor: restaura a incursao que estava em andamento. */
	public static void restore(MinecraftServer server) {
		IncursionSavedData d = data(server);
		active = d.active;
		closeness = d.closeness;
		phase = d.phase;
		maxPhase = d.maxPhase;
		tick = d.tick;
		missileTimer = d.missileTimer;
	}

	private static void syncAll(MinecraftServer server) {
		IncursionSyncPayload payload = new IncursionSyncPayload(active, closeness, phase);
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			Payloads.CHANNEL.send(PacketDistributor.PLAYER.with(() -> p), payload);
		}
	}

	private static void title(MinecraftServer server, Component title, Component subtitle) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
			p.connection.send(new ClientboundSetSubtitleTextPacket(subtitle));
			p.connection.send(new ClientboundSetTitleTextPacket(title));
		}
	}

	private static void playAll(MinecraftServer server, SoundEvent sound, float pitch) {
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			p.playNotifySound(sound, SoundSource.MASTER, 1.0f, pitch);
		}
	}
}

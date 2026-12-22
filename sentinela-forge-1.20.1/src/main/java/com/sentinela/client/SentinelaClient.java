package com.sentinela.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.sentinela.Config;
import com.sentinela.entity.MissileEntity;
import com.sentinela.fx.FxParticle;
import com.sentinela.net.ActionPayload;
import com.sentinela.net.Payloads;
import com.sentinela.registry.ModEntities;
import com.sentinela.registry.ModParticles;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

/**
 * Entrada do lado do cliente (Forge): teclas, registro de renderizadores e o tick
 * dos efeitos visuais. A parte de HUD/ceu esta em ClientEvents (bus do Forge).
 */
@Mod.EventBusSubscriber(modid = com.sentinela.SentinelaMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class SentinelaClient {
	private static final String CATEGORY = "key.categories.sentinela";
	private static final DustParticleOptions RED_SPARK = new DustParticleOptions(new Vector3f(1.0f, 0.2f, 0.05f), 1.0f);
	private static final DustParticleOptions FLIGHT_GLOW = new DustParticleOptions(new Vector3f(0.25f, 0.85f, 1.0f), 1.25f);

	private static KeyMapping flightKey;
	private static KeyMapping returnKey;
	private static KeyMapping totalKey;
	private static KeyMapping holdKey;
	private static KeyMapping raioKey;
	private static KeyMapping speedKey;
	private static KeyMapping punchKey;
	private static KeyMapping blastKey;
	private static KeyMapping shieldKey;
	private static KeyMapping dashKey;
	private static boolean holdSent;

	@SubscribeEvent
	public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
		// Roupa dos heróis por cima da skin (capacete equipado = traje aparece).
		net.minecraft.client.renderer.entity.player.PlayerRenderer wide = event.getSkin("default");
		if (wide != null) {
			wide.addLayer(new com.sentinela.client.HeroOutfitLayer(wide));
		}
		net.minecraft.client.renderer.entity.player.PlayerRenderer slim = event.getSkin("slim");
		if (slim != null) {
			slim.addLayer(new com.sentinela.client.HeroOutfitLayer(slim));
		}
	}

	@SubscribeEvent
	public static void onRegisterParticles(RegisterParticleProvidersEvent event) {
		// Efeitos especiais com texturas PRÓPRIAS do mod (pacote fx_*).
		event.registerSpriteSet(ModParticles.FX_GLOW.get(),
				sprites -> new FxParticle.Provider(sprites, 1.00f, 0.82f, 0.39f, 0.50f, 0.00f, 0.03f, 20));
		event.registerSpriteSet(ModParticles.FX_RING.get(),
				sprites -> new FxParticle.Provider(sprites, 0.39f, 0.88f, 1.00f, 1.20f, 0.00f, 0.14f, 16));
		event.registerSpriteSet(ModParticles.FX_STREAK.get(),
				sprites -> new FxParticle.Provider(sprites, 1.00f, 0.85f, 0.50f, 0.70f, 0.02f, 0.00f, 12));
		event.registerSpriteSet(ModParticles.FX_SPARK.get(),
				sprites -> new FxParticle.Provider(sprites, 1.00f, 0.59f, 0.20f, 0.35f, 0.12f, -0.01f, 15));
		event.registerSpriteSet(ModParticles.FX_SMOKE.get(),
				sprites -> new FxParticle.Provider(sprites, 0.72f, 0.69f, 0.83f, 1.00f, -0.01f, 0.05f, 30));
	}

	@SubscribeEvent
	public static void onRegisterKeys(RegisterKeyMappingsEvent event) {
		flightKey = new KeyMapping("key.sentinela.flight", GLFW.GLFW_KEY_G, CATEGORY);
		raioKey = new KeyMapping("key.sentinela.raio", GLFW.GLFW_KEY_X, CATEGORY);
		speedKey = new KeyMapping("key.sentinela.speed", GLFW.GLFW_KEY_N, CATEGORY);
		punchKey = new KeyMapping("key.sentinela.punch", GLFW.GLFW_KEY_Z, CATEGORY);
		returnKey = new KeyMapping("key.sentinela.return_missile", GLFW.GLFW_KEY_V, CATEGORY);
		totalKey = new KeyMapping("key.sentinela.total_mode", GLFW.GLFW_KEY_B, CATEGORY);
		blastKey = new KeyMapping("key.sentinela.energy_blast", GLFW.GLFW_KEY_R, CATEGORY);
		shieldKey = new KeyMapping("key.sentinela.force_field", GLFW.GLFW_KEY_F, CATEGORY);
		dashKey = new KeyMapping("key.sentinela.nova_dash", GLFW.GLFW_KEY_C, CATEGORY);
		holdKey = new KeyMapping("key.sentinela.hold_earth", GLFW.GLFW_KEY_H, CATEGORY);
		event.register(flightKey);
		event.register(returnKey);
		event.register(totalKey);
		event.register(blastKey);
		event.register(shieldKey);
		event.register(dashKey);
		event.register(holdKey);
	}

	@SubscribeEvent
	public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(ModEntities.MISSILE.get(), MissileRenderer::new);
		event.registerEntityRenderer(ModEntities.EARTH_SOLDIER.get(),
				ctx -> new IncursionMobRenderer<>(ctx, "soldado_da_terra_2"));
		event.registerEntityRenderer(ModEntities.SENTINELA.get(),
				ctx -> new IncursionMobRenderer<>(ctx, "sentinela"));
		event.registerEntityRenderer(ModEntities.VOID.get(),
				ctx -> new IncursionMobRenderer<>(ctx, "o_vazio"));
	}

	static void tick(Minecraft client) {
		ClientState.tick();
		if (client.player == null || client.level == null) {
			return;
		}
		// TODO TEMPLATE: abre o menu de selecao quando o servidor pedir.
		TemplateClient.tick(client);

		while (flightKey.consumeClick()) {
			send(ActionPayload.FLIGHT);
		}
		while (returnKey.consumeClick()) {
			send(ActionPayload.RETURN_MISSILE);
		}
		while (totalKey.consumeClick()) {
			send(ActionPayload.TOTAL_MODE);
			AbilityHud.trigger('B', 10);
		}
		while (blastKey.consumeClick()) { send(ActionPayload.ENERGY_BLAST); AbilityHud.trigger('R', 3); }
		while (shieldKey.consumeClick()) { send(ActionPayload.FORCE_FIELD); AbilityHud.trigger('F', 5); }
		while (dashKey.consumeClick()) { send(ActionPayload.NOVA_DASH); AbilityHud.trigger('C', 4); }
		boolean raioDown = raioKey.isDown() && client.screen == null;
		if (raioDown != com.sentinela.client.BeamRenderer.localCasting) {
			com.sentinela.client.BeamRenderer.localCasting = raioDown;
			send(raioDown ? ActionPayload.RAIO_START : ActionPayload.RAIO_STOP);
		}
		while (speedKey.consumeClick()) {
			send(ActionPayload.SPEED_TOGGLE);
			AbilityHud.trigger('N', 1);
		}
		boolean punchDown = punchKey.isDown() && client.screen == null;
		if (punchDown != AbilityHud.punchHeld) {
			AbilityHud.punchHeld = punchDown;
			send(punchDown ? ActionPayload.PUNCH_START : ActionPayload.PUNCH_STOP);
		}
		AbilityHud.punchCharge = punchDown ? Math.min(60, AbilityHud.punchCharge + 1) : 0;
		boolean down = holdKey.isDown() && client.screen == null;
		if (down != holdSent) {
			holdSent = down;
			send(down ? ActionPayload.HOLD_START : ActionPayload.HOLD_STOP);
		}

		if (ClientState.flight && client.player.getAbilities().flying && client.player.tickCount % 2 == 0) {
			Vec3 back = client.player.getViewVector(1.0f).scale(-0.85);
			double x = client.player.getX() + back.x;
			double y = client.player.getY() + 0.9 + back.y;
			double z = client.player.getZ() + back.z;
			client.level.addParticle(FLIGHT_GLOW, x, y, z, back.x * 0.08, back.y * 0.08, back.z * 0.08);
			client.level.addParticle(RED_SPARK, x, y - 0.12, z, back.x * 0.04, back.y * 0.04, back.z * 0.04);
		}
		if (client.level.dimension() == Level.OVERWORLD && ClientState.display > 0.05f) {
			shakeAndEmbers(client.player, client.level);
		}
	}

	private static void send(int action) {
		Payloads.CHANNEL.sendToServer(new ActionPayload(action));
	}

	/** Faiscas e brasas subindo pelo tunel em direcao a Terra 2 (as cores seguem o tunel: azul-verde, laranja, vermelho). */
	private static void holdParticles(Player player, net.minecraft.client.multiplayer.ClientLevel world, float closeness) {
		net.minecraft.util.RandomSource random = world.getRandom();
		Vec3 dir = Config.skyDir(closeness);
		Vec3 ref = Math.abs(dir.y) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0);
		Vec3 u = dir.cross(ref).normalize();
		Vec3 v = dir.cross(u);
		Vec3 eye = player.getEyePosition();

		for (int i = 0; i < 6; i++) {
			double d = 4.0 + random.nextDouble() * 55.0;
			double angle = random.nextDouble() * Math.PI * 2.0;
			double radius = 2.5 + random.nextDouble() * 6.0;
			Vec3 p = eye.add(dir.scale(d))
					.add(u.scale(Math.cos(angle) * radius))
					.add(v.scale(Math.sin(angle) * radius));
			Vec3 vel = dir.scale(0.5 + random.nextDouble() * 0.8);
			ParticleOptions type = switch (i % 3) {
				case 0 -> ModParticles.FX_GLOW.get();
				case 1 -> ModParticles.FX_SPARK.get();
				default -> RED_SPARK;
			};
			world.addParticle(type, p.x, p.y, p.z, vel.x, vel.y, vel.z);
		}
	}

	/** Brasas caindo, cada vez mais fortes conforme a Terra 2 se aproxima. */
	private static void shakeAndEmbers(Player player, net.minecraft.client.multiplayer.ClientLevel world) {
		float c = ClientState.display;
		net.minecraft.util.RandomSource random = world.getRandom();

		// O tremor antigo somava um valor aleatorio no yaw/pitch TODO tick.
		// Isso e um "random walk": a mira derivava para longe com o tempo e
		// brigava com o mouse. O tremor agora e so visual (brasas + tinta do HUD),
		// sem mexer na rotacao do jogador.

		if (ClientState.holdFade > 0.3f) {
			holdParticles(player, world, c);
		}

		int count = (int) (c * 6.0f);
		for (int i = 0; i < count; i++) {
			double x = player.getX() + (random.nextDouble() - 0.5) * 28.0;
			double y = player.getY() + 4.0 + random.nextDouble() * 8.0;
			double z = player.getZ() + (random.nextDouble() - 0.5) * 28.0;
			if (random.nextInt(3) == 0) {
				world.addParticle(ModParticles.FX_GLOW.get(), x, y, z, 0.0, -0.04, 0.0);
			} else {
				world.addParticle(ModParticles.FX_SMOKE.get(), x, y, z, 0.0, -0.02, 0.0);
			}
		}
	}
}

package com.sentinela.client;

import com.sentinela.Config;
import com.sentinela.net.ActionPayload;
import com.sentinela.net.IncursionSyncPayload;
import com.sentinela.net.PowerSyncPayload;
import com.sentinela.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

public class SentinelaClient implements ClientModInitializer {
	private static final String CATEGORY = "key.categories.sentinela";
	private static final DustParticleEffect RED_SPARK = new DustParticleEffect(new Vector3f(1.0f, 0.2f, 0.05f), 1.0f);
	private static final DustParticleEffect FLIGHT_GLOW = new DustParticleEffect(new Vector3f(0.25f, 0.85f, 1.0f), 1.25f);

	private static KeyBinding flightKey;
	private static KeyBinding returnKey;
	private static KeyBinding totalKey;
	private static KeyBinding holdKey;
    private static KeyBinding blastKey;
    private static KeyBinding shieldKey;
    private static KeyBinding dashKey;
	private static boolean holdSent;

	@Override
	public void onInitializeClient() {
		flightKey = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.sentinela.flight", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, CATEGORY));
		returnKey = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.sentinela.return_missile", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, CATEGORY));
		totalKey = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.sentinela.total_mode", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, CATEGORY));
		blastKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.sentinela.energy_blast", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, CATEGORY));
        shieldKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.sentinela.force_field", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F, CATEGORY));
        dashKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.sentinela.nova_dash", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, CATEGORY));
		holdKey = KeyBindingHelper.registerKeyBinding(
				new KeyBinding("key.sentinela.hold_earth", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H, CATEGORY));

		ClientPlayNetworking.registerGlobalReceiver(IncursionSyncPayload.ID, (payload, context) ->
				context.client().execute(() -> {
					ClientState.active = payload.active();
					ClientState.closeness = payload.closeness();
					ClientState.phase = payload.phase();
				}));
		ClientPlayNetworking.registerGlobalReceiver(PowerSyncPayload.ID, (payload, context) ->
				context.client().execute(() -> {
					ClientState.energy = payload.energy();
					ClientState.flight = payload.flight();
					ClientState.totalTicks = payload.totalTicks();
					ClientState.holding = payload.holding();
				}));

		ClientTickEvents.END_CLIENT_TICK.register(SentinelaClient::tick);
		HudRenderCallback.EVENT.register(HudRenderer::render);
		WorldRenderEvents.AFTER_SETUP.register(SkyRenderer::render);
		EntityRendererRegistry.register(ModEntities.MISSILE, MissileRenderer::new);
        EntityRendererRegistry.register(ModEntities.EARTH_SOLDIER,
                ctx -> new IncursionMobRenderer<>(ctx, "soldado_da_terra_2"));
        EntityRendererRegistry.register(ModEntities.SENTINELA,
                ctx -> new IncursionMobRenderer<>(ctx, "sentinela"));
        EntityRendererRegistry.register(ModEntities.VOID,
                ctx -> new IncursionMobRenderer<>(ctx, "o_vazio"));
	}

	private static void tick(MinecraftClient client) {
		ClientState.tick();
		if (client.player == null || client.world == null) {
			return;
		}

		while (flightKey.wasPressed()) {
			send(ActionPayload.FLIGHT);
		}
		while (returnKey.wasPressed()) {
			send(ActionPayload.RETURN_MISSILE);
		}
		while (totalKey.wasPressed()) {
			send(ActionPayload.TOTAL_MODE);
		}
		while (blastKey.wasPressed()) send(ActionPayload.ENERGY_BLAST);
		while (shieldKey.wasPressed()) send(ActionPayload.FORCE_FIELD);
		while (dashKey.wasPressed()) send(ActionPayload.NOVA_DASH);
		boolean down = holdKey.isPressed() && client.currentScreen == null;
		if (down != holdSent) {
			holdSent = down;
			send(down ? ActionPayload.HOLD_START : ActionPayload.HOLD_STOP);
		}

		if (ClientState.flight && client.player.getAbilities().flying && client.player.age % 2 == 0) {
			Vec3d back = client.player.getRotationVec(1.0f).multiply(-0.85);
			double x = client.player.getX() + back.x;
			double y = client.player.getY() + 0.9 + back.y;
			double z = client.player.getZ() + back.z;
			client.world.addParticle(FLIGHT_GLOW, x, y, z, back.x * 0.08, back.y * 0.08, back.z * 0.08);
			client.world.addParticle(RED_SPARK, x, y - 0.12, z, back.x * 0.04, back.y * 0.04, back.z * 0.04);
		}
		if (client.world.getRegistryKey().equals(World.OVERWORLD) && ClientState.display > 0.05f) {
			shakeAndEmbers(client.player, client.world);
		}
	}

	private static void send(int action) {
		ClientPlayNetworking.send(new ActionPayload(action));
	}

	/** Faiscas e brasas subindo pelo tunel em direcao a Terra 2 (as cores seguem o tunel: azul-verde, laranja, vermelho). */
	private static void holdParticles(PlayerEntity player, ClientWorld world, float closeness) {
		Random random = world.getRandom();
		Vec3d dir = Config.skyDir(closeness);
		Vec3d ref = Math.abs(dir.y) > 0.95 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
		Vec3d u = dir.crossProduct(ref).normalize();
		Vec3d v = dir.crossProduct(u);
		Vec3d eye = player.getEyePos();

		for (int i = 0; i < 6; i++) {
			double d = 4.0 + random.nextDouble() * 55.0;
			double angle = random.nextDouble() * Math.PI * 2.0;
			double radius = 2.5 + random.nextDouble() * 6.0;
			Vec3d p = eye.add(dir.multiply(d))
					.add(u.multiply(Math.cos(angle) * radius))
					.add(v.multiply(Math.sin(angle) * radius));
			Vec3d vel = dir.multiply(0.5 + random.nextDouble() * 0.8);
			ParticleEffect type = switch (i % 3) {
				case 0 -> ParticleTypes.FLAME;
				case 1 -> ParticleTypes.ELECTRIC_SPARK;
				default -> RED_SPARK;
			};
			world.addParticle(type, p.x, p.y, p.z, vel.x, vel.y, vel.z);
		}
	}

	/** Brasas caindo, cada vez mais fortes conforme a Terra 2 se aproxima. */
	private static void shakeAndEmbers(PlayerEntity player, ClientWorld world) {
		float c = ClientState.display;
		Random random = world.getRandom();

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
				world.addParticle(ParticleTypes.FLAME, x, y, z, 0.0, -0.04, 0.0);
			} else {
				world.addParticle(ParticleTypes.ASH, x, y, z, 0.0, -0.02, 0.0);
			}
		}
	}
}

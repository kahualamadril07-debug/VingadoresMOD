package com.sentinela.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.sentinela.Config;
import com.sentinela.SentinelaMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Vector3f;

/**
 * Desenha no ceu (so no Overworld):
 *  - a Terra 2, que cresce e desce conforme a incursao avanca;
 *  - um brilho laranja atras dela e rachaduras de fogo quando esta perto;
 *  - o tunel de energia que liga voce a ela enquanto voce a segura (veja HoldEffectRenderer).
 *
 * O planeta e o brilho sao "billboards" (quadrados virados para a camera) com as texturas em
 * assets/sentinela/textures/environment/.
 */
public final class SkyRenderer {
	private SkyRenderer() {}

	/**
	 * Rede de seguranca: se o desenho customizado do ceu estourar por QUALQUER motivo
	 * (OptiFine/shaders, driver de video, mod conflitante), o jogo NUNCA crasha —
	 * o efeito e so desligado com um aviso no log.
	 */
	private static volatile boolean broken;

	private static final ResourceLocation PLANET = SentinelaMod.id("textures/environment/terra2.png");
	private static final ResourceLocation FIRE = SentinelaMod.id("textures/environment/terra2_fire.png");
	private static final ResourceLocation GLOW = SentinelaMod.id("textures/environment/glow.png");

	/** Distancia (em blocos) a que o "ceu" e desenhado. */
	private static final float DIST = 90.0f;

	public static void render(RenderLevelStageEvent event) {
		if (broken) {
			return;
		}
		try {
			renderSafe(event);
		} catch (Throwable t) {
			broken = true;
			com.mojang.logging.LogUtils.getLogger().error(
					"[Sentinela] Efeito de ceu desligado apos erro (o jogo continua normal): {}", t.toString());
		}
	}

	private static void renderSafe(RenderLevelStageEvent event) {
		if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.level.dimension() != Level.OVERWORLD) {
			return;
		}
		float c = ClientState.display;
		if (c < 0.01f) {
			return;
		}
		CamView view = new CamView(event);
		float t = ClientState.time + event.getPartialTick();

		Vec3 dir = Config.skyDir(c);
		// raio angular: pequena no horizonte, cobre quase o ceu todo no impacto
		double angular = 0.05 + 1.2 * c * c;
		float half = (float) (DIST * Math.tan(Math.min(angular, 1.42)));
		Vector3f center = new Vector3f((float) (dir.x * DIST), (float) (dir.y * DIST), (float) (dir.z * DIST));

		RenderSystem.enableBlend();
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.disableCull();

		float pulse = 0.85f + 0.15f * Mth.sin(t * 0.12f);
		draw(view, GLOW, center, half * 1.5f, half * 1.5f, 0.0f, 1.0f, 0.42f, 0.10f, 0.6f * c * pulse, true);
		draw(view, PLANET, center, half, half, t * 0.0015f, 1.0f, 1.0f, 1.0f, 1.0f, false);
		if (c > 0.4f) {
			float fire = Mth.clamp((c - 0.4f) * 1.8f, 0.0f, 1.0f) * pulse;
			draw(view, FIRE, center, half, half, t * 0.0015f, 1.0f, 1.0f, 1.0f, fire, true);
		}

		if (ClientState.holdFade > 0.02f) {
			HoldEffectRenderer.render(view, dir, t, half, DIST);
		}

		RenderSystem.defaultBlendFunc();
		RenderSystem.disableBlend();
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
	}

	private static void draw(CamView view, ResourceLocation texture, Vector3f c, float hw, float hh, float rotation,
							 float r, float g, float b, float a, boolean additive) {
		if (a <= 0.004f) {
			return;
		}
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, texture);
		if (additive) {
			RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
		} else {
			RenderSystem.defaultBlendFunc();
		}

		float cos = (float) Math.cos(rotation);
		float sin = (float) Math.sin(rotation);
		BufferBuilder buf = Tesselator.getInstance().getBuilder();
		buf.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		corner(view, buf, c, -hw, -hh, cos, sin, 0.0f, 1.0f, r, g, b, a);
		corner(view, buf, c, hw, -hh, cos, sin, 1.0f, 1.0f, r, g, b, a);
		corner(view, buf, c, hw, hh, cos, sin, 1.0f, 0.0f, r, g, b, a);
		corner(view, buf, c, -hw, hh, cos, sin, 0.0f, 0.0f, r, g, b, a);
		BufferUploader.drawWithShader(buf.end());
	}

	/** Canto do billboard: centro + offset girado no plano da tela (eixos right/up da camera). */
	private static void corner(CamView view, BufferBuilder buf, Vector3f c, float x, float y, float cos, float sin,
							   float u, float v, float r, float g, float b, float a) {
		float rx = x * cos - y * sin;
		float ry = x * sin + y * cos;
		view.vertex(buf,
				new Vector3f(
						c.x + view.right.x * rx + view.up.x * ry,
						c.y + view.right.y * rx + view.up.y * ry,
						c.z + view.right.z * rx + view.up.z * ry),
				u, v, r, g, b, a);
	}
}

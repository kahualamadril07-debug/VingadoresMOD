package com.sentinela.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.sentinela.Config;
import com.sentinela.SentinelaMod;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Matrix4f;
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

	private static final Identifier PLANET = SentinelaMod.id("textures/environment/terra2.png");
	private static final Identifier FIRE = SentinelaMod.id("textures/environment/terra2_fire.png");
	private static final Identifier GLOW = SentinelaMod.id("textures/environment/glow.png");

	/** Distancia (em blocos) a que o "ceu" e desenhado. */
	private static final float DIST = 90.0f;

	public static void render(WorldRenderContext context) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.world == null || !mc.world.getRegistryKey().equals(World.OVERWORLD)) {
			return;
		}
		float c = ClientState.display;
		if (c < 0.01f) {
			return;
		}
		MatrixStack matrices = context.matrixStack();
		if (matrices == null) {
			return;
		}
		Matrix4f view = matrices.peek().getPositionMatrix();
		float t = ClientState.time + mc.getRenderTickCounter().getTickDelta(false);

		Vec3d dir = Config.skyDir(c);
		// raio angular: pequena no horizonte, cobre quase o ceu todo no impacto
		double angular = 0.05 + 1.2 * c * c;
		float half = (float) (DIST * Math.tan(Math.min(angular, 1.42)));
		Vector3f center = toView(dir, DIST, 0.0f, view);

		RenderSystem.enableBlend();
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.disableCull();

		float pulse = 0.85f + 0.15f * MathHelper.sin(t * 0.12f);
		draw(GLOW, center, half * 1.5f, half * 1.5f, 0.0f, 1.0f, 0.42f, 0.10f, 0.6f * c * pulse, true);
		draw(PLANET, center, half, half, t * 0.0015f, 1.0f, 1.0f, 1.0f, 1.0f, false);
		if (c > 0.4f) {
			float fire = MathHelper.clamp((c - 0.4f) * 1.8f, 0.0f, 1.0f) * pulse;
			draw(FIRE, center, half, half, t * 0.0015f, 1.0f, 1.0f, 1.0f, fire, true);
		}

		if (ClientState.holdFade > 0.02f) {
			HoldEffectRenderer.render(dir, view, t, half, DIST);
		}

		RenderSystem.defaultBlendFunc();
		RenderSystem.disableBlend();
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
	}

	/** Ponto no mundo (relativo a camera) -> espaco da camera. */
	private static Vector3f toView(Vec3d dir, float distance, float yOffset, Matrix4f view) {
		return new Vector3f((float) (dir.x * distance), (float) (dir.y * distance) + yOffset, (float) (dir.z * distance))
				.mulPosition(view);
	}

	private static void draw(Identifier texture, Vector3f c, float hw, float hh, float rotation,
							 float r, float g, float b, float a, boolean additive) {
		if (a <= 0.004f) {
			return;
		}
		RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
		RenderSystem.setShaderTexture(0, texture);
		if (additive) {
			RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
		} else {
			RenderSystem.defaultBlendFunc();
		}

		float cos = (float) Math.cos(rotation);
		float sin = (float) Math.sin(rotation);
		BufferBuilder buf = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
		corner(buf, c, -hw, -hh, cos, sin, 0.0f, 1.0f, r, g, b, a);
		corner(buf, c, hw, -hh, cos, sin, 1.0f, 1.0f, r, g, b, a);
		corner(buf, c, hw, hh, cos, sin, 1.0f, 0.0f, r, g, b, a);
		corner(buf, c, -hw, hh, cos, sin, 0.0f, 0.0f, r, g, b, a);
		BufferRenderer.drawWithGlobalProgram(buf.end());
	}

	private static void corner(BufferBuilder buf, Vector3f c, float x, float y, float cos, float sin,
							   float u, float v, float r, float g, float b, float a) {
		float rx = x * cos - y * sin;
		float ry = x * sin + y * cos;
		buf.vertex(c.x + rx, c.y + ry, c.z).texture(u, v).color(r, g, b, a);
	}
}

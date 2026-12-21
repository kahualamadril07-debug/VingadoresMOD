package com.sentinela.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.sentinela.SentinelaMod;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Efeito de segurar a Terra 2: um tunel de energia (estilo buraco de minhoca) ligando voce ao planeta.
 *
 *  1. Tunel em funil: malha com grade brilhante, larga nas duas pontas e estreita no meio.
 *  2. Arcos de energia curvos em espiral em volta do tunel, azul-esverdeados e dourados.
 *  3. Nucleo dourado-branco no eixo (varios brilhos empilhados).
 *  4. Aneis ovais nas duas bocas do tunel.
 *
 * Com muita energia as cores sao azul/verde-agua e dourado; quando a energia acaba, viram laranja e vermelho.
 * Todos os tamanhos crescem com a distancia para o efeito parecer igual de perto e de longe.
 * Chamado pelo SkyRenderer, que ja deixou o blend ligado, o depth desligado e o cull desligado.
 */
final class HoldEffectRenderer {
	private HoldEffectRenderer() {}

	private static final Identifier GRID = SentinelaMod.id("textures/environment/grid.png");
	private static final Identifier STREAK = SentinelaMod.id("textures/environment/streak.png");
	private static final Identifier GLOW = SentinelaMod.id("textures/environment/glow.png");
	private static final Identifier RING = SentinelaMod.id("textures/environment/ring.png");

	private static final float D0 = 3.0f;
	private static final int AROUND = 32;
	private static final int ALONG = 40;
	private static final int RIBBONS = 6;
	private static final int SAMPLES = 40;
	private static final int GLOWS = 16;

	private static final float NEAR_RADIUS = 9.0f;
	private static final float THROAT_RADIUS = 3.2f;

	/** Sistema de coordenadas do tunel: eixo (dir) e dois vetores perpendiculares a ele. */
	private static final class Frame {
		final Vec3d dir;
		final Vec3d u;
		final Vec3d v;
		final float dist;
		final float farRadius;
		final Matrix4f view;
		final float t;

		Frame(Vec3d dir, float dist, float farRadius, Matrix4f view, float t) {
			this.dir = dir;
			Vec3d ref = Math.abs(dir.y) > 0.95 ? new Vec3d(1, 0, 0) : new Vec3d(0, 1, 0);
			this.u = dir.crossProduct(ref).normalize();
			this.v = dir.crossProduct(this.u);
			this.dist = dist;
			this.farRadius = farRadius;
			this.view = view;
			this.t = t;
		}

		float axial(float s) {
			return D0 + s * (dist - D0);
		}

		/** Raio do funil em s (0 = perto de voce, 1 = na Terra 2): largo, estreito no meio, largo. */
		float radius(float s) {
			float x = Math.abs(2.0f * s - 1.0f);
			float edge = s < 0.5f ? NEAR_RADIUS : farRadius;
			float r = THROAT_RADIUS + (edge - THROAT_RADIUS) * (float) Math.pow(x, 2.2);
			return r * (1.0f + 0.05f * MathHelper.sin(s * 22.0f - t * 0.3f));
		}

		/** Ponto do tunel (eixo s, raio r, angulo a) no espaco da camera. */
		Vector3f point(float s, float r, float a) {
			double d = axial(s);
			double cos = Math.cos(a) * r;
			double sin = Math.sin(a) * r;
			return new Vector3f(
					(float) (dir.x * d + u.x * cos + v.x * sin),
					(float) (dir.y * d + u.y * cos + v.y * sin),
					(float) (dir.z * d + u.z * cos + v.z * sin)).mulPosition(view);
		}
	}

	static void render(Vec3d dir, Matrix4f view, float t, float planetHalf, float dist) {
		float fade = ClientState.holdFade;
		float energy = ClientState.totalTicks > 0 ? 1.0f : MathHelper.clamp(ClientState.energy / 100.0f, 0.0f, 1.0f);
		float farRadius = MathHelper.clamp(planetHalf * 0.55f, 12.0f, 40.0f);
		Frame f = new Frame(dir, dist, farRadius, view, t);

		float[] gridColor = mix(1.0f, 0.45f, 0.15f, 0.35f, 0.80f, 1.00f, energy);
		float[] teal = mix(1.0f, 0.30f, 0.10f, 0.10f, 0.95f, 0.85f, energy);
		float[] gold = mix(1.0f, 0.35f, 0.05f, 1.0f, 0.85f, 0.40f, energy);
		float[] core = mix(1.0f, 0.55f, 0.20f, 1.0f, 0.95f, 0.75f, energy);
		float pulse = 0.85f + 0.15f * MathHelper.sin(t * 0.35f);

		drawTunnel(f, gridColor, fade * 0.8f * pulse);
		drawBeam(f, core, fade * pulse);
		drawRibbons(f, teal, gold, fade);
		drawRims(f, gold, fade, t);
	}

	// ------------------------------------------------------------------ tunel

	private static void drawTunnel(Frame f, float[] c, float strength) {
		Vector3f[][] pts = new Vector3f[ALONG + 1][AROUND + 1];
		for (int j = 0; j <= ALONG; j++) {
			float s = (float) j / ALONG;
			float r = f.radius(s);
			for (int i = 0; i <= AROUND; i++) {
				pts[j][i] = f.point(s, r, (float) (i * Math.PI * 2.0 / AROUND));
			}
		}

		begin(GRID, true);
		BufferBuilder buf = quads();
		for (int j = 0; j < ALONG; j++) {
			float s0 = (float) j / ALONG;
			float s1 = (float) (j + 1) / ALONG;
			float a0 = tunnelAlpha(s0) * strength;
			float a1 = tunnelAlpha(s1) * strength;
			float v0 = s0 * 24.0f - f.t * 0.08f; // a grade corre em direcao a Terra 2
			float v1 = s1 * 24.0f - f.t * 0.08f;
			for (int i = 0; i < AROUND; i++) {
				float u0 = (float) i / AROUND * 16.0f;
				float u1 = (float) (i + 1) / AROUND * 16.0f;
				vertex(buf, pts[j][i], u0, v0, c, a0);
				vertex(buf, pts[j][i + 1], u1, v0, c, a0);
				vertex(buf, pts[j + 1][i + 1], u1, v1, c, a1);
				vertex(buf, pts[j + 1][i], u0, v1, c, a1);
			}
		}
		BufferRenderer.drawWithGlobalProgram(buf.end());
	}

	/** Some nas pontas perto de voce para nao ter borda dura; fica forte do meio ate a Terra 2. */
	private static float tunnelAlpha(float s) {
		float in = MathHelper.clamp(s / 0.10f, 0.0f, 1.0f);
		return in * in * (3.0f - 2.0f * in) * 0.7f;
	}

	// ------------------------------------------------------------------ feixe

	/** Nucleo dourado-branco: brilhos empilhados no eixo, maiores quanto mais longe. */
	private static void drawBeam(Frame f, float[] c, float strength) {
		begin(GLOW, true);
		BufferBuilder buf = quads();
		for (int k = 0; k < GLOWS; k++) {
			float s = (k + 0.5f) / GLOWS;
			Vector3f p = f.point(s, 0.0f, 0.0f);
			float size = 1.8f + 0.11f * f.axial(s) + 1.5f * MathHelper.sin(s * 9.0f - f.t * 0.4f) * 0.3f;
			float a = strength * (0.28f + 0.25f * s);
			billboard(buf, p, size, size, c, a);
		}
		// brilho grande de cada ponta
		billboard(buf, f.point(0.0f, 0.0f, 0.0f), 7.0f, 7.0f, c, strength * 0.35f);
		billboard(buf, f.point(1.0f, 0.0f, 0.0f), f.farRadius * 1.4f, f.farRadius * 1.4f, c, strength * 0.7f);
		BufferRenderer.drawWithGlobalProgram(buf.end());
	}

	// ------------------------------------------------------------------ arcos

	/** Arcos de energia em espiral, voltados para a camera, que passam para fora do tunel e voltam. */
	private static void drawRibbons(Frame f, float[] teal, float[] gold, float strength) {
		begin(STREAK, true);
		BufferBuilder buf = quads();
		for (int k = 0; k < RIBBONS; k++) {
			float[] color = (k % 2 == 0) ? teal : gold;
			float sign = (k % 3 == 0) ? -1.0f : 1.0f;
			float phi0 = (float) (k * Math.PI * 2.0 / RIBBONS);
			float bulgeAmount = 0.55f + 0.45f * MathHelper.sin(k * 1.9f);
			float widthMul = 0.7f + 0.3f * MathHelper.sin(k * 2.3f + f.t * 0.05f);

			Vector3f[] p = new Vector3f[SAMPLES + 1];
			float[] w = new float[SAMPLES + 1];
			float[] a = new float[SAMPLES + 1];
			for (int i = 0; i <= SAMPLES; i++) {
				float tt = (float) i / SAMPLES;
				float s = tt;
				float arc = MathHelper.sin((float) Math.PI * tt);
				float radius = f.radius(s) * (1.1f + 0.9f * bulgeAmount * arc);
				float angle = phi0 + sign * (tt * 2.2f + f.t * 0.02f);
				p[i] = f.point(s, radius, angle);
				w[i] = (0.5f + 0.045f * f.axial(s)) * (float) Math.pow(arc, 0.7) * widthMul + 0.04f;
				a[i] = strength * (float) Math.pow(arc, 0.8) * 0.9f;
			}
			for (int i = 0; i < SAMPLES; i++) {
				float[] n0 = normal(p, i);
				float[] n1 = normal(p, i + 1);
				float v0 = (float) i / SAMPLES * 3.0f - f.t * 0.03f;
				float v1 = (float) (i + 1) / SAMPLES * 3.0f - f.t * 0.03f;
				vertex(buf, offset(p[i], n0, w[i]), 0.0f, v0, color, a[i]);
				vertex(buf, offset(p[i], n0, -w[i]), 1.0f, v0, color, a[i]);
				vertex(buf, offset(p[i + 1], n1, -w[i + 1]), 1.0f, v1, color, a[i + 1]);
				vertex(buf, offset(p[i + 1], n1, w[i + 1]), 0.0f, v1, color, a[i + 1]);
			}
		}
		BufferRenderer.drawWithGlobalProgram(buf.end());
	}

	/** Perpendicular (no plano da tela) a direcao da curva no ponto i. */
	private static float[] normal(Vector3f[] p, int i) {
		Vector3f a = p[Math.max(i - 1, 0)];
		Vector3f b = p[Math.min(i + 1, p.length - 1)];
		float tx = b.x - a.x;
		float ty = b.y - a.y;
		float len = (float) Math.sqrt(tx * tx + ty * ty);
		if (len < 1.0E-4f) {
			return new float[]{0.0f, 1.0f};
		}
		return new float[]{-ty / len, tx / len};
	}

	private static Vector3f offset(Vector3f p, float[] n, float amount) {
		return new Vector3f(p.x + n[0] * amount, p.y + n[1] * amount, p.z);
	}

	// ------------------------------------------------------------------ bocas

	private static void drawRims(Frame f, float[] c, float fade, float t) {
		begin(RING, true);
		BufferBuilder buf = quads();
		for (int k = 0; k < 3; k++) {
			float phase = ((t * 0.025f) + k / 3.0f) % 1.0f;
			float grow = 0.6f + 0.9f * phase;
			float a = fade * (1.0f - phase) * 0.9f;
			Vector3f nearP = f.point(0.0f, 0.0f, 0.0f);
			Vector3f farP = f.point(1.0f, 0.0f, 0.0f);
			float nearSize = NEAR_RADIUS * grow;
			float farSize = f.farRadius * 1.5f * grow;
			billboard(buf, nearP, nearSize, nearSize * 0.55f, c, a);
			billboard(buf, farP, farSize, farSize * 0.55f, c, a);
		}
		BufferRenderer.drawWithGlobalProgram(buf.end());
	}

	// ---------------------------------------------------------------- helpers

	private static float[] mix(float r0, float g0, float b0, float r1, float g1, float b1, float t) {
		return new float[]{
				MathHelper.lerp(t, r0, r1),
				MathHelper.lerp(t, g0, g1),
				MathHelper.lerp(t, b0, b1)};
	}

	private static void begin(Identifier texture, boolean additive) {
		RenderSystem.setShader(GameRenderer::getPositionTexColorProgram);
		RenderSystem.setShaderTexture(0, texture);
		if (additive) {
			RenderSystem.blendFunc(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE);
		} else {
			RenderSystem.defaultBlendFunc();
		}
	}

	private static BufferBuilder quads() {
		return Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);
	}

	private static void vertex(BufferBuilder buf, Vector3f p, float u, float v, float[] c, float a) {
		buf.vertex(p.x, p.y, p.z).texture(u, v).color(c[0], c[1], c[2], MathHelper.clamp(a, 0.0f, 1.0f));
	}

	/** Quadrado voltado para a camera (ja no espaco da camera) com a textura inteira. */
	private static void billboard(BufferBuilder buf, Vector3f c, float hw, float hh, float[] color, float a) {
		buf.vertex(c.x - hw, c.y - hh, c.z).texture(0.0f, 1.0f).color(color[0], color[1], color[2], a);
		buf.vertex(c.x + hw, c.y - hh, c.z).texture(1.0f, 1.0f).color(color[0], color[1], color[2], a);
		buf.vertex(c.x + hw, c.y + hh, c.z).texture(1.0f, 0.0f).color(color[0], color[1], color[2], a);
		buf.vertex(c.x - hw, c.y + hh, c.z).texture(0.0f, 0.0f).color(color[0], color[1], color[2], a);
	}
}

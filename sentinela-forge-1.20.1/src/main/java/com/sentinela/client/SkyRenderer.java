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
 * Ceu do Sentinela:
 *  - Terra 2 = ESFERA 3D DE VERDADE (geometria real, girando), com pop-up de hiperespaco
 *    quando a incursao comeca (ela "pula" pro ceu com flash, igual nave saindo do vao);
 *  - No espaco (dimensao sentinela:espaco): sistema solar de bolas 3D (sol + planetas,
 *    com aneis em Saturno) — NENHUM planeta e exploravel, so visual.
 *
 * Rede de seguranca: qualquer erro desliga o efeito sem crashar.
 */
public final class SkyRenderer {
	private SkyRenderer() {}

	private static volatile boolean broken;

	private static final ResourceLocation FIRE = SentinelaMod.id("textures/environment/terra2_fire.png");
	private static final ResourceLocation GLOW = SentinelaMod.id("textures/environment/glow.png");

	private static final float DIST = 90.0f;

	// ---------------- malha 3D de esfera (geometria real) ----------------
	private static final int SEG = 22, RINGS = 14;
	private static final float[] SPHERE = buildSphere();

	private static float[] buildSphere() {
		float[] out = new float[SEG * RINGS * 2 * 9];
		int k = 0;
		for (int iy = 0; iy < RINGS; iy++) {
			double v0 = Math.PI * iy / RINGS, v1 = Math.PI * (iy + 1) / RINGS;
			for (int ix = 0; ix < SEG; ix++) {
				double u0 = 2 * Math.PI * ix / SEG, u1 = 2 * Math.PI * (ix + 1) / SEG;
				float[] p00 = pt(u0, v0), p10 = pt(u1, v0), p11 = pt(u1, v1), p01 = pt(u0, v1);
				k = tri(out, k, p00, p10, p11);
				k = tri(out, k, p00, p11, p01);
			}
		}
		return out;
	}

	private static float[] pt(double u, double v) {
		return new float[]{(float) (Math.sin(v) * Math.cos(u)), (float) Math.cos(v), (float) (Math.sin(v) * Math.sin(u))};
	}

	private static int tri(float[] out, int k, float[] a, float[] b, float[] c) {
		out[k++] = a[0]; out[k++] = a[1]; out[k++] = a[2];
		out[k++] = b[0]; out[k++] = b[1]; out[k++] = b[2];
		out[k++] = c[0]; out[k++] = c[1]; out[k++] = c[2];
		return k;
	}

	// estilos de cor
	private static final int STYLE_SOLID = 0, STYLE_TERRA = 1, STYLE_GAS = 2, STYLE_SUN = 3;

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
		if (mc.level == null) {
			return;
		}
		boolean inSpace = mc.level.dimension().location().toString().equals("sentinela:espaco");
		float c = ClientState.display;
		if (!inSpace && c < 0.13f) {
			return;
		}
		CamView view = new CamView(event);
		float t = ClientState.time + event.getPartialTick();

		RenderSystem.enableBlend();
		RenderSystem.disableDepthTest();
		RenderSystem.depthMask(false);
		RenderSystem.disableCull();

		BufferBuilder buf = Tesselator.getInstance().getBuilder();

		if (inSpace) {
			drawSolarSystem(view, buf, t, c);
		}

		// Terra 2: esfera 3D com pop-up de hiperespaco (so a partir de c=0.13)
		if (c > 0.13f) {
			float pop = Mth.clamp((c - 0.13f) * 9.0f, 0.0f, 1.0f);
			pop = pop * pop * (3.0f - 2.0f * pop);
			Vec3 dir = Config.skyDir(c);
			double angular = 0.05 + 1.2 * c * c;
			float half = (float) (DIST * Math.tan(Math.min(angular, 1.42))) * pop;
			Vector3f center = new Vector3f((float) (dir.x * DIST), (float) (dir.y * DIST), (float) (dir.z * DIST));

			float pulse = 0.85f + 0.15f * Mth.sin(t * 0.12f);
			draw(view, GLOW, center, half * 1.5f, half * 1.5f, 0.0f, 1.0f, 0.42f, 0.10f, 0.6f * c * pulse, true);
			if (half > 0.4f) {
				drawSphere(view, buf, center, half, t * 0.004f, 1f, 1f, 1f, 1f, STYLE_TERRA);
				if (c > 0.4f) {
					float fire = Mth.clamp((c - 0.4f) * 1.8f, 0.0f, 1.0f) * pulse;
					draw(view, FIRE, center, half, half, t * 0.0015f, 1.0f, 1.0f, 1.0f, fire, true);
				}
			}
			if (ClientState.holdFade > 0.02f) {
				HoldEffectRenderer.render(view, dir, t, half, DIST);
			}
		}

		RenderSystem.defaultBlendFunc();
		RenderSystem.disableBlend();
		RenderSystem.enableDepthTest();
		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
	}

	// ---------------- sistema solar (so visual, nada exploravel) ----------------
	private static void drawSolarSystem(CamView view, BufferBuilder buf, float t, float c) {
		// sol
		Vector3f sun = dirAt(95f, 18f).mul(DIST);
		draw(view, GLOW, sun, 26f, 26f, 0f, 1.0f, 0.85f, 0.35f, 0.9f, true);
		drawSphere(view, buf, sun, 10f, t * 0.002f, 1f, 0.92f, 0.55f, 1f, STYLE_SUN);

		// planeta, yaw, pitch, raio, estilo, cores
		planet(view, buf, t, 128f, 14f, 3.2f, STYLE_SOLID, 0.72f, 0.62f, 0.55f);   // mercurio
		planet(view, buf, t, 150f, 22f, 5.0f, STYLE_SOLID, 0.88f, 0.72f, 0.42f);   // venus
		planet(view, buf, t, 172f, 30f, 5.4f, STYLE_TERRA, 1f, 1f, 1f);            // terra
		planet(view, buf, t, 196f, 24f, 4.2f, STYLE_SOLID, 0.78f, 0.36f, 0.22f);   // marte
		planet(view, buf, t, 222f, 34f, 9.5f, STYLE_GAS, 0.82f, 0.70f, 0.52f);     // jupiter
		planetRing(view, buf, t, 252f, 20f, 8.0f, 0.86f, 0.76f, 0.55f);            // saturno + anel
		planet(view, buf, t, 282f, 30f, 6.5f, STYLE_SOLID, 0.55f, 0.78f, 0.82f);   // urano
		planet(view, buf, t, 312f, 18f, 6.2f, STYLE_SOLID, 0.30f, 0.42f, 0.85f);   // netuno
	}

	private static void planet(CamView view, BufferBuilder buf, float t, float yaw, float pitch, float radius,
			int style, float r, float g, float b) {
		Vector3f p = dirAt(yaw, pitch).mul(DIST);
		drawSphere(view, buf, p, radius, t * 0.003f, r, g, b, 1f, style);
	}

	private static void planetRing(CamView view, BufferBuilder buf, float t, float yaw, float pitch, float radius,
			float r, float g, float b) {
		Vector3f p = dirAt(yaw, pitch).mul(DIST);
		drawSphere(view, buf, p, radius, t * 0.003f, r, g, b, 1f, STYLE_GAS);
		// anel: duas circunferencias planas (inclinadas ~20 graus)
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		float tilt = 0.35f;
		for (int pass = 0; pass < 2; pass++) {
			float r0 = radius * (1.35f + 0.25f * pass), r1 = r0 + radius * 0.22f;
			float cosT = (float) Math.cos(tilt), sinT = (float) Math.sin(tilt);
			for (int i = 0; i < 40; i++) {
				double a0 = 2 * Math.PI * i / 40, a1 = 2 * Math.PI * (i + 1) / 40;
				Vector3f q0 = ringPt(a0, r0, cosT, sinT).add(p);
				Vector3f q1 = ringPt(a1, r0, cosT, sinT).add(p);
				Vector3f q2 = ringPt(a1, r1, cosT, sinT).add(p);
				Vector3f q3 = ringPt(a0, r1, cosT, sinT).add(p);
				vc(view, buf, q0, r * 0.85f, g * 0.82f, b * 0.7f, 0.8f);
				vc(view, buf, q1, r * 0.85f, g * 0.82f, b * 0.7f, 0.8f);
				vc(view, buf, q2, r, g, b, 0.8f);
				vc(view, buf, q0, r * 0.85f, g * 0.82f, b * 0.7f, 0.8f);
				vc(view, buf, q2, r, g, b, 0.8f);
				vc(view, buf, q3, r, g, b, 0.8f);
			}
		}
		BufferUploader.drawWithShader(buf.end());
	}

	private static Vector3f ringPt(double a, float rad, float cosT, float sinT) {
		float x = (float) (Math.cos(a) * rad), z = (float) (Math.sin(a) * rad);
		return new Vector3f(x, z * sinT * 0.3f + 0f, z * cosT); // leve inclinacao
	}

	// ---------------- esfera 3D com iluminacao ----------------
	private static void drawSphere(CamView view, BufferBuilder buf, Vector3f center, float radius, float rotY,
			float r, float g, float b, float alpha, int style) {
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		buf.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
		float cosR = (float) Math.cos(rotY), sinR = (float) Math.sin(rotY);
		// luz vindo do "sol" da cena
		Vector3f light = new Vector3f(0.55f, 0.35f, 0.75f).normalize();
		for (int i = 0; i < SPHERE.length; i += 3) {
			float nx = SPHERE[i], ny = SPHERE[i + 1], nz = SPHERE[i + 2];
			float rx = nx * cosR + nz * sinR, rz = -nx * sinR + nz * cosR;
			float lam = 0.22f + 0.78f * Math.max(0f, rx * light.x + ny * light.y + rz * light.z);
			float cr = r, cg = g, cb = b;
			if (style == STYLE_TERRA) {
				// continentes falsos + polos brancos + oceano
				float v = (float) (Math.sin(rx * 5.1f) + Math.sin(ny * 7.3f + 2.1f) + Math.sin(rz * 6.7f + 4.2f));
				if (Math.abs(ny) > 0.80f) { cr = 0.95f; cg = 0.96f; cb = 1.0f; }
				else if (v > 0.55f) { cr = 0.25f; cg = 0.55f; b = 0.28f; cb = 0.28f; }
				else if (v > 0.25f) { cr = 0.20f; cg = 0.42f; cb = 0.22f; }
				else { cr = 0.12f; cg = 0.28f; cb = 0.62f; }
			} else if (style == STYLE_GAS) {
				float band = 0.5f + 0.5f * (float) Math.sin(ny * 9.0f + rotY * 2.0f);
				cr = r * (0.82f + 0.30f * band); cg = g * (0.82f + 0.28f * band); cb = b * (0.82f + 0.24f * band);
			} else if (style == STYLE_SUN) {
				lam = 1.0f;
				float hot = 0.85f + 0.15f * (float) Math.sin(rx * 8 + rz * 6 + rotY * 5);
				cr = r * hot; cg = g * hot; cb = b * hot;
			}
			vc(view, buf, new Vector3f(
					center.x + rx * radius,
					center.y + ny * radius,
					center.z + rz * radius), cr * lam, cg * lam, cb * lam, alpha);
		}
		BufferUploader.drawWithShader(buf.end());
	}

	private static void vc(CamView view, BufferBuilder buf, Vector3f p, float r, float g, float b, float a) {
		buf.vertex(view.mat, p.x, p.y, p.z).color(r, g, b, a).endVertex();
	}

	private static Vector3f dirAt(float yawDeg, float pitchDeg) {
		double yaw = Math.toRadians(yawDeg), pitch = Math.toRadians(pitchDeg);
		return new Vector3f(
				(float) (Math.cos(pitch) * Math.cos(yaw)),
				(float) Math.sin(pitch),
				(float) (Math.cos(pitch) * Math.sin(yaw)));
	}

	// ---------------- efeitos 2D existentes (brilho/fogo da Terra 2) ----------------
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

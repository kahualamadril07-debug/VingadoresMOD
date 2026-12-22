package com.sentinela.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;

/**
 * ESCUDO VISUAL do Sentinela: esfera 3D de energia ao redor do jogador enquanto
 * o escudo de forca esta ativo (referencia: Shield do FiskHeroes).
 */
public final class ShieldRenderer {
	private ShieldRenderer() {}

	private static final int SEG = 20, RINGS = 12;

	public static void render(RenderLevelStageEvent event) {
		if (ClientState.shieldTicks <= 0
				|| event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) {
			return;
		}
		float pt = event.getPartialTick();
		Vec3 pos = mc.player.getPosition(pt).add(0, mc.player.getBbHeight() * 0.5, 0);
		float rot = (ClientState.time + pt) * 0.02f;
		float pulse = 0.07f + 0.03f * (float) Math.sin((ClientState.time + pt) * 0.15f);

		RenderSystem.enableBlend();
		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA,
				com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
		RenderSystem.setShader(GameRenderer::getPositionColorShader);

		CamView view = new CamView(event);
		BufferBuilder buf = Tesselator.getInstance().getBuilder();
		buf.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
		float cosR = (float) Math.cos(rot), sinR = (float) Math.sin(rot);
		for (int iy = 0; iy < RINGS; iy++) {
			double v0 = Math.PI * iy / RINGS, v1 = Math.PI * (iy + 1) / RINGS;
			for (int ix = 0; ix < SEG; ix++) {
				double u0 = 2 * Math.PI * ix / SEG, u1 = 2 * Math.PI * (ix + 1) / SEG;
				float[] p00 = pt(u0, v0), p10 = pt(u1, v0), p11 = pt(u1, v1), p01 = pt(u0, v1);
				quad(view, buf, pos, cosR, sinR, p00, p10, p11, p01, pulse);
			}
		}
		BufferUploader.drawWithShader(buf.end());

		RenderSystem.defaultBlendFunc();
		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
	}

	private static float[] pt(double u, double v) {
		return new float[]{(float) (Math.sin(v) * Math.cos(u)), (float) Math.cos(v), (float) (Math.sin(v) * Math.sin(u))};
	}

	private static void quad(CamView view, BufferBuilder buf, Vec3 c, float cosR, float sinR,
			float[] a, float[] b, float[] d, float[] e, float alpha) {
		tri(view, buf, c, cosR, sinR, a, b, d, alpha);
		tri(view, buf, c, cosR, sinR, a, d, e, alpha);
	}

	private static void tri(CamView view, BufferBuilder buf, Vec3 c, float cosR, float sinR,
			float[] a, float[] b, float[] d, float alpha) {
		v(view, buf, c, cosR, sinR, a, alpha);
		v(view, buf, c, cosR, sinR, b, alpha);
		v(view, buf, c, cosR, sinR, d, alpha);
	}

	private static void v(CamView view, BufferBuilder buf, Vec3 c, float cosR, float sinR, float[] n, float alpha) {
		float rx = n[0] * cosR + n[2] * sinR, rz = -n[0] * sinR + n[2] * cosR;
		// brilho nas bordas: mais forte onde a normal aponta de lado
		float edge = 0.45f + 0.55f * (1.0f - Math.abs(n[1]));
		float r = 0.95f * edge, g = 0.82f * edge, b = 0.35f * edge;
		buf.vertex(view.mat, (float) (c.x + rx * 1.18f), (float) (c.y + n[1] * 1.18f), (float) (c.z + rz * 1.18f))
				.color(r, g, b, alpha).endVertex();
	}
}

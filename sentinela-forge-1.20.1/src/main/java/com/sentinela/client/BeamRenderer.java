package com.sentinela.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Vector3f;

/**
 * MODELO 3D do feixe do Raio do Sentinela (referencia: feixes dos mods de heroi
 * tipo beacon/laser): duas quads cruzadas com nucleo brilhante + brilho externo
 * dourado, do olho do jogador ate o ponto de impacto, com orbe no impacto.
 * So cliente, jogador local.
 */
public final class BeamRenderer {
	private BeamRenderer() {}

	/** Ligar/desligar quando o jogador local segura a tecla do raio. */
	public static volatile boolean localCasting;

	private static int frames;

	/** 0..1 — quanto tempo o jogador ja esta segurando o raio (carga). */
	public static float charge() {
		return Math.min(1.0f, frames / 60.0f);
	}

	private static final float DIST = 60.0f;

	public static void render(RenderLevelStageEvent event) {
		if (!localCasting || event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
			if (!localCasting) {
				frames = 0;
			}
			return;
		}
		frames++;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null) {
			return;
		}
		float pt = event.getPartialTick();
		Vec3 eye = mc.player.getEyePosition(pt);
		Vec3 look = mc.player.getViewVector(pt).normalize();
		Vec3 end = eye.add(look.scale(DIST));
		HitResult hit = mc.level.clip(new ClipContext(eye, end,
				ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
		if (hit.getType() != HitResult.Type.MISS) {
			end = hit.getLocation();
		}

		RenderSystem.enableBlend();
		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);

		CamView view = new CamView(event);
		// eixo do feixe
		Vector3f a = new Vector3f((float) eye.x, (float) eye.y, (float) eye.z);
		Vector3f b = new Vector3f((float) end.x, (float) end.y, (float) end.z);
		Vector3f axis = new Vector3f(b.x - a.x, b.y - a.y, b.z - a.z);
		float len = axis.length();
		if (len > 0.05f) {
			axis.div(len);
			// dois vetores perpendiculares ao eixo
			Vector3f up = Math.abs(axis.y) > 0.92f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0);
			Vector3f side1 = new Vector3f(axis).cross(up).normalize();
			Vector3f side2 = new Vector3f(axis).cross(side1).normalize();

			BufferBuilder buf = Tesselator.getInstance().getBuilder();

			float charge = charge();
			boolean iron = mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD)
					.getItem() instanceof com.sentinela.template.TemplateHelmetItem th
					&& "homem_de_ferro".equals(th.heroId());
			float gr = iron ? 1.0f : 0.80f, gg = iron ? 0.35f : 0.80f, gb = iron ? 0.22f : 0.22f;
			float cr = 1.0f, cg = iron ? 0.85f : 0.97f, cb = iron ? 0.70f : 0.72f;
			// brilho externo (largo, fraco)
			quadPair(buf, view.mat, a, b, side1, side2, 0.30f + charge * 0.28f, gr, gg, gb, 0.16f);
			// nucleo (fino)
			quadPair(buf, view.mat, a, b, side1, side2, 0.075f + charge * 0.09f, cr, cg, cb, 0.72f);

			// orbe de impacto
			orb(buf, view.mat, b, 0.42f, 1.0f, 0.88f, 0.35f, 0.45f);
			orb(buf, view.mat, b, 0.16f, 1.0f, 1.0f, 0.95f, 0.9f);
		}

		RenderSystem.defaultBlendFunc();
		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
		RenderSystem.disableBlend();
	}

	/** Duas quads cruzadas (X) ao longo do feixe. */
	private static void quadPair(BufferBuilder buf, org.joml.Matrix4f mat, Vector3f a, Vector3f b,
			Vector3f s1, Vector3f s2, float w, float r, float g, float bl, float alpha) {
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		buf.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
		quad(buf, mat, a, b, s1, w, r, g, bl, alpha);
		quad(buf, mat, a, b, s2, w, r, g, bl, alpha);
		BufferUploader.drawWithShader(buf.end());
	}

	private static void quad(BufferBuilder buf, org.joml.Matrix4f mat, Vector3f a, Vector3f b, Vector3f side, float w,
			float r, float g, float bl, float alpha) {
		Vector3f o = new Vector3f(side).mul(w);
		v(buf, mat, new Vector3f(a).add(o), r, g, bl, alpha * 0.25f);
		v(buf, mat, new Vector3f(a).sub(o), r, g, bl, alpha * 0.25f);
		v(buf, mat, new Vector3f(b).sub(o), r, g, bl, alpha);
		v(buf, mat, new Vector3f(a).add(o), r, g, bl, alpha * 0.25f);
		v(buf, mat, new Vector3f(b).sub(o), r, g, bl, alpha);
		v(buf, mat, new Vector3f(b).add(o), r, g, bl, alpha);
	}

	/** Orbe barato: quadricula em cruz menor no impacto. */
	private static void orb(BufferBuilder buf, org.joml.Matrix4f mat, Vector3f c, float size,
			float r, float g, float bl, float alpha) {
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		buf.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
		float h = size * 0.5f;
		v(buf, mat, new Vector3f(c.x - h, c.y - h, c.z), r, g, bl, alpha * 0.35f);
		v(buf, mat, new Vector3f(c.x + h, c.y - h, c.z), r, g, bl, alpha * 0.35f);
		v(buf, mat, new Vector3f(c.x + h, c.y + h, c.z), r, g, bl, alpha * 0.35f);
		v(buf, mat, new Vector3f(c.x - h, c.y - h, c.z), r, g, bl, alpha * 0.35f);
		v(buf, mat, new Vector3f(c.x + h, c.y + h, c.z), r, g, bl, alpha * 0.35f);
		v(buf, mat, new Vector3f(c.x - h, c.y + h, c.z), r, g, bl, alpha * 0.35f);
		v(buf, mat, new Vector3f(c.x, c.y - h, c.z - h), r, g, bl, alpha * 0.35f);
		v(buf, mat, new Vector3f(c.x, c.y - h, c.z + h), r, g, bl, alpha * 0.35f);
		v(buf, mat, new Vector3f(c.x, c.y + h, c.z + h), r, g, bl, alpha * 0.35f);
		v(buf, mat, new Vector3f(c.x, c.y - h, c.z - h), r, g, bl, alpha * 0.35f);
		v(buf, mat, new Vector3f(c.x, c.y + h, c.z + h), r, g, bl, alpha * 0.35f);
		v(buf, mat, new Vector3f(c.x, c.y + h, c.z - h), r, g, bl, alpha * 0.35f);
		BufferUploader.drawWithShader(buf.end());
	}

	private static void v(BufferBuilder buf, org.joml.Matrix4f mat, Vector3f p, float r, float g, float b, float a) {
		buf.vertex(mat, p.x, p.y, p.z).color(r, g, b, a).endVertex();
	}
}

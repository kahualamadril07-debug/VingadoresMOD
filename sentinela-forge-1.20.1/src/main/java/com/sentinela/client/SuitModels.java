package com.sentinela.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pecas 3D do Homem de Ferro importadas do datapack Sind (modelos Tabula):
 * foguetes do braco, bloco peitoral e canhoes. Renderizadas presas aos ossos
 * do jogador quando o traje esta equipado.
 */
public final class SuitModels {
	private SuitModels() {}

	private static final ResourceLocation TEX =
			new ResourceLocation("sentinela", "textures/skins/homem_de_ferro.png");
	private static final Map<String, ModelPart[]> CACHE = new HashMap<>();

	private static ModelPart[] build(float[][] boxes, int texW, int texH, float scale, float offY) {
		List<ModelPart> parts = new ArrayList<>();
		for (float[] b : boxes) {
			ModelPart p = new ModelPart(List.of(
					new ModelPart.Cube((int) b[0], (int) b[1], b[2] * scale, b[3] * scale + offY, b[4] * scale,
							b[5] * scale, b[6] * scale, b[7] * scale,
							b[8] * scale, b[9] * scale, b[10] * scale,
							false, texW, texH, java.util.Set.of())), Map.of());
			p.visible = true;
			parts.add(p);
		}
		return parts.toArray(new ModelPart[0]);
	}

	public static void render(PoseStack pose, MultiBufferSource buffers, int light,
			AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model) {
		ModelPart[] arms = CACHE.computeIfAbsent("arms",
				k -> build(SuitBoxes.ARMROCKET, SuitBoxes.ARMROCKET_TEXW, SuitBoxes.ARMROCKET_TEXH, 1.0f, 0f));
		ModelPart[] body = CACHE.computeIfAbsent("body",
				k -> build(SuitBoxes.BULKCHEST, SuitBoxes.BULKCHEST_TEXW, SuitBoxes.BULKCHEST_TEXH, 1.0f, 0f));
		ModelPart[] cannons = CACHE.computeIfAbsent("cannons",
				k -> build(SuitBoxes.CANNONS, SuitBoxes.CANNONS_TEXW, SuitBoxes.CANNONS_TEXH, 1.0f, 0f));

		pose.pushPose();
		pose.scale(1.025f, 1.025f, 1.025f);
		VertexConsumer buf = buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));
		// peitoral + canhoes no corpo
		for (ModelPart p : body) {
			p.copyFrom(model.body);
			p.render(pose, buf, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
		}
		for (ModelPart p : cannons) {
			p.copyFrom(model.body);
			p.render(pose, buf, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
		}
		// foguetes nos dois bracos
		for (ModelPart p : arms) {
			p.copyFrom(model.rightArm);
			p.render(pose, buf, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
		}
		for (ModelPart p : arms) {
			p.copyFrom(model.leftArm);
			p.render(pose, buf, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
		}
		pose.popPose();
	}
}

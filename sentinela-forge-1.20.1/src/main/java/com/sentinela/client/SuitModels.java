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

	private static ModelPart[] build(float[][] boxes, int texW, int texH, float ox, float oy, float oz) {
		List<ModelPart> parts = new ArrayList<>();
		for (float[] b : boxes) {
			// peca original + espelho (lado esquerdo do corpo)
			for (int m = 0; m < 2; m++) {
				float x = m == 0 ? b[2] + ox : -b[2] - b[5] - ox;
				ModelPart p = new ModelPart(List.of(
						new ModelPart.Cube((int) b[0], (int) b[1], x, b[3] + oy, b[4] + oz,
								b[5], b[6], b[7],
								b[8], b[9], b[10],
								false, texW, texH, java.util.Set.of())), Map.of());
				p.visible = true;
				parts.add(p);
			}
		}
		return parts.toArray(new ModelPart[0]);
	}

	public static void render(PoseStack pose, MultiBufferSource buffers, int light,
			AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model) {
		ModelPart[] arms = CACHE.computeIfAbsent("arms",
				k -> build(SuitBoxes.ARMROCKET, SuitBoxes.ARMROCKET_TEXW, SuitBoxes.ARMROCKET_TEXH, 0f, 0f, 0f));
		ModelPart[] body = CACHE.computeIfAbsent("body",
				k -> build(SuitBoxes.BULKCHEST, SuitBoxes.BULKCHEST_TEXW, SuitBoxes.BULKCHEST_TEXH, 0f, 2f, 0f));
		ModelPart[] cannons = CACHE.computeIfAbsent("cannons",
				k -> build(SuitBoxes.CANNONS, SuitBoxes.CANNONS_TEXW, SuitBoxes.CANNONS_TEXH, 0f, 3f, -1.5f));

		pose.pushPose();
		pose.scale(1.025f, 1.025f, 1.025f);
		VertexConsumer buf = buffers.getBuffer(RenderType.entityCutoutNoCull(TEX));
		for (ModelPart p : body) {
			p.copyFrom(model.body);
			p.render(pose, buf, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
		}
		for (ModelPart p : cannons) {
			p.copyFrom(model.body);
			p.render(pose, buf, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
		}
		for (ModelPart p : arms) {
			p.copyFrom(model.body);
			p.render(pose, buf, light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
		}
		pose.popPose();
	}
}

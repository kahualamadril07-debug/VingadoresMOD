package com.sentinela.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sentinela.template.TemplateHelmetItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.Set;

/**
 * Roupa do herói POR CIMA da skin do jogador (regra 4 do PLANO-PROJETO.md:
 * o capacete sobrepõe a identidade visual). A textura usa o layout de skin
 * 64x64: nas heróis de rosto livre a cabeça fica VAZIA e a cara do jogador
 * aparece por baixo; nos mascarados a máscara cobre tudo.
 */
public class HeroOutfitLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

	/** Heróis que já têm skin no mod (assets/sentinela/textures/skins/<id>.png). */
	private static final Set<String> WITH_SKIN = Set.of("sentinela", "homem_de_ferro");

	private final PlayerModel<AbstractClientPlayer> outfit;

	public HeroOutfitLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
		super(parent);
		this.outfit = new PlayerModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
		this.outfit.setAllVisible(true);
	}

	@Override
	public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
			float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
			float netHeadYaw, float headPitch) {
		ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
		if (!(helmet.getItem() instanceof TemplateHelmetItem item) || item.heroId() == null
				|| !WITH_SKIN.contains(item.heroId())) {
			return;
		}
		ResourceLocation skin = new ResourceLocation("sentinela", "textures/skins/" + item.heroId() + ".png");

		this.getParentModel().copyPropertiesTo(this.outfit);
		this.outfit.prepareMobModel(player, limbSwing, limbSwingAmount, partialTick);
		this.outfit.setupAnim(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

		pose.pushPose();
		// Levemente por cima da skin do jogador, sem z-fighting.
		pose.scale(1.025f, 1.025f, 1.025f);
		this.outfit.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(skin)),
				light, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
		if ("homem_de_ferro".equals(item.heroId())) {
			SuitModels.render(pose, buffers, light, player, this.outfit);
		}
		pose.popPose();
	}
}

package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.common.entity.EntityIronMan;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de RenderIronMan (1.7.10): biped vanilla com textura null.png e escala 0.9375.
 * NOTA (lote model/hero): o ModelBiped vanilla só desenhava a textura nula — a escala da
 * pose preserva o comportamento até o modelo de herói entrar.
 */
public class RenderIronMan extends EntityRenderer<EntityIronMan> {
   public RenderIronMan(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(EntityIronMan entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      float f1 = 0.9375F;
      poseStack.pushPose();
      poseStack.scale(f1, f1, f1);
      poseStack.popPose();
   }

   @Override
   public ResourceLocation getTextureLocation(EntityIronMan entity) {
      return TextureHelper.NULL_TEXTURE;
   }
}

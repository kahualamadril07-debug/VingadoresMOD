package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.render.arrow.ArrowRenderer;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderTrickArrow (1.7.10): orienta a flecha pela velocidade
 * (yaw-90/pitch + base 90/180), aplica o spin e despacha ao ArrowRenderer
 * do tipo. NOTA (1.21.1): o shake de impacto (field_70249_b) não tem campo
 * público equivalente e fica omitido (lote entity); o truque pt>=85
 * (flecha na entidade/aljava) é preservado fielmente.
 */
public class RenderTrickArrow extends EntityRenderer<EntityTrickArrow> {
   public RenderTrickArrow(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public ResourceLocation getTextureLocation(EntityTrickArrow entity) {
      return ArrowRenderer.TEXTURE;
   }

   @Override
   public void render(EntityTrickArrow arrow, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      ArrowRenderer arrowRenderer = ArrowRenderer.get(ArrowType.getArrowById(arrow.getArrowId()));
      boolean inEntity = partialTicks >= 85.0F;
      if (inEntity) {
         partialTicks -= 85.0F;
      } else if (arrowRenderer != null) {
         arrowRenderer.preRender(arrow, poseStack, bufferSource, packedLight, partialTicks, false);
      }

      poseStack.pushPose();
      poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(Mth.lerp(partialTicks, arrow.yRotO, arrow.getYRot()) - 90.0F)));
      poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(Mth.lerp(partialTicks, arrow.xRotO, arrow.getXRot()))));
      poseStack.mulPose(new Quaternionf().rotateZ((float)Math.PI / 2.0F));
      poseStack.mulPose(new Quaternionf().rotateY((float)Math.PI));
      poseStack.translate(0.0F, inEntity ? 0.1F : 0.5F, 0.0F);

      if (arrowRenderer != null) {
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-SHRenderHelper.interpolate(arrow.spinTime, arrow.prevSpinTime) * 32.0F)));
         arrowRenderer.render(arrow, poseStack, bufferSource, packedLight, partialTicks, false);
      }

      poseStack.popPose();

      super.render(arrow, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
   }
}

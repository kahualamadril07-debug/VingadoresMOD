package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderSpellDuplicate (1.7.10): desenha o dono espelhado na
 * posição da duplicata, girado pela rotação espelhada.
 * NOTA (1.21.1): o colorMask do hurtTime (field_70725_aQ) e os ajustes de
 * playerViewY/outline do RenderManager 1.7 não têm equivalente no pipeline
 * atual (o dispatcher renderiza o dono normalmente) — omitidos.
 */
public class RenderSpellDuplicate extends EntityRenderer<EntitySpellDuplicate> {
   public RenderSpellDuplicate(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(EntitySpellDuplicate entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      LivingEntity owner = entity.getOwner();
      if (owner != null) {
         float f2 = entity.getMirroredRotation(partialTicks);
         poseStack.pushPose();
         poseStack.translate(0.0, owner.getEyeHeight(), 0.0);
         poseStack.mulPose(new Quaternionf().rotateY(f2 * Mth.DEG_TO_RAD));
         Minecraft.getInstance().getEntityRenderDispatcher().render(owner, 0.0, 0.0, 0.0, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
         poseStack.popPose();
      }
   }

   @Override
   public ResourceLocation getTextureLocation(EntitySpellDuplicate entity) {
      return null;
   }
}

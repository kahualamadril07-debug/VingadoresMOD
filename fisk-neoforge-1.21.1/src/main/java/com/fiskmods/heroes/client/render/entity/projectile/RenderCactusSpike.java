package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.client.model.ModelSpike;
import com.fiskmods.heroes.common.entity.projectile.EntityCactusSpike;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderCactusSpike (1.7.10): espinho orientado por yaw/pitch
 * interpolados (menos 90 graus cada), -0.1 de altura e escala 0.4.
 *
 * <p>NOTA (1.21.1): as coordenadas relativas x/y/z do RenderManager 1.7 sao
 * aplicadas pelo dispatcher antes do render; resta apenas o +height/2.
 * O blend normal (770, 771) original vira entityCutoutNoCull.</p>
 */
public class RenderCactusSpike extends EntityRenderer<EntityCactusSpike> {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/blocks/cactus_spike.png");
   private final ModelSpike spike = new ModelSpike(0.085F, 0.8F, 0.125F);

   public RenderCactusSpike(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(EntityCactusSpike entity, float entityYaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int packedLight) {
      pose.pushPose();
      pose.translate(0.0, entity.getBbHeight() / 2.0F, 0.0);
      pose.mulPose(new Quaternionf().rotateY((SHRenderHelper.interpolate(entity.getYRot(), entity.yRotO) - 90.0F) * (float) (Math.PI / 180.0)));
      pose.mulPose(new Quaternionf().rotateZ((SHRenderHelper.interpolate(entity.getXRot(), entity.xRotO) - 90.0F) * (float) (Math.PI / 180.0)));
      pose.translate(0.0F, -0.1F, 0.0F);
      this.spike.render(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), 0.4F);
      pose.popPose();
   }

   @Override
   public ResourceLocation getTextureLocation(EntityCactusSpike entity) {
      return TEXTURE;
   }
}

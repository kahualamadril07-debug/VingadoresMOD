package com.fiskmods.heroes.client.render.entity.effect;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** Port fiel de RenderInvisible (1.7.10): renderer vazio (entidade sem modelo visível). */
public class RenderInvisible<T extends Entity> extends EntityRenderer<T> {
   public RenderInvisible(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
   }

   @Override
   public ResourceLocation getTextureLocation(T entity) {
      return null;
   }
}

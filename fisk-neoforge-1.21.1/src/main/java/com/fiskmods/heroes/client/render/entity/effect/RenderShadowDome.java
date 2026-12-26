package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.client.model.ModelSphere;
import com.fiskmods.heroes.common.entity.effect.EntityShadowDome;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de RenderShadowDome (1.7.10): esfera rotativa (chain texture).
 * NOTA (1.21.1): a prop RenderPropShadowDome (textura/shape do hero) entra
 * no lote render/hero; a textura vem do DW sincronizado da entidade
 * (default fiel shadow_dome.png). A matriz de textura do GL vira offset/
 * escala de UV (scale(-1,0.5,-1) + translate(f1, 1-castTimer)).
 */
public class RenderShadowDome extends EntityRenderer<EntityShadowDome> {
   private static final Map<Integer, ModelSphere> SPHERE_CACHE = new HashMap<>();
   private static final short[] SHAPE = {36, 18};

   public RenderShadowDome(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public ResourceLocation getTextureLocation(EntityShadowDome entity) {
      return entity.getTexture();
   }

   @Override
   public boolean shouldRender(EntityShadowDome entity, Frustum frustum, double cameraX, double cameraY, double cameraZ) {
      return true;
   }

   @Override
   public void render(EntityShadowDome entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      float radius = entity.getRadius();
      float f = entity.getCastTimer();

      if (f > 0.0F) {
         Integer key = Objects.hash(radius, SHAPE[0], SHAPE[1]);
         ModelSphere sphere = SPHERE_CACHE.get(key);
         if (sphere == null) {
            SPHERE_CACHE.put(key, sphere = new ModelSphere(radius, SHAPE[0], SHAPE[1]));
         }

         poseStack.pushPose();
         poseStack.translate(0.0, entity.getBbHeight() * 0.5, 0.0);
         float f1 = (entity.tickCount + partialTicks) / 200.0F % 1.0F;
         float f2 = entity.getCastTimer(partialTicks);

         VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucent(entity.getTexture()));
         sphere.render(poseStack, consumer, 1.0F, -f1, 0.5F * (1.0F - f2), -1.0F, 0.5F);
         poseStack.popPose();
      }

      super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
   }
}

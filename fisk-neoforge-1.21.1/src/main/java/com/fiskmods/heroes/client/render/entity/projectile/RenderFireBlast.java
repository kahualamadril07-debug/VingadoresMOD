package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.common.entity.projectile.EntityFireBlast;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderFireBlast (1.7.10): bola de fogo (10 cruzes rotativas
 * com as texturas de fogo do atlas de blocos).
 * NOTA (1.21.1): getTextureLocation do original era null; o atlas de blocos
 * (fire_0/fire_1) cumpre o papel do TextureMap imediato.
 */
public class RenderFireBlast extends EntityRenderer<EntityFireBlast> {
   public RenderFireBlast(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public ResourceLocation getTextureLocation(EntityFireBlast entity) {
      return TextureAtlas.LOCATION_BLOCKS;
   }

   @Override
   public void render(EntityFireBlast entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(Mth.lerp(partialTicks, entity.yRotO, entity.getYRot()) - 90.0F)));
      poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(Mth.lerp(partialTicks, entity.xRotO, entity.getXRot()))));
      render(poseStack, bufferSource, 0.25F, entity.tickCount + partialTicks);
      poseStack.popPose();

      super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
   }

   public static void render(PoseStack poseStack, MultiBufferSource bufferSource, float scale, float ticks) {
      java.util.function.Function<ResourceLocation, TextureAtlasSprite> sprites = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
      TextureAtlasSprite layer0 = sprites.apply(ResourceLocation.fromNamespaceAndPath("minecraft", "block/fire_0"));
      TextureAtlasSprite layer1 = sprites.apply(ResourceLocation.fromNamespaceAndPath("minecraft", "block/fire_1"));
      VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TextureAtlas.LOCATION_BLOCKS));

      for (int i = 0; i < 10; i++) {
         float f = ticks * 2.0F + i * 10000;
         poseStack.pushPose();
         float rad = (float)Math.toRadians(f);
         poseStack.mulPose(new Quaternionf().rotateX(rad));
         poseStack.mulPose(new Quaternionf().rotateY(rad));
         poseStack.mulPose(new Quaternionf().rotateZ(rad));
         renderFire(poseStack, consumer, layer0, layer1, scale, 1.0F);
         poseStack.popPose();
      }
   }

   // fiel: SHRenderHooks.renderFire(IIcon, IIcon, scale, scaleY) — 8 quads
   // com rotX180+escala aplicados ao conjunto (draw retardado do original)
   private static void renderFire(PoseStack poseStack, VertexConsumer consumer, TextureAtlasSprite layer0, TextureAtlasSprite layer1, float scale, float scaleY) {
      poseStack.pushPose();
      poseStack.mulPose(new Quaternionf().rotateX((float)Math.PI));
      poseStack.scale(scale, scale, scale);

      float x = -0.5F;
      float y = 0.0F;
      float z = -0.5F;
      float d0 = layer0.getU0();
      float d1 = layer0.getV1();
      float d2 = layer0.getU1();
      float d3 = layer0.getV0();
      double d4 = x + 0.5 + 0.2;
      double d5 = x + 0.5 - 0.2;
      double d6 = z + 0.5 + 0.2;
      double d7 = z + 0.5 - 0.2;
      double d8 = x + 0.5 - 0.3;
      double d9 = x + 0.5 + 0.3;
      double d10 = z + 0.5 - 0.3;
      double d11 = z + 0.5 + 0.3;
      v(consumer, poseStack, d8, y + scaleY, z + 1.0F, d2, d1);
      v(consumer, poseStack, d4, y, z + 1.0F, d2, d3);
      v(consumer, poseStack, d4, y, z, d0, d3);
      v(consumer, poseStack, d8, y + scaleY, z, d0, d1);
      v(consumer, poseStack, d9, y + scaleY, z, d2, d1);
      v(consumer, poseStack, d5, y, z, d2, d3);
      v(consumer, poseStack, d5, y, z + 1.0F, d0, d3);
      v(consumer, poseStack, d9, y + scaleY, z + 1.0F, d0, d1);
      d0 = layer1.getU0();
      d1 = layer1.getV1();
      d2 = layer1.getU1();
      d3 = layer1.getV0();
      v(consumer, poseStack, x + 1.0F, y + scaleY, d11, d2, d1);
      v(consumer, poseStack, x + 1.0F, y, d7, d2, d3);
      v(consumer, poseStack, x, y, d7, d0, d3);
      v(consumer, poseStack, x, y + scaleY, d11, d0, d1);
      v(consumer, poseStack, x, y + scaleY, d10, d2, d1);
      v(consumer, poseStack, x, y, d6, d2, d3);
      v(consumer, poseStack, x + 1.0F, y, d6, d0, d3);
      v(consumer, poseStack, x + 1.0F, y + scaleY, d10, d0, d1);
      d4 = x + 0.5 - 0.5;
      d5 = x + 0.5 + 0.5;
      d6 = z + 0.5 - 0.5;
      d7 = z + 0.5 + 0.5;
      d8 = x + 0.5 - 0.4;
      d9 = x + 0.5 + 0.4;
      d10 = z + 0.5 - 0.4;
      d11 = z + 0.5 + 0.4;
      v(consumer, poseStack, d8, y + scaleY, z, d0, d1);
      v(consumer, poseStack, d4, y, z, d0, d3);
      v(consumer, poseStack, d4, y, z + 1.0F, d2, d3);
      v(consumer, poseStack, d8, y + scaleY, z + 1.0F, d2, d1);
      v(consumer, poseStack, d9, y + scaleY, z + 1.0F, d0, d1);
      v(consumer, poseStack, d5, y, z + 1.0F, d0, d3);
      v(consumer, poseStack, d5, y, z, d2, d3);
      v(consumer, poseStack, d9, y + scaleY, z, d2, d1);
      d0 = layer0.getU0();
      d1 = layer0.getV1();
      d2 = layer0.getU1();
      d3 = layer0.getV0();
      v(consumer, poseStack, x, y + scaleY, d11, d0, d1);
      v(consumer, poseStack, x, y, d7, d0, d3);
      v(consumer, poseStack, x + 1.0F, y, d7, d2, d3);
      v(consumer, poseStack, x + 1.0F, y + scaleY, d11, d2, d1);
      v(consumer, poseStack, x, y + scaleY, d10, d0, d1);
      v(consumer, poseStack, x, y, d6, d0, d3);
      v(consumer, poseStack, x + 1.0F, y, d6, d2, d3);
      v(consumer, poseStack, x + 1.0F, y + scaleY, d10, d2, d1);

      poseStack.popPose();
   }

   private static void v(VertexConsumer consumer, PoseStack poseStack, double x, double y, double z, float u, float v) {
      consumer.addVertex(poseStack.last().pose(), (float)x, (float)y, (float)z)
         .setColor(255, 255, 255, 255)
         .setUv(u, v)
         .setLight(15728880);
   }
}

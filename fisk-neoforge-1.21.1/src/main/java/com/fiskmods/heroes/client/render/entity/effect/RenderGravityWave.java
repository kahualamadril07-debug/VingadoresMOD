package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.common.entity.effect.EntityGravityWave;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderGravityWave (1.7.10): anéis da onda gravitacional.
 * NOTA (1.21.1): o setupRenderLightning do original (blend aditivo + sem
 * depthMask/cull) vira chamadas do RenderSystem em volta do BufferBuilder.
 * A cor do prop RenderPropGravityManip entra com o lote render/hero (default fiel).
 */
public class RenderGravityWave extends EntityRenderer<EntityGravityWave> {
   private static final Vec3 DEFAULT_COLOR = SHRenderHelper.getColorFromHex(3334399);

   public RenderGravityWave(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(EntityGravityWave entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      poseStack.pushPose();
      poseStack.translate(0.0, entity.getBbHeight() / 2.0F, 0.0);
      if (entity.sideHit == 2 || entity.sideHit == 3) {
         poseStack.mulPose(new Quaternionf().rotateX((float)Math.PI / 2.0F));
      } else if (entity.sideHit > 3) {
         poseStack.mulPose(new Quaternionf().rotateZ((float)Math.PI / 2.0F));
      }

      // NOTA: AbstractRenderPropColor.get(RenderPropGravityManip) — lote render/hero
      Vec3 color = DEFAULT_COLOR;
      float progress = Math.min((entity.tickCount + partialTicks) / 16.0F, 1.0F);
      float alpha = (1.0F - progress) / 2.0F;
      float r1 = entity.radius / 2.0F * progress;
      float r0 = r1 / 1.5F;
      float angleIncr = 10.0F;
      Vec3 prevV1 = new Vec3(0.0, 0.0, r1);
      Vec3 prevV0 = new Vec3(0.0, 0.0, r0);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);

      for (int i = 0; i <= 360.0F / angleIncr; i++) {
         float f = i * angleIncr;
         Vec3 v1 = rotateAroundY(new Vec3(0.0, 0.0, r1), -f * (float)Math.PI / 180.0F);
         Vec3 v0 = rotateAroundY(new Vec3(0.0, 0.0, r0), -f * (float)Math.PI / 180.0F);
         buffer.addVertex(poseStack.last().pose(), (float)prevV1.x, 0.0F, (float)prevV1.z).setColor((float)color.x, (float)color.y, (float)color.z, alpha);
         buffer.addVertex(poseStack.last().pose(), (float)v1.x, 0.0F, (float)v1.z).setColor((float)color.x, (float)color.y, (float)color.z, alpha);
         buffer.addVertex(poseStack.last().pose(), (float)v0.x, 0.0F, (float)v0.z).setColor((float)color.x, (float)color.y, (float)color.z, 0.0F);
         buffer.addVertex(poseStack.last().pose(), (float)prevV0.x, 0.0F, (float)prevV0.z).setColor((float)color.x, (float)color.y, (float)color.z, 0.0F);
         prevV1 = Vectors.copy(v1);
         prevV0 = Vectors.copy(v0);
      }

      // fiel: setupRenderLightning/finishRenderLightning (estado GL do original)
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(org.lwjgl.opengl.GL11.GL_SRC_ALPHA, org.lwjgl.opengl.GL_ONE);
      RenderSystem.depthMask(false);
      RenderSystem.disableCull();
      BufferUploader.drawWithShader(buffer.build());
      RenderSystem.depthMask(true);
      RenderSystem.defaultBlendFunc();
      RenderSystem.enableCull();
      poseStack.popPose();
   }

   // fiel: Vec3.rotateAroundY do 1.7.10 (fórmula literal)
   private static Vec3 rotateAroundY(Vec3 v, double angle) {
      double d1 = Math.cos(angle);
      double d2 = Math.sin(angle);
      double d3 = v.x * d1 + v.z * d2;
      double d4 = v.z * d1 - v.x * d2;
      return new Vec3(d4, v.y, d3);
   }

   @Override
   public ResourceLocation getTextureLocation(EntityGravityWave entity) {
      return null;
   }
}

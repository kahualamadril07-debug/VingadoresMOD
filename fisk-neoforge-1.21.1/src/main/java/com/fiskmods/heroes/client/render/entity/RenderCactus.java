package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.common.entity.EntityCactus;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de RenderCactus (1.7.10): pilha de blocos de cacto (getCactusSize)
 * com rotacao de corpo/cabeca proprias, inclinacao de caminhada do
 * rotateCorpse, translacao +0.5, fantasma translucido quando invisivel e
 * sombrero em invocacoes de doadores.
 *
 * <p>NOTA (1.21.1): o model dummy vazio existe apenas para satisfazer o
 * LivingEntityRenderer — o corpo sao os blocos via renderSingleBlock (o
 * RenderBlocks 1.7). A rotacao de morte/dormir do rotateCorpse vanilla vem
 * do setupRotations (que tambem inclui bobbing/nado, extras da versao).
 * O campo field_147844_c do RenderManager (alternado no passe fantasma) nao
 * tem equivalente direto e foi omitido; o alpha 0.15 fantasma e aplicado via
 * consumidor com alpha escalado sobre entityTranslucent. O evento
 * RenderLivingEvent nao tem equivalente direto e foi omitido. As
 * coordenadas relativas de func_77039_a ja sao aplicadas pelo dispatcher;
 * resta o +0.5 fiel.</p>
 *
 * <p>NOTA (lote shape/JsonModel): o sombrero (SHResourceHandler.getSombreroModel,
 * TblModelBase via JsonModel) ainda nao foi portado — a guarda != null do
 * original e mantida por omissao.</p>
 */
public class RenderCactus extends LivingEntityRenderer<EntityCactus, EntityModel<EntityCactus>> {
   private static final ResourceLocation TEXTURES = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/heroes/senor_cactus_sombrero.png");

   public RenderCactus(EntityRendererProvider.Context context) {
      super(context, emptyModel(), 0.0F);
   }

   private static EntityModel<EntityCactus> emptyModel() {
      return new EntityModel<EntityCactus>(RenderType::entityCutoutNoCull) {
         @Override
         public void setupAnim(EntityCactus entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
         }

         @Override
         public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
         }
      };
   }

   @Override
   public void render(EntityCactus entity, float entityYaw, float partialTicks, PoseStack pose, MultiBufferSource buffers, int packedLight) {
      try {
         float f2 = interpolateRotation(entity.yBodyRotO, entity.yBodyRot, partialTicks);
         float f3 = interpolateRotation(entity.yHeadRotO, entity.yHeadRot, partialTicks);
         if (entity.isPassenger() && entity.getVehicle() instanceof LivingEntity vehicle) {
            f2 = interpolateRotation(vehicle.yBodyRotO, vehicle.yBodyRot, partialTicks);
            float f4 = Mth.wrapDegrees(f3 - f2);
            if (f4 < -85.0F) {
               f4 = -85.0F;
            }

            if (f4 >= 85.0F) {
               f4 = 85.0F;
            }

            f2 = f3 - f4;
            if (f4 * f4 > 2500.0F) {
               f2 += f4 * 0.2F;
            }
         }

         pose.pushPose();
         pose.translate(0.0, 0.5, 0.0);
         float ageInTicks = entity.tickCount + partialTicks;
         this.setupRotations(entity, pose, ageInTicks, f2, partialTicks, 1.0F);
         this.rotateTilt(entity, pose, partialTicks);
         if (!entity.isInvisible()) {
            this.renderModel(entity, pose, buffers, packedLight);
         } else if (!entity.isInvisibleTo(Minecraft.getInstance().player)) {
            this.renderModelGhost(entity, pose, buffers, packedLight);
         } else {
            pose.translate(0.0F, entity.getCactusSize(), 0.0F);
         }

         if (entity.isDonatorSummoned()) {
            // NOTA (lote shape/JsonModel): sombrero adiado (ver javadoc)
         }
         pose.popPose();
      } catch (Exception e) {
         e.printStackTrace();
      }
   }

   /** Fiel: renderModel — um bloco de cacto por segmento, subindo 1 por vez. */
   private void renderModel(EntityCactus entity, PoseStack pose, MultiBufferSource buffers, int packedLight) {
      BlockState state = Blocks.CACTUS.defaultBlockState();
      for (int i = 0; i < entity.getCactusSize(); i++) {
         Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, buffers, packedLight, OverlayTexture.NO_OVERLAY);
         pose.translate(0.0F, 1.0F, 0.0F);
      }
   }

   /** Fiel: passe fantasma (glColor alpha 0.15 + depthMask false do original). */
   private void renderModelGhost(EntityCactus entity, PoseStack pose, MultiBufferSource buffers, int packedLight) {
      MultiBufferSource ghost = new MultiBufferSource() {
         @Override
         public VertexConsumer getBuffer(RenderType type) {
            return new AlphaConsumer(buffers.getBuffer(RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS)), 0.15F);
         }
      };
      BlockState state = Blocks.CACTUS.defaultBlockState();
      for (int i = 0; i < entity.getCactusSize(); i++) {
         Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, ghost, packedLight, OverlayTexture.NO_OVERLAY);
         pose.translate(0.0F, 1.0F, 0.0F);
      }
   }

   /** Fiel: tilt extra do rotateCorpse customizado (balanco de caminhada). */
   private void rotateTilt(EntityCactus entity, PoseStack pose, float partialTicks) {
      if (entity.walkAnimation.speed() >= 0.01F) {
         float f3 = 13.0F;
         float f4 = entity.walkAnimation.position() - entity.walkAnimation.speed() * (1.0F - partialTicks) + 6.0F;
         float f5 = (Math.abs(f4 % f3 - f3 * 0.5F) - f3 * 0.25F) / (f3 * 0.25F);
         BuiltinItemRenderer.rotateDeg(pose, 6.5F * f5, 0.0F, 0.0F, 1.0F);
      }
   }

   private static float interpolateRotation(float prev, float curr, float partialTicks) {
      float f3 = curr - prev;

      while (f3 < -180.0F) {
         f3 += 360.0F;
      }

      while (f3 >= 180.0F) {
         f3 -= 360.0F;
      }

      return prev + partialTicks * f3;
   }

   @Override
   public ResourceLocation getTextureLocation(EntityCactus entity) {
      return TextureAtlas.LOCATION_BLOCKS;
   }

   /** Consumidor que escala o alpha (equivalente ao glColor4f do passe fantasma). */
   private static class AlphaConsumer implements VertexConsumer {
      private final VertexConsumer delegate;
      private final float alpha;

      AlphaConsumer(VertexConsumer delegate, float alpha) {
         this.delegate = delegate;
         this.alpha = alpha;
      }

      @Override
      public VertexConsumer addVertex(float x, float y, float z) {
         this.delegate.addVertex(x, y, z);
         return this;
      }

      @Override
      public VertexConsumer setColor(int red, int green, int blue, int alpha) {
         this.delegate.setColor(red, green, blue, (int)(alpha * this.alpha));
         return this;
      }

      @Override
      public VertexConsumer setColor(float red, float green, float blue, float alpha) {
         this.delegate.setColor(red, green, blue, alpha * this.alpha);
         return this;
      }

      @Override
      public VertexConsumer setUv(float u, float v) {
         this.delegate.setUv(u, v);
         return this;
      }

      @Override
      public VertexConsumer setUv1(int u, int v) {
         this.delegate.setUv1(u, v);
         return this;
      }

      @Override
      public VertexConsumer setUv2(int u, int v) {
         this.delegate.setUv2(u, v);
         return this;
      }

      @Override
      public VertexConsumer setNormal(float x, float y, float z) {
         this.delegate.setNormal(x, y, z);
         return this;
      }
   }
}

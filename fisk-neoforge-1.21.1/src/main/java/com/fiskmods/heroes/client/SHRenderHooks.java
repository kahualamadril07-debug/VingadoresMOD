package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrailFlicker;
import com.fiskmods.heroes.client.render.Lightning;
import com.fiskmods.heroes.client.render.LightningData;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.EntityType;
import com.fiskmods.heroes.common.RandFunc;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.mojang.math.Axis;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Quaternionf;

/**
 * Port fiel de SHRenderHooks (1.7.10) — métodos de raio usados nesta fase;
 * o restante (fire/itens/blocos em GL imediato) entra com os lotes render/item.
 * Adjudicação dos helpers GL 1.7 sem equivalente direto 1.21.1: draws de GUI
 * (drawTexturedModalRect/drawUntexturedRect/drawLoadingSquares/
 * drawOutlinedIcon/drawOutlinedString/drawDropshadowIcon) — lote GUI via GuiGraphics;
 * renderBlock/renderBlockAllFaces
 * (RenderBlocks removido) — modelos/baked 1.21.1; renderItemAllPasses/
 * renderItemInFirstPerson/renderItemIntoGUI (ItemRenderer removido) — pipeline
 * de item do port (BuiltinItemRenderer); renderEnchanted — glint por RenderType
 * nos chamadores; renderMuzzleFlash já portado em MuzzleFlash.
 * NOTA (1.21.1): os métodos ganham o PoseStack explícito (o original usava o
 * modelview global); o modo de linhas antigo (glLineWidth) desenha linhas de
 * 1px (sem equivalente de largura no pipeline).
 */
public class SHRenderHooks {
   // fiel: SHHelper.createLightning/branchLightning originais (único chamador é
   // doLightningAura; Lightning é classe de cliente, então moram aqui)
   private static Lightning createLightning(Vec3 color, long seed, float length, float scale) {
      Random rand = new Random();
      if (seed != 0L) {
         rand.setSeed(seed);
      }

      Lightning lightning = new Lightning(rand.nextFloat() * length, scale, color)
         .setRotation(rand.nextFloat() * 360.0F, rand.nextFloat() * 360.0F, rand.nextFloat() * 360.0F);
      branchLightning(lightning, rand, length, scale, 0);
      return lightning;
   }

   private static void branchLightning(Lightning parent, Random rand, float length, float scale, int branch) {
      Lightning lightning = new Lightning(rand.nextFloat() * length, scale)
         .setRotation(rand.nextFloat() * rand.nextFloat() * 90.0F, rand.nextFloat() * rand.nextFloat() * 90.0F, rand.nextFloat() * rand.nextFloat() * 90.0F);
      parent.addChild(lightning);
      if (branch < 10 && rand.nextDouble() < 1.0 - branch * 0.1) {
         branchLightning(lightning, rand, length, scale, ++branch);
      }

      if (rand.nextDouble() < 0.1) {
         branchLightning(parent, rand, length, scale, 7);
      }
   }

   public static void doLightningAura(LivingEntity entity, Vec3 color, int density, float spread, float length) {
      float scale = Vars.SCALE.interpolate(entity);

      for (int i = 0; i < density; i++) {
         double d0 = entity.getRandom().nextFloat() * 2.0F - 1.0F;
         double d1 = entity.getRandom().nextFloat() * 2.0F - 1.0F;
         double d2 = entity.getRandom().nextFloat() * 2.0F - 1.0F;
         if (d0 * d0 + d1 * d1 + d2 * d2 >= 1.0) {
            double d3 = d0 * entity.getBbWidth() / 4.0 * spread;
            double d4 = (d1 * spread * scale + entity.getBbHeight()) / 2.0;
            double d5 = d2 * entity.getBbWidth() / 4.0 * spread;
            Lightning lightning = createLightning(color, 0L, length * scale, scale);
            TrailHandler.getLightningData(entity).add(new LightningData(lightning, d3, d4, d5));
         }
      }
   }

   public static void doLightningAura(LivingEntity entity, JsonTrail trail) {
      if (trail.flicker != null) {
         JsonTrailFlicker f = trail.flicker.get();
         doLightningAura(entity, trail.flicker.getVecColor(entity), f.getDensity(), f.getSpread(), f.getLength());
      }
   }

   public static void renderLightning(PoseStack poseStack, Lightning lightning, float opacity) {
      if (lightning.rotateAngleZ != 0.0F) {
         poseStack.mulPose(new Quaternionf().rotateZ(lightning.rotateAngleZ * Mth.DEG_TO_RAD));
      }

      if (lightning.rotateAngleY != 0.0F) {
         poseStack.mulPose(new Quaternionf().rotateY(lightning.rotateAngleY * Mth.DEG_TO_RAD));
      }

      if (lightning.rotateAngleX != 0.0F) {
         poseStack.mulPose(new Quaternionf().rotateX(lightning.rotateAngleX * Mth.DEG_TO_RAD));
      }

      drawLightningLine(
         poseStack,
         new Vec3(0.0, 0.0, 0.0),
         new Vec3(0.0, lightning.length, 0.0),
         5.0F,
         1.0F,
         lightning.lightningColor,
         lightning.scale,
         opacity,
         opacity
      );
      poseStack.translate(0.0, lightning.length, 0.0);

      for (Lightning lightning1 : lightning.children) {
         poseStack.pushPose();
         renderLightning(poseStack, lightning1, opacity);
         poseStack.popPose();
      }
   }

   // NOTA (1.21.1): overload sem PoseStack do original — os chamadores do port
   // usam a versão com PoseStack (modelview global não existe mais)
   public static void drawLightningLine(Vec3 start, Vec3 end, float lineWidth, float innerLineWidth, Vec3 color, float scale, float alphaStart, float alphaEnd) {
      drawLightningLine(new PoseStack(), start, end, lineWidth, innerLineWidth, color, scale, alphaStart, alphaEnd, false);
   }

   public static void drawLightningLine(PoseStack poseStack, Vec3 start, Vec3 end, float lineWidth, float innerLineWidth, Vec3 color, float scale, float alphaStart, float alphaEnd) {
      drawLightningLine(poseStack, start, end, lineWidth, innerLineWidth, color, scale, alphaStart, alphaEnd, false);
   }

   public static void drawLightningLine(
      PoseStack poseStack, Vec3 start, Vec3 end, float lineWidth, float innerLineWidth, Vec3 color, float scale, float alphaStart, float alphaEnd, boolean ignoreOld
   ) {
      if (start != null && end != null) {
         if (SHClientConfig.oldLightning.test() && !ignoreOld) {
            if (lineWidth > 0.0F) {
               BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
               buffer.addVertex(poseStack.last().pose(), (float)start.x, (float)start.y, (float)start.z).setColor((float)color.x, (float)color.y, (float)color.z, alphaStart);
               buffer.addVertex(poseStack.last().pose(), (float)end.x, (float)end.y, (float)end.z).setColor((float)color.x, (float)color.y, (float)color.z, alphaEnd);
               BufferUploader.drawWithShader(buffer.build());
            }

            if (innerLineWidth > 0.0F) {
               BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
               buffer.addVertex(poseStack.last().pose(), (float)start.x, (float)start.y, (float)start.z).setColor(1.0F, 1.0F, 1.0F, Math.max(alphaStart - 0.2F, 0.0F));
               buffer.addVertex(poseStack.last().pose(), (float)end.x, (float)end.y, (float)end.z).setColor(1.0F, 1.0F, 1.0F, Math.max(alphaEnd - 0.2F, 0.0F));
               BufferUploader.drawWithShader(buffer.build());
            }
         } else {
            float[] afloat = new float[]{(float)color.x, (float)color.y, (float)color.z};
            double length = start.distanceTo(end);
            int ao = Minecraft.getInstance().options.graphicsMode().get().ordinal();
            int layers = 6 + ao * 3;
            poseStack.pushPose();
            poseStack.translate(start.x, start.y, start.z);
            faceVec(poseStack, start, end);

            for (int layer = 0; layer <= layers; layer++) {
               double size = (innerLineWidth * 0.6 + (layer < layers ? lineWidth * layer * layer * (0.125 / layers) : 0.0)) * scale;
               double width = size / 48.0;
               float opacityStart;
               float opacityEnd;
               if (layer < layers) {
                  RenderSystem.depthMask(false);
                  opacityStart = alphaStart * 0.5F / layers;
                  opacityEnd = alphaEnd * 0.5F / layers;
               } else {
                  RenderSystem.depthMask(true);
                  opacityStart = Math.max(alphaStart - 0.2F, 0.0F);
                  opacityEnd = Math.max(alphaEnd - 0.2F, 0.0F);
                  afloat = new float[]{1.0F, 1.0F, 1.0F};
               }

               BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
               v(buffer, poseStack, afloat, opacityEnd, width, width, length);
               v(buffer, poseStack, afloat, opacityStart, width, width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, -width, width, 0.0);
               v(buffer, poseStack, afloat, opacityEnd, -width, width, length);
               v(buffer, poseStack, afloat, opacityStart, -width, -width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, width, -width, 0.0);
               v(buffer, poseStack, afloat, opacityEnd, width, -width, length);
               v(buffer, poseStack, afloat, opacityEnd, -width, -width, length);
               v(buffer, poseStack, afloat, opacityStart, -width, width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, -width, -width, 0.0);
               v(buffer, poseStack, afloat, opacityEnd, -width, -width, length);
               v(buffer, poseStack, afloat, opacityEnd, -width, width, length);
               v(buffer, poseStack, afloat, opacityStart, width, -width, length);
               v(buffer, poseStack, afloat, opacityStart, width, -width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, width, width, 0.0);
               v(buffer, poseStack, afloat, opacityEnd, width, width, length);
               v(buffer, poseStack, afloat, opacityEnd, width, -width, length);
               v(buffer, poseStack, afloat, opacityEnd, width, width, length);
               v(buffer, poseStack, afloat, opacityStart, -width, width, length);
               v(buffer, poseStack, afloat, opacityStart, -width, -width, length);
               v(buffer, poseStack, afloat, opacityStart, -width, width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, width, width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, width, -width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, -width, -width, 0.0);
               BufferUploader.drawWithShader(buffer.build());
            }

            poseStack.popPose();
         }
      }
   }

   private static void v(BufferBuilder buffer, PoseStack poseStack, float[] color, float alpha, double x, double y, double z) {
      buffer.addVertex(poseStack.last().pose(), (float)x, (float)y, (float)z).setColor(color[0], color[1], color[2], alpha);
   }

   // fiel: SHRenderHelper.faceVec(src, dst) original (yaw/pitch por atan2)
   private static void faceVec(PoseStack poseStack, Vec3 src, Vec3 dst) {
      double x = dst.x - src.x;
      double y = dst.y - src.y;
      double z = dst.z - src.z;
      double diff = Math.sqrt(x * x + z * z);
      float yaw = (float)(Math.atan2(z, x) * 180.0 / Math.PI) - 90.0F;
      float pitch = (float)(-(Math.atan2(y, diff) * 180.0 / Math.PI));
      poseStack.mulPose(new Quaternionf().rotateY(-yaw * Mth.DEG_TO_RAD));
      poseStack.mulPose(new Quaternionf().rotateX(pitch * Mth.DEG_TO_RAD));
   }

   // fiel: renderEnergyStatic original — arco de energia entre src/dst (segmentos com jitter via RandFunc)
   // NOTA (1.21.1): GL11 push/translate/rotate viram pushPose/translate/mulPose (Axis.XP 90°);
   // faceVec(dst, src) do original = faceVec(pose, src, dst) do port (mesmo delta).
   public static void renderEnergyStatic(
      PoseStack poseStack, RandFunc rand, Vec3 src, Vec3 dst, float width, float innerWidth, double intensity, int segments, Vec3 color, float alpha, float bounds
   ) {
      bounds /= 16.0F;
      poseStack.pushPose();
      poseStack.translate(-src.x, -src.y, -src.z);
      SHRenderHelper.faceVec(poseStack, src, dst);
      poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
      double length = src.distanceTo(dst);
      Vec3 prev = Vec3.ZERO;

      for (int i = 0; i < segments; i++) {
         float f = (float)i / segments;
         Vec3 point = new Vec3(0.0, (i + 1) * length / segments, 0.0);
         if (i < segments - 1) {
            float angle = (float)Math.toRadians(90.0 * intensity) * (1.0F - f);
            point = Vectors.rotateAroundX(point, rand.next() * angle);
            point = Vectors.rotateAroundY(point, rand.next() * angle);
            point = Vectors.rotateAroundZ(point, rand.next() * angle);
         } else {
            point = new Vec3(0.0, length, 0.0);
         }

         point = new Vec3(
            Mth.clamp(point.x, -bounds, bounds),
            Mth.clamp(point.y, 0.0, length),
            Mth.clamp(point.z, -bounds, bounds)
         );
         drawLightningLine(poseStack, prev, point, width, innerWidth, color, 1.0F, alpha, alpha, true);
         prev = point;
      }

      poseStack.popPose();
   }

   // fiel: SHRenderHooks.renderFire(scale, scaleY) do original — icones de
   // fogo do atlas de blocos (Blocks fire_0/fire_1 no 1.21.1)
   public static void renderFire(PoseStack poseStack, VertexConsumer consumer, float scale, float scaleY) {
      java.util.function.Function<ResourceLocation, TextureAtlasSprite> sprites = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS);
      TextureAtlasSprite layer0 = sprites.apply(ResourceLocation.fromNamespaceAndPath("minecraft", "block/fire_0"));
      TextureAtlasSprite layer1 = sprites.apply(ResourceLocation.fromNamespaceAndPath("minecraft", "block/fire_1"));
      renderFire(poseStack, consumer, layer0, layer1, scale, scaleY);
   }

   // fiel: SHRenderHooks.renderFire(IIcon, IIcon, scale, scaleY) do original —
   // geometria identica a do RenderFireBlast do port (8 quads, rotX180+escala)
   public static void renderFire(PoseStack poseStack, VertexConsumer consumer, TextureAtlasSprite layer0, TextureAtlasSprite layer1, float scale, float scaleY) {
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
      fireV(consumer, poseStack, d8, y + scaleY, z + 1.0F, d2, d1);
      fireV(consumer, poseStack, d4, y, z + 1.0F, d2, d3);
      fireV(consumer, poseStack, d4, y, z, d0, d3);
      fireV(consumer, poseStack, d8, y + scaleY, z, d0, d1);
      fireV(consumer, poseStack, d9, y + scaleY, z, d2, d1);
      fireV(consumer, poseStack, d5, y, z, d2, d3);
      fireV(consumer, poseStack, d5, y, z + 1.0F, d0, d3);
      fireV(consumer, poseStack, d9, y + scaleY, z + 1.0F, d0, d1);
      d0 = layer1.getU0();
      d1 = layer1.getV1();
      d2 = layer1.getU1();
      d3 = layer1.getV0();
      fireV(consumer, poseStack, x + 1.0F, y + scaleY, d11, d2, d1);
      fireV(consumer, poseStack, x + 1.0F, y, d7, d2, d3);
      fireV(consumer, poseStack, x, y, d7, d0, d3);
      fireV(consumer, poseStack, x, y + scaleY, d11, d0, d1);
      fireV(consumer, poseStack, x, y + scaleY, d10, d2, d1);
      fireV(consumer, poseStack, x, y, d6, d2, d3);
      fireV(consumer, poseStack, x + 1.0F, y, d6, d0, d3);
      fireV(consumer, poseStack, x + 1.0F, y + scaleY, d10, d0, d1);
      d4 = x + 0.5 - 0.5;
      d5 = x + 0.5 + 0.5;
      d6 = z + 0.5 - 0.5;
      d7 = z + 0.5 + 0.5;
      d8 = x + 0.5 - 0.4;
      d9 = x + 0.5 + 0.4;
      d10 = z + 0.5 - 0.4;
      d11 = z + 0.5 + 0.4;
      fireV(consumer, poseStack, d8, y + scaleY, z, d0, d1);
      fireV(consumer, poseStack, d4, y, z, d0, d3);
      fireV(consumer, poseStack, d4, y, z + 1.0F, d2, d3);
      fireV(consumer, poseStack, d8, y + scaleY, z + 1.0F, d2, d1);
      fireV(consumer, poseStack, d9, y + scaleY, z + 1.0F, d0, d1);
      fireV(consumer, poseStack, d5, y, z + 1.0F, d0, d3);
      fireV(consumer, poseStack, d5, y, z, d2, d3);
      fireV(consumer, poseStack, d9, y + scaleY, z, d2, d1);
      d0 = layer0.getU0();
      d1 = layer0.getV1();
      d2 = layer0.getU1();
      d3 = layer0.getV0();
      fireV(consumer, poseStack, x, y + scaleY, d11, d0, d1);
      fireV(consumer, poseStack, x, y, d7, d0, d3);
      fireV(consumer, poseStack, x + 1.0F, y, d7, d2, d3);
      fireV(consumer, poseStack, x + 1.0F, y + scaleY, d11, d2, d1);
      fireV(consumer, poseStack, x, y + scaleY, d10, d0, d1);
      fireV(consumer, poseStack, x, y, d6, d0, d3);
      fireV(consumer, poseStack, x + 1.0F, y, d6, d2, d3);
      fireV(consumer, poseStack, x + 1.0F, y + scaleY, d10, d2, d1);

      poseStack.popPose();
   }

   private static void fireV(VertexConsumer consumer, PoseStack poseStack, double x, double y, double z, float u, float v) {
      consumer.addVertex(poseStack.last().pose(), (float)x, (float)y, (float)z)
         .setColor(255, 255, 255, 255)
         .setUv(u, v)
         .setLight(15728880);
   }

   // fiel: progresso do swing interpolado (Vars.SWING_PROGRESS) — fase 6b
   public static float getSwingProgress(LivingEntity entity, float partialTicks) {
      float f = Vars.SWING_PROGRESS.get(entity) - Vars.SWING_PROGRESS.getPrev(entity);
      return Vars.SWING_PROGRESS.getPrev(entity) + (f < 0.0F ? ++f : f) * partialTicks;
   }

   // fiel (Fase 6q): item dual em terceira pessoa no braco esquerdo (Specials.Post original, via camada)
   // NOTA (1.21.1): o ramo do renderer customizado BLOCK_3D (getItemRenderer 1.7) nao tem
   // deteccao equivalente no port - cai nos ramos bloco/item; isFull3D aproximado por
   // isGui3d do modelo baked; EQUIPPED_OFFHAND vira THIRD_PERSON_LEFT_HAND do renderStatic;
   // multipass/tint de item 1.7 sem equivalente - passe unico.
   public static void renderItemIn3rdPerson(Player player, ModelBipedMultiLayer model, float partialTicks, PoseStack pose, MultiBufferSource buffers) {
      ItemStack stack = player.getItemInHand(InteractionHand.MAIN_HAND);
      if (IDualItem.test(stack)) {
         if (DisplayEntity.isInanimate(player)) {
            model.leftArm.xRot = 2.0F;
         }

         pose.pushPose();
         model.leftArm.translateAndRotate(pose);
         pose.translate(0.0625F, 0.4375F, 0.0625F);
         if (stack.getItem() instanceof BlockItem) {
            float scale = 0.625F;
            if (Minecraft.getInstance().getItemRenderer().getModel(stack, null, null, 0).isGui3d()) {
               pose.mulPose(new Quaternionf().rotateZ((float)Math.PI));
               pose.translate(0.0F, -0.125F, 0.0F);
            }

            pose.translate(0.0F, 0.1875F, 0.0F);
            pose.scale(scale, -scale, scale);
            pose.mulPose(new Quaternionf().rotateX((float)Math.toRadians(-100.0F)));
            pose.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-45.0F)));
         } else {
            float scale = 0.375F;
            pose.translate(-0.25F, 0.1875F, -0.1875F);
            pose.scale(scale, scale, scale);
            pose.mulPose(new Quaternionf().rotateX((float)Math.toRadians(-60.0F)));
            pose.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-90.0F)));
            pose.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(-20.0F)));
         }

         Minecraft mc = Minecraft.getInstance();
         mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, packedLight(player), OverlayTexture.NO_OVERLAY, pose, buffers, mc.level, 0);
         pose.popPose();
      }
   }

   // fiel (Fase 6q): registro da camada de specials do jogador (AddLayers) — metodo estatico p/ o ctor comum nao referenciar RenderLayer no servidor
   public static void addPlayerLayers(EntityRenderersEvent.AddLayers e) {
      LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> renderer =
         (LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>) (Object) e.getRenderer(EntityType.PLAYER);
      renderer.addLayer(new com.fiskmods.heroes.client.render.layer.HeroArrowsLayer(renderer));
      renderer.addLayer(new com.fiskmods.heroes.client.render.layer.HeroPlayerLayer(renderer));
   }

   private static int packedLight(LivingEntity entity) {
      int sky = entity.level().getBrightness(LightLayer.SKY, entity.blockPosition());
      int block = entity.level().getBrightness(LightLayer.BLOCK, entity.blockPosition());
      return sky << 20 | block << 4;
   }
}

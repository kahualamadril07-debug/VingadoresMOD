package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.tile.ModelSuitFabricator;
import com.fiskmods.heroes.common.block.BlockSuitFabricator;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.entity.player.EntityRenderItemPlayer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderSuitFabricator (1.7.10): gabinete do fabricante de trajes +
 * jogador fantasma sendo impresso (pose, passe tingido e feixe de impressão).
 * NOTA (1.21.1): a revelação por glClipPlane do fantasma não tem equivalente no
 * BlockEntityRenderer — o fantasma é desenhado inteiro (escala 0.875) e o passe
 * tingido (ModelBipedMultiLayer.colorOverride) com o feixe no plano prog indica
 * a altura de impressão. O fakePlayer (global em ClientRenderHandler no
 * original) é criado preguiçosamente por tile aqui, com a pose refeita todo
 * frame como no original; o upkeep global fica para o lote entity. O pareamento
 * createArmor(i) com slot 12+i do tile vira ARMOR_SLOTS[i] direto (a convenção
 * de índice do createArmor no port é 0=elmo, como neste tile).
 */
public class RenderSuitFabricator implements BlockEntityRenderer<TileEntitySuitFabricator> {
   private static final ResourceLocation[] TEXTURE = new ResourceLocation[2];
   private static final ResourceLocation[] TEXTURE_LIGHTS = new ResourceLocation[2];
   private static final ModelSuitFabricator MODEL = new ModelSuitFabricator(ModelSuitFabricator.createBodyLayer().bakeRoot());
   private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

   public RenderSuitFabricator(BlockEntityRendererProvider.Context context) {
   }

   static {
      for (int i = 0; i < 2; i++) {
         String s = i == 0 ? "" : "cosmic_";
         TEXTURE[i] = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tiles/" + s + "suit_fabricator.png");
         TEXTURE_LIGHTS[i] = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tiles/" + s + "suit_fabricator_lights.png");
      }
   }

   @Override
   public void render(TileEntitySuitFabricator tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      int metadata = metadata(tile);
      if (!BlockSuitFabricator.isFront(metadata)) {
         poseStack.pushPose();
         poseStack.translate(0.5F, 0.5F, 0.5F);
         poseStack.scale(1.0F, -1.0F, -1.0F);
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians((metadata & 3) * 90 + 180)));
         if (BlockSuitFabricator.isVertical(metadata)) {
            poseStack.mulPose(new Quaternionf().rotateX((float)Math.toRadians(90.0F)));
         }

         poseStack.pushPose();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         poseStack.translate(0.0F, -1.0F, 0.0F);
         MODEL.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE[tile.isCosmic() ? 1 : 0])), packedLight, packedOverlay, -1);
         // fiel: setLighting(15728880) na camada de luzes
         MODEL.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE_LIGHTS[tile.isCosmic() ? 1 : 0])), 15728880, packedOverlay, -1);
         RenderSystem.enableCull();
         poseStack.popPose();

         // fiel: secao do jogador fantasma impresso (ClientRenderHandler.fakePlayer original)
         if (tile.fakePlayer == null && tile.getLevel() != null) {
            tile.fakePlayer = new EntityRenderItemPlayer();
         }

         if (tile.fakePlayer instanceof EntityRenderItemPlayer player) {
            HeroIteration iter = tile.getResult();
            float scale = 0.875F;
            double maxY = 1.75;
            double minX = -0.4375;
            double maxX = 0.4375;
            double minZ = -0.1875;
            double maxZ = 0.25;
            float t1 = SHRenderHelper.interpolate(tile.warmup, tile.prevWarmup);
            boolean flag = false;
            if (tile.isPrinting && iter != null) {
               player.setup(iter, DisplayEntity.Type.FABRICATOR_RESULT);
               flag = true;

               for (int i = 0; i < 4; i++) {
                  player.setItemSlot(ARMOR_SLOTS[i], iter.createArmor(i));
               }
            } else {
               for (int i = 0; i < 4; i++) {
                  ItemStack stack = tile.getItemStack(12 + i);
                  player.setItemSlot(ARMOR_SLOTS[i], stack);
                  if (!stack.isEmpty()) {
                     flag = true;
                  }
               }

               player.setup(DisplayEntity.Type.FABRICATOR_RESULT);
            }

            if (flag) {
               poseStack.translate(0.0F, 0.05F, -0.375F);
               poseStack.pushPose();
               poseStack.mulPose(new Quaternionf().rotateX((float)Math.toRadians(90.0F)));
               if (!tile.isPrinting && t1 < 1.0E-4F) {
                  // fiel: passe unico clipado do original — NOTA: sem glClipPlane o fantasma aparece inteiro
                  poseStack.pushPose();
                  poseStack.scale(scale, scale, scale);
                  renderGhostPlayer(player, poseStack, bufferSource, packedLight, partialTicks, scale);
                  poseStack.popPose();
               } else {
                  var mcPlayer = Minecraft.getInstance().player;
                  float ticks = (mcPlayer != null ? mcPlayer.tickCount : 0) + partialTicks;
                  float t = tile.isPrinting && tile.printTime <= 1200 ? tile.getPrintProgress(partialTicks) : 1.0F;
                  int color = tile.isCosmic() ? 15428607 : 7851263;
                  int a0 = 127;
                  int a1 = 64;
                  int a2 = 32;
                  int a3 = 127;
                  if (t1 < 1.0F) {
                     a2 = (int)(a2 * t1);
                     a3 = (int)(a3 * (t1 * t1));
                  }

                  double prog = Mth.clamp(maxY * t, 0.01, maxY);
                  poseStack.pushPose();
                  poseStack.scale(scale, scale, scale);
                  renderGhostPlayer(player, poseStack, bufferSource, packedLight, partialTicks, scale);
                  // fiel: passe tingido (colorOverride) — glDepthFunc(514) GEQUAL e depthMask(false) do original
                  RenderSystem.depthFunc(514);
                  RenderSystem.depthMask(false);
                  ModelBipedMultiLayer.colorOverride = SHRenderHelper.getColorFromHex(color);
                  renderGhostPlayer(player, poseStack, bufferSource, packedLight, partialTicks, scale);
                  ModelBipedMultiLayer.colorOverride = null;
                  RenderSystem.depthFunc(515);
                  poseStack.popPose();
                  prog -= 0.01;
                  drawPrintBeam(prog, minX, maxX, minZ, maxZ, maxY, t1, color, a0, a1, a2, a3, ticks);
               }

               poseStack.popPose();
            }
         }

         poseStack.popPose();
      }
   }

   // fiel: RenderManager.func_147940_a(player, 0, 0.029296875 * scale, 0, 0, partialTicks) com playerViewY = 180
   private static void renderGhostPlayer(EntityRenderItemPlayer player, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, float scale) {
      Minecraft.getInstance().getEntityRenderDispatcher().render(player, 0.0, 0.029296875 * scale, 0.0, 180.0F, partialTicks, poseStack, bufferSource, packedLight);
   }

   // fiel: feixe de impressão do original (dois quads no plano prog com alfa a2/a3 nas bordas + leque do
   // emissor quando t1 > 0) — NOTA (1.21.1): BufferBuilder POSITION_COLOR imediato (padrão EffectTrail) com o
   // blendFunc(770, 32772) original via RenderSystem; o glAlphaFunc/glShadeModel do original não tem equivalente.
   private static void drawPrintBeam(double prog, double minX, double maxX, double minZ, double maxZ, double maxY, float t1, int color, int a0, int a1, int a2, int a3, float ticks) {
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(770, 32772);
      RenderSystem.depthMask(false);
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      buffer.addVertex((float)minX, (float)prog, (float)maxZ).setColor(r, g, b, a3);
      buffer.addVertex(0.0F, (float)prog, (float)maxZ).setColor(r, g, b, a2);
      buffer.addVertex(0.0F, (float)prog, (float)minZ).setColor(r, g, b, a2);
      buffer.addVertex((float)minX, (float)prog, (float)minZ).setColor(r, g, b, a3);
      buffer.addVertex(0.0F, (float)prog, (float)maxZ).setColor(r, g, b, a2);
      buffer.addVertex((float)maxX, (float)prog, (float)maxZ).setColor(r, g, b, a3);
      buffer.addVertex((float)maxX, (float)prog, (float)minZ).setColor(r, g, b, a3);
      buffer.addVertex(0.0F, (float)prog, (float)minZ).setColor(r, g, b, a2);
      BufferUploader.drawWithShader(buffer.build());
      if (t1 > 0.0F) {
         t1 = Math.min(t1 * 2.0F, 1.0F);
         double srcX = 0.0;
         double srcZ = 0.08125;
         double dstX = FiskMath.lerp(minX, maxX, (1.0 + Math.sin(ticks / 0.25 * Math.PI) * t1) / 2.0);
         // fiel: dstY do original guarda o Z varrido (lerp minZ..maxZ) usado como coordenada z nos vértices
         double dstY = FiskMath.lerp(minZ, maxZ, (1.0 + Math.sin((ticks / 0.25 + 0.5) * Math.PI) * t1) / 2.0);
         prog = FiskMath.lerp(maxY, prog, t1);
         maxY += 0.03125;
         BufferBuilder fan = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
         fan.addVertex((float)srcX, (float)maxY, (float)srcZ).setColor(r, g, b, a0);
         fan.addVertex((float)FiskMath.lerp(srcX, minX, t1), (float)prog, (float)dstY).setColor(r, g, b, a1);
         fan.addVertex((float)FiskMath.lerp(srcX, maxX, t1), (float)prog, (float)dstY).setColor(r, g, b, a1);
         fan.addVertex((float)srcX, (float)maxY, (float)srcZ).setColor(r, g, b, a0);
         fan.addVertex((float)dstX, (float)prog, (float)FiskMath.lerp(srcX, minZ, t1)).setColor(r, g, b, a1);
         fan.addVertex((float)dstX, (float)prog, (float)FiskMath.lerp(srcX, maxZ, t1)).setColor(r, g, b, a1);
         BufferUploader.drawWithShader(fan.build());
      }

      RenderSystem.depthMask(true);
      RenderSystem.defaultBlendFunc();
   }

   // fiel: metadata 1.7 reconstruída das properties (índice do fabricator | vertical 4 | front 8)
   private static int metadata(BlockEntity tile) {
      net.minecraft.world.level.block.state.BlockState state = tile.getBlockState();
      if (state.hasProperty(BlockSuitFabricator.FRONT)
         && state.hasProperty(BlockSuitFabricator.VERTICAL)
         && state.hasProperty(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING)) {
         int metadata = BlockSuitFabricator.indexOf(state.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING));
         if (state.getValue(BlockSuitFabricator.VERTICAL)) {
            metadata |= 4;
         }

         if (state.getValue(BlockSuitFabricator.FRONT)) {
            metadata |= 8;
         }

         return metadata;
      }

      return 0;
   }
}

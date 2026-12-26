// Port fiel do original 1.7.10 (Fase 6o) - dispositivo de taquions nas costas + glow.
// NOTA (1.21.1): RenderItemTachyonDevice.render() estatico era o caso
// EQUIPPED_SUIT, sem equivalente builtin (ver cabecalho do renderer de item) -
// usa-se THIRD_PERSON_RIGHT_HAND com o translate(-0.5,-0.5,-0.5) que o
// ItemRenderer 1.21 aplicaria; blendFunc/alphaFunc GL e
// setLighting/resetLighting omitidos (pipeline 1.21, padrao F6l); o quad de
// glow mantem a ordem/UVs do Tessellator original.
package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.item.RenderItemTachyonDevice;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;

public enum TachyonDeviceRenderer implements EquipmentRenderer {
   INSTANCE;

   TachyonDeviceRenderer() {
   }

   @Override
   public boolean test(Player player, HeroIteration iter) {
      return SpeedsterHelper.hasTachyonDevice(player);
   }

   @Override
   public float[] getOffset(Player player, HeroIteration iter, ModelBipedMultiLayer model, float partialTicks) {
      return new float[]{0.0F, 0.225F, -0.175F - (HeroTracker.getHeroFromArmor(player, 2) != null ? 0.025F : (!player.getItemBySlot(EquipmentSlot.CHEST).isEmpty() ? 0.05F : 0.0F))};
   }

   @Override
   public void render(Player player, HeroIteration iter, ModelBipedMultiLayer model, RenderEquipmentEvent event, float partialTicks, PoseStack pose, MultiBufferSource buffers) {
      model.body.translateAndRotate(pose);
      pose.translate(event.xOffset, event.yOffset, event.zOffset);
      pose.pushPose();
      pose.translate(-0.5F, -0.5F, -0.5F);
      RenderItemTachyonDevice.INSTANCE.renderer().renderByItem(ItemStack.EMPTY, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, pose, buffers, packedLight(player), OverlayTexture.NO_OVERLAY);
      pose.popPose();
      float charge = Vars.TACHYON_CHARGE.interpolate(player);
      float size = 0.3F * charge / charge;
      RenderSystem.setShaderTexture(0, TachyonPrototypeRenderer.TEXTURE);
      RenderSystem.disableCull();
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      vertex(buffer, pose, -size, size, 0.0F, 0.0F, 1.0F, 0.2F, 0.4F, 1.0F, 0.4F * charge);
      vertex(buffer, pose, size, size, 0.0F, 1.0F, 1.0F, 0.2F, 0.4F, 1.0F, 0.4F * charge);
      vertex(buffer, pose, size, -size, 0.0F, 1.0F, 0.0F, 0.2F, 0.4F, 1.0F, 0.4F * charge);
      vertex(buffer, pose, -size, -size, 0.0F, 0.0F, 0.0F, 0.2F, 0.4F, 1.0F, 0.4F * charge);
      BufferUploader.drawWithShader(buffer.build());
      RenderSystem.enableCull();
   }

   private static void vertex(BufferBuilder buffer, PoseStack pose, float x, float y, float z, float u, float v, float r, float g, float b, float a) {
      buffer.addVertex(pose.last().pose(), x, y, z).setColor(r, g, b, a).setUv(u, v);
   }

   private static int packedLight(Player player) {
      int sky = player.level().getBrightness(LightLayer.SKY, player.blockPosition());
      int block = player.level().getBrightness(LightLayer.BLOCK, player.blockPosition());
      return sky << 20 | block << 4;
   }
}

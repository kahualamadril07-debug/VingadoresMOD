// Port fiel do original 1.7.10 (Fase 6o) - prototipo tachyon em displays + glow.
// NOTA (1.21.1): os ramos de test() (EntityDisplayStandBaseClient slot 4 e
// EntityDisplayHologramClient) dependem de entidades display nao portadas
// (lote display) - test() retorna false ate la; RenderItemTachyonPrototype
// EQUIPPED_SUIT usa THIRD_PERSON_RIGHT_HAND como no TachyonDeviceRenderer;
// blend/alphaFunc/setLighting omitidos; quad de glow fiel ao Tessellator.
package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.item.RenderItemTachyonPrototype;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;

public enum TachyonPrototypeRenderer implements EquipmentRenderer {
   INSTANCE;

   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tachyon_device_glow.png");

   TachyonPrototypeRenderer() {
   }

   @Override
   public boolean test(Player player, HeroIteration iter) {
      // NOTA: stand slot 4 (TileEntityDisplayStand) e hologramo (getBackItem) adiados - entidades display nao portadas
      return false;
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
      RenderItemTachyonPrototype.INSTANCE.renderer().renderByItem(ItemStack.EMPTY, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, pose, buffers, packedLight(player), OverlayTexture.NO_OVERLAY);
      pose.popPose();
      float size = 0.1F;
      RenderSystem.depthMask(false);
      RenderSystem.setShaderTexture(0, TEXTURE);
      RenderSystem.disableCull();
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      vertex(buffer, pose, -size, size, 0.0F, 0.0F, 1.0F, 1.0F, 0.8F, 0.2F, 1.0F);
      vertex(buffer, pose, size, size, 0.0F, 1.0F, 1.0F, 1.0F, 0.8F, 0.2F, 1.0F);
      vertex(buffer, pose, size, -size, 0.0F, 1.0F, 0.0F, 1.0F, 0.8F, 0.2F, 1.0F);
      vertex(buffer, pose, -size, -size, 0.0F, 0.0F, 0.0F, 1.0F, 0.8F, 0.2F, 1.0F);
      BufferUploader.drawWithShader(buffer.build());
      RenderSystem.enableCull();
      RenderSystem.depthMask(true);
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

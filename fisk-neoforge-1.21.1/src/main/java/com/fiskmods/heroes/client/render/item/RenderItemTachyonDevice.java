package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.model.item.ModelTachyonDevice;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemTachyonDevice (1.7.10): o dispositivo de taquions
 * (Flash) com transforms por contexto. EQUIPPED_SUIT do original nao tem
 * equivalente builtin (NOTA: camada de render do jogador, lote hero).
 */
public enum RenderItemTachyonDevice {
   INSTANCE;

   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tachyon_device_flash.png");
   private static final ModelTachyonDevice MODEL = new ModelTachyonDevice(ModelTachyonDevice.createBodyLayer().bakeRoot());

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            pose.pushPose();
            VertexConsumer consumer = modelTexture(buffers, TEXTURE);
            switch (kind(context)) {
               case FIRST_PERSON -> {
                  compensateHalf(pose);
                  pose.translate(0.7F, 0.5F, 0.1F);
                  rotateDeg(pose, -5.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 210.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
                  pose.scale(1.5F, 1.5F, 1.5F);
                  MODEL.render(pose, consumer, light, overlay, -1);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  rotateDeg(pose, 190.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -15.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, -30.0F, 1.0F, 0.0F, 0.0F);
                  pose.translate(-0.425F, 0.25F, -0.15F);
                  pose.scale(1.5F, 1.5F, 1.5F);
                  MODEL.render(pose, consumer, light, overlay, -1);
               }
               case GUI -> {
                  guiSetup(pose);
                  rotateDeg(pose, 45.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -30.0F, 1.0F, 0.0F, 0.0F);
                  pose.scale(2.75F, -2.75F, -2.75F);
                  MODEL.render(pose, consumer, light, overlay, -1);
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
                  pose.translate(0.0F, 0.0F, 0.075F);
                  pose.scale(1.5F, -1.5F, -1.5F);
                  MODEL.render(pose, consumer, light, overlay, -1);
               }
            }
            pose.popPose();
         }
      };
   }
}

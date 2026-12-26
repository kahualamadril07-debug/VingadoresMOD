package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.render.tile.RenderPizza;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemPizza (1.7.10): a pizza como item (modelo de tile),
 * em todos os contextos exceto o inventario (sprite vanilla la).
 */
public enum RenderItemPizza {
   INSTANCE;

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Ctx kind = kind(context);
            if (kind == Ctx.GUI) {
               renderSpriteFallback(stack, context, pose, buffers, light, overlay);
               return;
            }
            pose.pushPose();
            VertexConsumer consumer = modelTexture(buffers, RenderPizza.TEXTURE);
            switch (kind) {
               case ENTITY -> {
                  compensateHalf(pose);
                  pose.translate(0.0F, -0.25F, 0.0F);
                  pose.scale(1.2F, 1.2F, 1.2F);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  rotateDeg(pose, 45.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -70.0F, 1.0F, 0.0F, 0.0F);
                  pose.translate(0.0F, -0.825F, 1.0F);
                  pose.scale(2.0F, 2.0F, 2.0F);
                  rotateDeg(pose, 180.0F, 0.0F, 1.0F, 0.0F);
               }
               case FIRST_PERSON -> {
                  compensateHalf(pose);
                  pose.translate(0.5F, 0.75F, 0.5F);
                  pose.scale(1.5F, 1.5F, 1.5F);
                  rotateDeg(pose, 180.0F, 0.0F, 1.0F, 0.0F);
               }
               case GUI -> {
                  // inalcançavel (tratado acima)
               }
            }
            RenderPizza.MODEL.render(pose, consumer, 0);
            pose.popPose();
         }
      };
   }
}

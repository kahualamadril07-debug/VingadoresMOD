package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.render.tile.RenderPizzaBox;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import java.util.Random;

/**
 * Port fiel de RenderItemPizzaBox (1.7.10): a caixa de pizza como item;
 * a tampa abre conforme o damage do stack (flag = damage maior que 7) e,
 * na mao, cada caixa do monte e desenhada com rotacao aleatoria pela
 * semente do stack.
 */
public enum RenderItemPizzaBox {
   INSTANCE;

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            pose.pushPose();
            Ctx kind = kind(context);
            switch (kind) {
               case ENTITY, GUI -> {
                  if (kind == Ctx.GUI) {
                     guiSetup(pose);
                  } else {
                     compensateHalf(pose);
                  }
                  pose.translate(0.0F, -0.25F, 0.0F);
                  pose.scale(-1.2F, -1.2F, 1.2F);
                  rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  rotateDeg(pose, 45.0F, 0.0F, 1.0F, 0.0F);
                  if (stack.getCount() > 1) {
                     rotateDeg(pose, -60.0F, 1.0F, 0.0F, 0.0F);
                     pose.translate(-0.25F, -0.7F, 1.0F);
                  } else {
                     rotateDeg(pose, -70.0F, 1.0F, 0.0F, 0.0F);
                     pose.translate(-0.25F, -0.825F, 1.0F);
                  }
                  pose.scale(-2.0F, -2.0F, 2.0F);
                  rotateDeg(pose, 180.0F, 0.0F, 1.0F, 0.0F);
               }
               case FIRST_PERSON -> {
                  compensateHalf(pose);
                  pose.translate(0.5F, 0.65F, 0.5F);
                  pose.scale(-1.5F, -1.5F, 1.5F);
                  rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
               }
            }
            Random rand = new Random(stack.hashCode());
            boolean flag = stack.getDamageValue() > 7;
            boolean held = kind == Ctx.THIRD_PERSON || kind == Ctx.FIRST_PERSON;
            float open = kind == Ctx.GUI ? 0.25F : 0.125F;
            VertexConsumer consumer = modelTexture(buffers, RenderPizzaBox.TEXTURE);
            int i = 1;
            RenderPizzaBox.MODEL.render(pose, consumer, light, overlay, -1, !flag || held && i != stack.getCount() ? 0.0F : open);
            if (held) {
               i++;
               while (i <= stack.getCount()) {
                  pose.translate(0.0F, -0.125F - (flag && i == stack.getCount() ? 0.001F : 0.0F), 0.0F);
                  if (flag) {
                     rotateDeg(pose, (rand.nextFloat() * 2.0F - 1.0F) * 10.0F, 0.0F, 1.0F, 0.0F);
                  }
                  RenderPizzaBox.MODEL.render(pose, consumer, light, overlay, -1, flag && i == stack.getCount() ? open : 0.0F);
                  i++;
               }
            }
            pose.popPose();
         }
      };
   }
}

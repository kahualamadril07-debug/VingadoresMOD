package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelChokuto;
import com.fiskmods.heroes.client.model.item.ModelKatana;
import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.client.render.item.LiveryItemRenderer;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import java.util.Locale;
import java.util.function.BiConsumer;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Port fiel de RenderItemSword (1.7.10): katana e chokuto (armas duais) com
 * livery por heroi. O espelhamento do offhand segue IDualItemRenderer
 * original (NOTA: o 1.21.1 tambem aplica o flip de mao esquerda do
 * ItemTransform; conferir em jogo no lote de revisao visual).
 */
public enum RenderItemSword {
   KATANA("KATANA"),
   CHOKUTO("CHOKUTO");

   private static final ModelKatana KATANA_MODEL = new ModelKatana(ModelKatana.createBodyLayer().bakeRoot());
   private static final ModelChokuto CHOKUTO_MODEL = new ModelChokuto(ModelChokuto.createBodyLayer().bakeRoot());

   private final String livery;
   private final ResourceLocation texture;

   RenderItemSword(String livery) {
      this.livery = livery;
      this.texture = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/" + this.name().toLowerCase(Locale.ROOT) + ".png");
   }

   public BuiltinItemRenderer renderer() {
      RenderItemSword self = this;
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            boolean mirrored = isLeft(context);
            float m = mirrored ? -1.0F : 1.0F;
            pose.pushPose();
            if (mirrored) {
               applyOffhandMirror(pose);
            }
            switch (kind(context)) {
               case FIRST_PERSON -> {
                  compensateHalf(pose);
                  rotateDeg(pose, m * 80.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 150.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, m * -10.0F, 0.0F, 0.0F, 1.0F);
                  pose.translate(m * 0.1F, -0.03125F, -0.725F);
                  if (holder() instanceof Player p && p.isUsingItem()) {
                     pose.translate(m * 0.3F, 0.1F, 0.0F);
                  }
                  pose.scale(0.6F, 0.6F, 0.6F);
                  self.render(pose, buffers, light, overlay, stack, holder());
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  rotateDeg(pose, m * 85.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 150.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, m * -2.0F, 0.0F, 0.0F, 1.0F);
                  pose.translate(m * 0.0625F, -0.05F, -0.725F);
                  if (holder() instanceof Player p && p.isUsingItem()) {
                     pose.translate(m * 0.05F, 0.1F, 0.0F);
                     rotateDeg(pose, -20.0F, 1.0F, 0.0F, 0.0F);
                  }
                  pose.scale(0.65F, 0.65F, 0.65F);
                  self.render(pose, buffers, light, overlay, stack, holder());
               }
               case GUI -> {
                  guiSetup(pose);
                  boolean dual = IDualItem.test(stack);
                  float s = 8.0F;
                  pose.pushPose();
                  pose.translate(5.0F, 10.5F, 0.0F);
                  rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -42.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, -20.0F, 0.0F, 0.0F, 1.0F);
                  pose.scale(s, s, s);
                  self.render(pose, buffers, light, overlay, stack, holder());
                  pose.popPose();
                  if (dual) {
                     pose.translate(11.0F, 10.5F, 0.0F);
                     rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
                     rotateDeg(pose, -42.0F, 1.0F, 0.0F, 0.0F);
                     rotateDeg(pose, 20.0F, 0.0F, 0.0F, 1.0F);
                     pose.scale(s, s, s);
                     self.render(pose, buffers, light, overlay, stack, holder());
                  }
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  boolean dual = IDualItem.test(stack);
                  rotateDeg(pose, 90.0F, 0.0F, 0.0F, 1.0F);
                  if (dual) {
                     pose.translate(0.0F, -0.35F, 0.15F);
                     pose.scale(1.0F, -1.0F, -1.0F);
                     self.render(pose, buffers, light, overlay, stack, holder());
                     pose.translate(0.0F, 0.0F, 0.3F);
                     self.render(pose, buffers, light, overlay, stack, holder());
                  } else {
                     pose.translate(0.0F, -0.35F, 0.0F);
                     pose.scale(1.0F, -1.0F, -1.0F);
                     self.render(pose, buffers, light, overlay, stack, holder());
                  }
               }
            }
            pose.popPose();
         }
      };
   }

   private void render(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, LivingEntity entity) {
      BiConsumer<VertexConsumer, Integer> draw = (consumer, l) -> {
         if (this == KATANA) {
            KATANA_MODEL.render(pose, consumer, l, overlay, -1);
         } else {
            CHOKUTO_MODEL.render(pose, consumer, l, overlay, -1);
         }
      };
      LiveryItemRenderer.render(pose, buffers, light, overlay, entity, stack, this.livery, this.texture, draw);
   }
}

package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelCapsShield;
import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.client.render.item.LiveryItemRenderer;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.item.weapon.ItemCapsShield;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLoreCategories;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Port fiel de RenderItemCapsShield (1.7.10): o escudo do Capitao America
 * (disco + correas; alcas conforme o modo e o eletromagnetismo) com o
 * overlay branco de cooldown de arremesso no inventario.
 */
public enum RenderItemCapsShield {
   INSTANCE;

   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/captain_americas_shield.png");
   private static final ModelCapsShield MODEL = new ModelCapsShield();

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            var player = Minecraft.getInstance().player;
            pose.pushPose();
            switch (kind(context)) {
               case FIRST_PERSON -> {
                  compensateHalf(pose);
                  pose.translate(0.6F, 0.45F, 0.2F);
                  rotateDeg(pose, 130.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, -50.0F, 1.0F, 0.0F, 0.0F);
                  pose.translate(-0.1F, 0.5F, -0.1F);
                  if (player != null) {
                     float f = Mth.sin((float)(player.getAttackAnim(Minecraft.getInstance().getFrameTime()) * Math.PI));
                     rotateDeg(pose, 10.0F * f, 0.0F, 0.0F, 1.0F);
                     pose.translate(0.2F * f, 0.2F * f, 0.6F * f);
                     rotateDeg(pose, -30.0F * f, 1.0F, 0.0F, 0.0F);
                     rotateDeg(pose, 50.0F * f, 0.0F, 0.0F, 1.0F);
                     if (player.isUsingItem()) {
                        rotateDeg(pose, -40.0F, 1.0F, 0.0F, 0.0F);
                        rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
                        rotateDeg(pose, 50.0F, 0.0F, 0.0F, 1.0F);
                        rotateDeg(pose, 15.0F, 0.0F, 1.0F, 0.0F);
                        pose.translate(0.0F, 0.3F, -0.1F);
                     }
                  }
                  rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
                  renderShield(pose, buffers, light, overlay, stack, false);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  boolean using = player != null && player.isUsingItem();
                  if (using) {
                     rotateDeg(pose, -95.0F, 1.0F, 0.0F, 0.0F);
                     rotateDeg(pose, -15.0F, 0.0F, 1.0F, 0.0F);
                     rotateDeg(pose, -57.0F, 0.0F, 0.0F, 1.0F);
                     pose.translate(0.1F, 0.22F, -0.05F);
                  } else {
                     rotateDeg(pose, 12.0F, 0.0F, 1.0F, 0.0F);
                     rotateDeg(pose, -75.0F, 0.0F, 0.0F, 1.0F);
                     rotateDeg(pose, -77.5F, 0.0F, 1.0F, 0.0F);
                     rotateDeg(pose, 8.0F, 0.0F, 0.0F, 1.0F);
                     pose.translate(-0.175F, 0.24F, -0.1625F);
                  }
                  float s = 1.825F;
                  pose.scale(s, s, s);
                  renderShield(pose, buffers, light, overlay, stack, !using);
               }
               case GUI -> {
                  guiSetup(pose);
                  pose.pushPose();
                  pose.translate(-2.0F, 3.0F, 0.0F);
                  pose.scale(10.0F, 10.0F, 10.0F);
                  pose.translate(1.0F, 0.5F, 1.0F);
                  pose.scale(1.0F, 1.0F, -1.0F);
                  rotateDeg(pose, 210.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 45.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -90.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 45.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 60.0F, 1.0F, 0.0F, 0.0F);
                  pose.scale(1.7F, -1.7F, -1.7F);
                  RenderItemCapsShield.renderShield(pose, buffers, light, overlay, stack, player, false);
                  pose.popPose();
                  if (player != null) {
                     double height = 16.0F * CooldownContainer.Cooldown.SHIELD_THROW.getProgress(player);
                     if (height > 0.0) {
                        drawColorQuad(pose, 0.0F, (float)(16.0 - height), 0.5F, 16.0F, (float)height, 1.0F, 1.0F, 1.0F, 0.6F);
                     }
                  }
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  rotateDeg(pose, 90.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, -90.0F, 0.0F, 0.0F, 1.0F);
                  pose.translate(0.0F, 0.0F, -0.03F);
                  pose.scale(1.0F, -1.0F, -1.0F);
                  renderShield(pose, buffers, light, overlay, stack, false);
               }
            }
            pose.popPose();
         }

         private void renderShield(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, boolean straps) {
            RenderItemCapsShield.renderShield(pose, buffers, light, overlay, stack, player(), straps);
         }

         private net.minecraft.world.entity.player.Player player() {
            return Minecraft.getInstance().player;
         }
      };
   }

   /** Fiel: render(stack, entity, straps) — flag 0 eletromagnetico, 1 alcas, 2 correas. */
   public static void renderShield(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity, boolean straps) {
      int flag = ItemCapsShield.isElectromagnetic(stack) ? 0 : (straps ? 1 : 2);
      LiveryItemRenderer.render(pose, buffers, light, overlay, entity, stack, LiveryItemRenderer.SHIELD, TEXTURE,
         (consumer, l) -> MODEL.render(pose, consumer, l, overlay, -1, flag));
   }
}

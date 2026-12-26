package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelGrapplingGun;
import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.client.render.item.LiveryItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemGrapplingGun (1.7.10): a pistola de gancho.
 */
public enum RenderItemGrapplingGun {
   INSTANCE;

   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/grappling_gun.png");
   private static final ModelGrapplingGun MODEL = new ModelGrapplingGun(ModelGrapplingGun.createBodyLayer().bakeRoot());

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            pose.pushPose();
            switch (kind(context)) {
               case FIRST_PERSON -> {
                  compensateHalf(pose);
                  pose.translate(0.9F, 0.4F, 0.25F);
                  rotateDeg(pose, 70.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -30.0F, 1.0F, 0.0F, 0.0F);
                  pose.scale(1.5F, -1.5F, -1.5F);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  pose.translate(0.425F, 0.125F, 0.0F);
                  rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, -12.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -13.0F, 0.0F, 0.0F, 1.0F);
                  pose.scale(1.5F, 1.5F, 1.5F);
               }
               case GUI -> {
                  guiSetup(pose);
                  pose.translate(0.0F, -0.2F, -0.2F);
                  rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
                  pose.scale(1.7F, 1.7F, 1.7F);
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  pose.translate(0.0F, 0.0F, -0.1F);
                  rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
               }
            }
            RenderItemGrapplingGun.renderGun(pose, buffers, light, overlay, stack, holder());
            pose.popPose();
         }
      };
   }

   public static void renderGun(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity) {
      LiveryItemRenderer.render(pose, buffers, light, overlay, entity, stack, LiveryItemRenderer.GRAPPLING_GUN, TEXTURE,
         (consumer, l) -> MODEL.render(pose, consumer, l, overlay, -1));
   }
}

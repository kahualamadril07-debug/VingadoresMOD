package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelHeatGun;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.client.render.item.LiveryItemRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskMath;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemHeatGun (1.7.10): a arma de calor com textura de
 * luzes, espelho da ColdGun.
 */
public enum RenderItemHeatGun {
   INSTANCE;

   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/heat_gun.png");
   private static final ResourceLocation TEXTURE_LIGHTS = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/heat_gun_lights.png");
   private static final ModelHeatGun MODEL = new ModelHeatGun(ModelHeatGun.createBodyLayer().bakeRoot());

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            var entity = holder();
            pose.pushPose();
            switch (kind(context)) {
               case FIRST_PERSON -> {
                  compensateHalf(pose);
                  float f = entity != null ? FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity)) : 0.0F;
                  pose.translate(1.1F - f * 0.3F, 0.3F + f * 0.2F, 0.1F - f * 0.25F);
                  rotateDeg(pose, -10.0F + f * 5.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 200.0F + f * 10.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, 115.0F - f * 20.0F, 0.0F, 1.0F, 0.0F);
                  pose.scale(1.3F, 1.3F, 1.3F);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  pose.translate(0.425F, 0.175F, 0.05F);
                  rotateDeg(pose, 11.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 15.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, -170.0F, 1.0F, 0.0F, 0.0F);
                  pose.scale(1.2F, 1.2F, 1.2F);
               }
               case GUI -> {
                  guiSetup(pose);
                  pose.translate(0.0F, -0.1F, 0.0F);
                  rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
                  pose.scale(1.4F, 1.4F, 1.4F);
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
               }
            }
            RenderItemHeatGun.renderGun(pose, buffers, light, overlay, stack, entity);
            pose.popPose();
         }
      };
   }

   public static void renderGun(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity) {
      LiveryItemRenderer.render(pose, buffers, light, overlay, entity, stack, LiveryItemRenderer.HEAT_GUN, TexturePair.of(TEXTURE, TEXTURE_LIGHTS),
         (consumer, l) -> MODEL.render(pose, consumer, l, overlay, -1));
   }
}

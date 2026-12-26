package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelRipHuntersGun;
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
 * Port fiel de RenderItemRipHuntersGun (1.7.10): a arma do Rip Hunter; o
 * conjunto shape50 abre com o recoil. NOTA: a cor das luzes (prop
 * RenderPropEnergyBolt, padrao azul) nao tem equivalente no port — as luzes
 * sao desenhadas sem tingimento ate o lote hero.
 */
public enum RenderItemRipHuntersGun {
   INSTANCE;

   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/rip_hunters_gun.png");
   private static final ResourceLocation TEXTURE_LIGHTS = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/rip_hunters_gun_lights.png");
   private static final ModelRipHuntersGun MODEL = new ModelRipHuntersGun(ModelRipHuntersGun.createBodyLayer().bakeRoot());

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
                  float f1 = entity != null ? Vars.RECOIL.interpolate(entity) : 0.0F;
                  float f2 = entity != null ? Vars.SCOPE_TIMER.interpolate(entity) : 0.0F;
                  pose.translate(1.2F - f * 0.2F - f1 * 0.05F, f * 0.3F + f2 * 0.1F, 0.25F - f * 0.5F - f2 * 0.665F);
                  rotateDeg(pose, -10.0F + f * 5.0F + f2 * 5.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 200.0F + f * 10.0F + f1 * 5.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, 115.0F - f * 20.0F, 0.0F, 1.0F, 0.0F);
                  pose.scale(0.7F, 0.7F, 0.7F);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  pose.translate(0.425F, 0.075F, -0.2F);
                  rotateDeg(pose, 12.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 15.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, -170.0F, 1.0F, 0.0F, 0.0F);
                  pose.scale(0.6F, 0.6F, 0.6F);
               }
               case GUI -> {
                  guiSetup(pose);
                  pose.translate(0.0F, -0.5F, -0.5F);
                  rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
                  pose.scale(0.7F, 0.7F, 0.7F);
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  pose.translate(0.0F, -0.05F, -0.3F);
                  rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
                  pose.scale(0.4F, 0.4F, 0.4F);
               }
            }
            RenderItemRipHuntersGun.renderGun(pose, buffers, light, overlay, stack, entity);
            pose.popPose();
         }
      };
   }

   public static void renderGun(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity) {
      if (entity instanceof net.minecraft.world.entity.LivingEntity living) {
         MODEL.shape50.xRot = (float)(Math.PI / 6) * (1.0F + Vars.RECOIL.interpolate(living) * 2.0F);
      } else {
         MODEL.shape50.xRot = (float)(Math.PI / 6);
      }
      LiveryItemRenderer.render(pose, buffers, light, overlay, entity, stack, LiveryItemRenderer.RIPS_GUN, TexturePair.of(TEXTURE, TEXTURE_LIGHTS),
         (consumer, l) -> MODEL.render(pose, consumer, l, overlay, -1));
   }
}

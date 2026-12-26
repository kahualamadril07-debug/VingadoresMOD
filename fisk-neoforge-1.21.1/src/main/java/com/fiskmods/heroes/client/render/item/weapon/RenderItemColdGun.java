package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelColdGun;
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
 * Port fiel de RenderItemColdGun (1.7.10): a arma de gelo com textura de
 * luzes e a eletricidade estatica entre os terminais ao mirar.
 *
 * <p>NOTAS: (1) ColdGunMode (modo granada em primeira pessoa) nao foi
 * portado — usa-se sempre o transform do modo arma. (2) A eletricidade ao
 * mirar (renderEnergyStatic + RenderPropColdGun) nao tem equivalente no
 * port e fica adiada para o lote de efeitos/hero.</p>
 */
public enum RenderItemColdGun {
   INSTANCE;

   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/cold_gun.png");
   private static final ResourceLocation TEXTURE_LIGHTS = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/cold_gun_lights.png");
   private static final ModelColdGun MODEL = new ModelColdGun(ModelColdGun.createBodyLayer().bakeRoot());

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
                  pose.translate(1.4F - f * 0.2F, f * 0.3F, 0.3F - f * 0.25F);
                  rotateDeg(pose, -5.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 200.0F + f * 10.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, 105.0F - f * 10.0F, 0.0F, 1.0F, 0.0F);
                  pose.scale(1.4F, 1.4F, 1.4F);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  float f = entity != null ? FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity)) : 0.0F;
                  rotateDeg(pose, -335.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, -50.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -20.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, 90.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, -60.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, 73.0F + f * 17.0F, 1.0F, 0.0F, 0.0F);
                  pose.translate(0.425F, 0.25F, -0.35F);
                  pose.scale(1.175F, 1.175F, 1.175F);
               }
               case GUI -> {
                  guiSetup(pose);
                  pose.translate(0.25F, -0.1F, 0.0F);
                  rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
                  pose.scale(1.3F, 1.3F, 1.3F);
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  pose.translate(0.0F, -0.1F, -0.2F);
                  rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
               }
            }
            RenderItemColdGun.renderGun(pose, buffers, light, overlay, stack, entity);
            pose.popPose();
         }
      };
   }

   public static void renderGun(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity) {
      LiveryItemRenderer.render(pose, buffers, light, overlay, entity, stack, LiveryItemRenderer.COLD_GUN, TexturePair.of(TEXTURE, TEXTURE_LIGHTS),
         (consumer, l) -> MODEL.render(pose, consumer, l, overlay, -1));
   }
}

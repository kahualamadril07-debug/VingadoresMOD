package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelChronosRifle;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.client.render.item.LiveryItemRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskMath;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemChronosRifle (1.7.10).
 *
 * <p>NOTA: o ramo especial para EntityDisplayStandBaseClient (rifle exposto
 * no suporte, sem rotacao de mira) nao tem equivalente no port — a classe
 * cliente do suporte e do lote model-dependent.</p>
 */
public enum RenderItemChronosRifle {
   INSTANCE;

   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/chronos_rifle.png");
   private static final ResourceLocation TEXTURE_LIGHTS = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/chronos_rifle_lights.png");
   private static final ModelChronosRifle MODEL = new ModelChronosRifle(ModelChronosRifle.createBodyLayer().bakeRoot());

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
                  float f3 = Math.max(f2 * 1.25F - 0.25F, 0.0F) * f;
                  float f4 = Math.min(f3 * 1.25F, 1.0F) * f;
                  float recoil = 1.0F - Math.min((1.0F - f1) * 4.0F, 1.0F);
                  pose.translate(
                     0.6F - f * 0.05F - recoil * 0.3F - f3 * 1.525F,
                     0.2F + f * 0.1F - recoil * 0.1F - f3 * 0.2F,
                     -0.5F + f * 0.1F - f4 * 0.6925F - recoil * f2 * 0.0325F
                  );
                  rotateDeg(pose, -10.0F + f * 5.0F + f4 * 6.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 200.0F + f * (5.0F + recoil * (f2 - 1.0F) * 5.0F) - f4 * 10.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, 50.0F + f * 50.0F - f4 * 5.0F, 0.0F, 1.0F, 0.0F);
                  pose.translate(0.0F, 0.0F, f2 * 0.3F);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  float f = entity != null ? FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity)) : 0.0F;
                  float f1 = 0.0F;
                  if (entity != null) {
                     float partial = Minecraft.getInstance().getFrameTime();
                     f1 = f * Mth.lerp(partial, entity.xRotO, entity.getXRot()) / 90.0F;
                  }
                  pose.translate(0.35F, 0.2F, -0.2F);
                  rotateDeg(pose, 40.0F * (1.0F - f), 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 15.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, -195.0F - f * 15.0F + Math.max(f1 - 0.4F, 0.0F) * 60.0F, 1.0F, 0.0F, 0.0F);
                  pose.scale(1.2F, 1.2F, 1.2F);
               }
               case GUI -> {
                  guiSetup(pose);
                  pose.translate(-0.1F, -0.5F, -0.5F);
                  rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
                  pose.scale(0.9F, 0.9F, 0.9F);
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  pose.translate(0.0F, -0.05F, -0.5F);
                  rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
               }
            }
            RenderItemChronosRifle.renderGun(pose, buffers, light, overlay, stack, entity);
            pose.popPose();
         }
      };
   }

   public static void renderGun(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity) {
      LiveryItemRenderer.render(pose, buffers, light, overlay, entity, stack, LiveryItemRenderer.CHRONOS_RIFLE, TexturePair.of(TEXTURE, TEXTURE_LIGHTS),
         (consumer, l) -> MODEL.render(pose, consumer, l, overlay, -1));
   }
}

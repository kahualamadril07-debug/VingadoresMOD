package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelBoStaff;
import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.client.render.item.LiveryItemRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemBoStaff (1.7.10): o cajado extensivel, desenhado
 * duas vezes espelhado (rotateX 180) para as duas metades; o parametro f
 * (1 em mao, 0 no inventario) recolhe/estende as secoes.
 */
public enum RenderItemBoStaff {
   INSTANCE;

   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/bo_staff.png");
   private static final ModelBoStaff MODEL = new ModelBoStaff(ModelBoStaff.createBodyLayer().bakeRoot());

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            float f = 1.0F;
            pose.pushPose();
            switch (kind(context)) {
               case FIRST_PERSON -> {
                  compensateHalf(pose);
                  pose.translate(0.9F, 0.4F, 0.25F);
                  rotateDeg(pose, 70.0F, 0.0F, 1.0F, 0.0F);
                  var entity = holder();
                  if (entity != null) {
                     float swing = entity.getAttackAnim(Minecraft.getInstance().getFrameTime());
                     float f1 = Mth.sin((float)(swing * Math.PI));
                     if (swing > 0.0F) {
                        rotateDeg(pose, -90.0F * f1, 0.0F, 0.0F, 1.0F);
                     }
                  }
                  pose.scale(1.25F, -1.25F, -1.25F);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  rotateDeg(pose, 45.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -70.0F, 1.0F, 0.0F, 0.0F);
                  pose.translate(0.0F, -0.9F, 0.9F);
                  var entity = holder();
                  if (entity != null) {
                     float swing = entity.getAttackAnim(Minecraft.getInstance().getFrameTime());
                     float f1 = Mth.sin((float)(swing * Math.PI));
                     if (swing > 0.0F) {
                        rotateDeg(pose, -20.0F * f1, 1.0F, 0.0F, 0.0F);
                        rotateDeg(pose, 40.0F * f1, 0.0F, 0.0F, 1.0F);
                     }
                  }
                  pose.scale(2.25F, 2.25F, 2.25F);
               }
               case GUI -> {
                  guiSetup(pose);
                  f = 0.0F;
                  rotateDeg(pose, -45.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -40.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, -25.0F, 0.0F, 0.0F, 1.0F);
                  pose.scale(1.8F, -1.8F, -1.8F);
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  rotateDeg(pose, 90.0F, 1.0F, 0.0F, 0.0F);
               }
            }
            RenderItemBoStaff.renderStaff(pose, buffers, light, overlay, stack, holder(), f);
            pose.popPose();
         }
      };
   }

   /** Fiel: render(stack, entity, f) — metade normal + metade com rotateX(180). */
   public static void renderStaff(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity, float f) {
      LiveryItemRenderer.render(pose, buffers, light, overlay, entity, stack, LiveryItemRenderer.BO_STAFF, TEXTURE, (consumer, l) -> {
         MODEL.render(pose, consumer, l, overlay, -1, f);
         pose.pushPose();
         BuiltinItemRenderer.rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
         MODEL.render(pose, consumer, l, overlay, -1, f);
         pose.popPose();
      });
   }
}

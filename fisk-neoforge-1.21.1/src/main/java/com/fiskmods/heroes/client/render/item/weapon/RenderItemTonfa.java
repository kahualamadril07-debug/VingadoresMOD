package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.model.item.ModelTonfa;
import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.client.render.item.GunAnim;
import com.fiskmods.heroes.client.render.item.LiveryItemRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemTonfa (1.7.10): tonfa dual com estado de giro por
 * lado (TonfaState: bits 1=LEFT e 2=RIGHT de Vars.TONFA_STATE) e progresso
 * de swing do braco espelhado via SWING_PROGRESS.
 */
public enum RenderItemTonfa {
   INSTANCE;

   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tonfa.png");
   private static final ModelTonfa MODEL = new ModelTonfa(ModelTonfa.createBodyLayer().bakeRoot());

   public BuiltinItemRenderer renderer() {
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            boolean mirrored = isLeft(context);
            float m = mirrored ? -1.0F : 1.0F;
            pose.pushPose();
            if (mirrored) {
               applyOffhandMirror(pose);
            }
            var entity = holder();
            switch (kind(context)) {
               case FIRST_PERSON -> {
                  compensateHalf(pose);
                  float rot = 1.0F;
                  rotateDeg(pose, m * 85.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 150.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, m * -2.0F, 0.0F, 0.0F, 1.0F);
                  pose.translate(m * 0.05F, 0.1F, -0.75F);
                  rotateDeg(pose, -5.0F, 1.0F, 0.0F, 0.0F);
                  if (entity != null) {
                     rot += swingRotation(entity, mirrored);
                  }
                  rotateDeg(pose, -m * rot, 0.0F, 1.0F, 0.0F);
                  pose.scale(1.4F, 1.4F, 1.4F);
                  renderTonfa(pose, buffers, light, overlay, stack, entity);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  float rot = 1.0F;
                  rotateDeg(pose, m * 85.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 142.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, m * -2.0F, 0.0F, 0.0F, 1.0F);
                  pose.translate(m * 0.05F, 0.4F, -0.725F);
                  if (entity != null) {
                     rot += swingRotation(entity, mirrored);
                  }
                  rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
                  rotateDeg(pose, -m * rot, 0.0F, 1.0F, 0.0F);
                  pose.scale(-1.2F, -1.2F, -1.2F);
                  renderTonfa(pose, buffers, light, overlay, stack, entity);
               }
               case GUI -> {
                  guiSetup(pose);
                  boolean dual = IDualItem.test(stack);
                  if (dual) {
                     float s = 1.7F;
                     rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
                     pose.translate(0.0F, -0.05F, -0.2F);
                     pose.pushPose();
                     pose.translate(0.4F, 0.0F, 0.0F);
                     pose.scale(s, -s, -s);
                     renderTonfa(pose, buffers, light, overlay, stack, entity);
                     pose.popPose();
                     pose.translate(-0.4F, 0.0F, 0.0F);
                     pose.scale(s, -s, -s);
                     renderTonfa(pose, buffers, light, overlay, stack, entity);
                  } else {
                     float s = 2.2F;
                     rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
                     pose.translate(0.0F, -0.1F, -0.25F);
                     pose.scale(s, -s, -s);
                     renderTonfa(pose, buffers, light, overlay, stack, entity);
                  }
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  boolean dual = IDualItem.test(stack);
                  float s = 1.8F;
                  if (dual) {
                     rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
                     pose.pushPose();
                     pose.translate(0.25F, 0.0F, -0.2F);
                     pose.scale(s, -s, -s);
                     renderTonfa(pose, buffers, light, overlay, stack, entity);
                     pose.popPose();
                     pose.translate(-0.25F, 0.0F, -0.2F);
                     pose.scale(s, -s, -s);
                     renderTonfa(pose, buffers, light, overlay, stack, entity);
                  } else {
                     rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
                     pose.translate(0.0F, 0.0F, -0.2F);
                     pose.scale(s, -s, -s);
                     renderTonfa(pose, buffers, light, overlay, stack, entity);
                  }
               }
            }
            pose.popPose();
         }

         /** Fiel: calculo do rot de giro (swing + TonfaState) do original. */
         private float swingRotation(net.minecraft.world.entity.LivingEntity entity, boolean mirrored) {
            float partial = Minecraft.getInstance().getFrameTime();
            float f = mirrored ? GunAnim.getSwingProgress(entity, partial) : entity.getAttackAnim(partial);
            if (f == 0.0F && (mirrored ? !Vars.IS_SWING_IN_PROGRESS.get(entity) : !entity.swinging)) {
               f = 1.0F;
            }
            f = Math.min(f * 1.5F, 1.0F);
            int bit = mirrored ? 1 : 2;
            if ((Vars.TONFA_STATE.get(entity) & bit) == bit) {
               f--;
            }
            return f * 180.0F;
         }

         private void renderTonfa(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity) {
            RenderItemTonfa.renderTonfa(pose, buffers, light, overlay, stack, entity);
         }
      };
   }

   public static void renderTonfa(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity) {
      LiveryItemRenderer.render(pose, buffers, light, overlay, entity, stack, LiveryItemRenderer.TONFA, TEXTURE,
         (consumer, l) -> MODEL.render(pose, consumer, l, overlay, -1));
   }
}

package com.fiskmods.heroes.client.render.item.weapon;

import com.fiskmods.heroes.client.GunEffectManager;
import com.fiskmods.heroes.client.model.item.ModelBeretta93R;
import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.client.render.item.GunAnim;
import com.fiskmods.heroes.client.render.item.LiveryItemRenderer;
import com.fiskmods.heroes.client.render.item.MuzzleFlash;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.util.FiskMath;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemBeretta93R (1.7.10): pistola dual com recoil,
 * mira/mira de arco (aim/scope), animacao de recarga e flash de cano.
 * NOTA: o portador em terceira pessoa no 1.21.1 nao e fornecido ao
 * renderer (aproximacao pelo jogador local, ver BuiltinItemRenderer).
 */
public enum RenderItemBeretta93R {
   INSTANCE;

   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/beretta_93r.png");
   private static final ModelBeretta93R MODEL = new ModelBeretta93R(ModelBeretta93R.createBodyLayer().bakeRoot());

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
                  SplitShort side = mirrored ? SplitShort.LEFT : SplitShort.RIGHT;
                  GunEffectManager.GunEffectTimers t = GunEffectManager.getTimers(entity);
                  float flash = t.getFlash(entity, side);
                  float recoil = t.getRecoil(entity, side);
                  float f = FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity));
                  float scope = FiskMath.curve(Vars.SCOPE_TIMER.interpolate(entity));
                  float s = 1.17F;
                  pose.translate(m * (0.8F - f * 0.1F - scope * 0.05F), 0.4F + f * 0.2F + scope * 0.15F, 0.1F - f * 0.5F - scope * 0.537F);
                  rotateDeg(pose, m * 190.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, m * (110.0F - f * 15.0F + scope * 0.5F), 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, -10.0F - f * 5.0F, 1.0F, 0.0F, 0.0F);
                  if (scope > 0.0F) {
                     rotateDeg(pose, m * -scope * 1.5F, 0.0F, 0.0F, 1.0F);
                  }
                  GunAnim.applyItemAnimations(pose, Vars.RELOAD_TIMER.interpolate(entity), recoil, true);
                  pose.pushPose();
                  applyRecoil(pose, recoil, 0.0F, m);
                  pose.scale(s, s, s);
                  RenderItemBeretta93R.renderGun(pose, buffers, light, overlay, stack, entity, flash);
                  pose.popPose();
                  pose.scale(s, s, s);
                  renderMuzzle(pose, buffers, stack, flash);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  SplitShort side = mirrored ? SplitShort.LEFT : SplitShort.RIGHT;
                  GunEffectManager.GunEffectTimers t = GunEffectManager.getTimers(entity);
                  float flash = t.getFlash(entity, side);
                  float recoil = t.getRecoil(entity, side);
                  float f = FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity));
                  float s = 1.26F;
                  rotateDeg(pose, m * 195.0F, 0.0F, 0.0F, 1.0F);
                  rotateDeg(pose, m * 168.0F, 0.0F, 1.0F, 0.0F);
                  rotateDeg(pose, 15.0F - (mirrored ? 10.0F * f : 0.0F), 1.0F, 0.0F, 0.0F);
                  pose.translate(m * 0.43F, -0.0675F, 0.025F);
                  GunAnim.applyItemAnimations(pose, Vars.RELOAD_TIMER.interpolate(entity), recoil, false);
                  pose.scale(s, s, s);
                  RenderItemBeretta93R.renderGun(pose, buffers, light, overlay, stack, entity, flash);
                  renderMuzzle(pose, buffers, stack, flash);
               }
               case GUI -> {
                  guiSetup(pose);
                  boolean dual = IDualItem.test(stack);
                  if (dual) {
                     float s = 1.5F;
                     pose.translate(-0.1F, -0.15F, 0.0F);
                     rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
                     pose.scale(s, -s, -s);
                     RenderItemBeretta93R.renderGun(pose, buffers, light, overlay, stack, entity, 0.0F);
                     pose.translate(-0.7F / s, 0.0F, 0.0F);
                     RenderItemBeretta93R.renderGun(pose, buffers, light, overlay, stack, entity, 0.0F);
                  } else {
                     float s = 1.8F;
                     pose.translate(0.25F, 0.1F, 0.0F);
                     rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
                     pose.scale(s, -s, -s);
                     RenderItemBeretta93R.renderGun(pose, buffers, light, overlay, stack, entity, 0.0F);
                  }
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  boolean dual = IDualItem.test(stack);
                  float s = 1.15F;
                  if (dual) {
                     pose.translate(0.2F, 0.1F, -0.2F);
                     pose.scale(s, -s, -s);
                     RenderItemBeretta93R.renderGun(pose, buffers, light, overlay, stack, entity, 0.0F);
                     pose.translate(-0.4F / s, 0.0F, 0.0F);
                     RenderItemBeretta93R.renderGun(pose, buffers, light, overlay, stack, entity, 0.0F);
                  } else {
                     pose.translate(0.0F, 0.1F, -0.2F);
                     pose.scale(s, -s, -s);
                     RenderItemBeretta93R.renderGun(pose, buffers, light, overlay, stack, entity, 0.0F);
                  }
               }
            }
            pose.popPose();
         }

         /** Fiel: renderMuzzleFlash(stack, flash) do original (callback de pose da Beretta). */
         private void renderMuzzle(PoseStack pose, MultiBufferSource buffers, ItemStack stack, float flash) {
            pose.pushPose();
            float f = 0.0625F;
            pose.translate(0.0F, -1.3F * f, -10.2F * f);
            rotateDeg(pose, 90.0F, 1.0F, 0.0F, 0.0F);
            MuzzleFlash.renderMuzzleFlash(pose, buffers, stack, 1.0F - flash, f);
            pose.popPose();
         }
      };
   }

   /** Fiel: applyRecoil(recoil, scope, m) do original. */
   public static void applyRecoil(PoseStack pose, float recoil, float scope, float m) {
      if (recoil > 0.0F) {
         float f = 1.0F - scope * 0.4F;
         BuiltinItemRenderer.rotateDeg(pose, -recoil * (20.0F - scope * 7.0F), 1.0F, 0.0F, 0.0F);
         pose.translate(
            m * 0.02F * recoil * (1.0F - scope),
            -0.02F * recoil * f,
            (Mth.sin((float)(Math.PI * recoil)) * 0.1F - recoil * 0.15F) * f
         );
      }
   }

   public static void renderGun(PoseStack pose, MultiBufferSource buffers, int light, int overlay, ItemStack stack, net.minecraft.world.entity.Entity entity, float flash) {
      LiveryItemRenderer.render(pose, buffers, light, overlay, entity, stack, LiveryItemRenderer.BERETTA_93R, TEXTURE,
         (consumer, l) -> MODEL.render(pose, consumer, l, overlay, -1, flash, 0.0F));
   }
}

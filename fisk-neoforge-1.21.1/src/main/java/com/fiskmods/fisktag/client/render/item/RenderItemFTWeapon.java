package com.fiskmods.fisktag.client.render.item;

import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.HoldingPose;
import com.fiskmods.heroes.client.GunEffectManager;
import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.EntityDisplayStandBaseClient;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemFTWeapon (1.7.10, enum IDualItemRenderer) para o
 * BuiltinItemRenderer do NeoForge 1.21.1 (molde RenderItemSword/RenderItemChronosRifle):
 * os transforms GL do original viram PoseStack, os tipos EQUIPPED_FIRST_PERSON,
 * EQUIPPED, INVENTORY e ENTITY viram FIRST_PERSON, THIRD_PERSON, GUI e ENTITY
 * (kind()) e o renderType passado ao JS segue o nome do ItemRenderType original.
 *
 * <p>NOTA (1.21.1): o ramo EQUIPPED_SUIT nao tem equivalente builtin (camada de
 * render do jogador) e fica adiado para esse lote — a pose do braco ja e
 * aplicada por ItemFTWeapon.applyItemAnimations (F9e). O portador vem de
 * holder() (jogador local), como nos demais renderers de item do port
 * (renderByItem nao fornece a entidade). O espelhamento de mao esquerda segue
 * o m do original; o 1.21.1 tambem aplica o flip do ItemTransform — conferir
 * em revisao visual.</p>
 */
public enum RenderItemFTWeapon {
   INSTANCE;

   /**
    * Renderer builtin do item (registro em ItemClientRenderers). Como no
    * original (handleRenderType), sem arma ou sem renderer JS o jogo desenha
    * o sprite do item (renderSpriteFallback).
    */
   public BuiltinItemRenderer renderer() {
      RenderItemFTWeapon self = this;
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            FiskTagWeapon weapon = ItemFTWeapon.get(stack);
            WeaponRenderer renderer = weapon != null ? WeaponRenderer.get(weapon) : null;
            if (renderer == null) {
               renderSpriteFallback(stack, context, pose, buffers, light, overlay);
               return;
            }

            LivingEntity entity = holder();
            boolean mirrored = isLeft(context);
            float m = mirrored ? -1.0F : 1.0F;
            pose.pushPose();
            switch (kind(context)) {
               case FIRST_PERSON -> self.renderFirstPerson(pose, buffers, light, overlay, entity, stack, weapon, renderer, m, mirrored);
               case THIRD_PERSON -> self.renderEquipped(pose, buffers, light, overlay, entity, stack, weapon, renderer, m, mirrored);
               case GUI -> self.renderInventory(pose, buffers, light, overlay, entity, stack, weapon, renderer);
               case ENTITY -> self.renderEntity(pose, buffers, light, overlay, entity, stack, weapon, renderer);
            }
            pose.popPose();
         }
      };
   }

   // fiel: EQUIPPED_FIRST_PERSON do original
   private void renderFirstPerson(PoseStack pose, MultiBufferSource buffers, int light, int overlay, LivingEntity entity, ItemStack stack, FiskTagWeapon weapon, WeaponRenderer renderer, float m, boolean mirrored) {
      float aiming = FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity));
      float scope = Vars.SCOPE_TIMER.interpolate(entity);
      float cs = 0.0F;
      if (scope > 0.0F) {
         cs = 1.0F - Mth.cos(scope * (float)Math.PI / 2.0F);
         scope = Mth.sin(scope * (float)Math.PI / 2.0F);
      }

      BuiltinItemRenderer.compensateHalf(pose);
      if (weapon.holdingPose == HoldingPose.DOUBLE) {
         pose.translate(0.6F + aiming * (-0.05F - scope * 1.525F), 0.2F + aiming * (0.1F - scope * 0.2F), -0.5F + aiming * (0.1F - scope * 0.6925F));
         BuiltinItemRenderer.rotateDeg(pose, -10.0F + aiming * (5.0F + scope * 6.0F), 1.0F, 0.0F, 0.0F);
         BuiltinItemRenderer.rotateDeg(pose, 200.0F + aiming * (5.0F - scope * 10.0F), 0.0F, 0.0F, 1.0F);
         BuiltinItemRenderer.rotateDeg(pose, 50.0F + aiming * (50.0F - scope * 5.0F), 0.0F, 1.0F, 0.0F);
         pose.translate(0.0F, scope * 0.2F, -scope * 1.2F);
      } else {
         pose.translate(m * (0.8F - aiming * 0.1F - scope * 0.05F), 0.3F + aiming * 0.2F + scope * 0.15F, 0.1F - aiming * 0.5F - scope * 0.537F);
         BuiltinItemRenderer.rotateDeg(pose, m * 190.0F, 0.0F, 0.0F, 1.0F);
         BuiltinItemRenderer.rotateDeg(pose, m * (110.0F - aiming * 15.0F + scope * 0.5F), 0.0F, 1.0F, 0.0F);
         BuiltinItemRenderer.rotateDeg(pose, -10.0F - aiming * 5.0F, 1.0F, 0.0F, 0.0F);
         if (scope > 0.0F) {
            BuiltinItemRenderer.rotateDeg(pose, m * -scope * 1.5F, 0.0F, 0.0F, 1.0F);
         }
      }

      float recoil = GunEffectManager.getTimers(entity).getRecoil(entity, mirrored ? SplitShort.LEFT : SplitShort.RIGHT);
      renderer.render(entity, stack, weapon, "EQUIPPED_FIRST_PERSON", cs, recoil, mirrored, pose, buffers, light, overlay);
   }

   // fiel: EQUIPPED do original
   private void renderEquipped(PoseStack pose, MultiBufferSource buffers, int light, int overlay, LivingEntity entity, ItemStack stack, FiskTagWeapon weapon, WeaponRenderer renderer, float m, boolean mirrored) {
      float aiming = FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity));
      float scale = 1.2F;
      BuiltinItemRenderer.compensateHalf(pose);
      if (weapon.holdingPose == HoldingPose.DOUBLE) {
         // fiel: field_70125_A/field_70127_C = rotationPitch/prevRotationPitch -> getXRot/xRotO
         float f = aiming * SHRenderHelper.interpolate(entity.getXRot(), entity.xRotO) / 90.0F;
         boolean flag = entity instanceof EntityDisplayStandBaseClient;
         if (flag) {
            f = 0.0F;
            aiming = 0.0F;
         }

         pose.translate(0.35F, 0.2F, flag ? -0.25F : -0.2F);
         BuiltinItemRenderer.rotateDeg(pose, flag ? 12.0F : 40.0F * (1.0F - aiming), 0.0F, 1.0F, 0.0F);
         BuiltinItemRenderer.rotateDeg(pose, 15.0F, 0.0F, 0.0F, 1.0F);
         BuiltinItemRenderer.rotateDeg(pose, flag ? -190.0F : -195.0F - aiming * 15.0F + Math.max(f - 0.4F, 0.0F) * 60.0F, 1.0F, 0.0F, 0.0F);
      } else {
         BuiltinItemRenderer.rotateDeg(pose, m * 195.0F, 0.0F, 0.0F, 1.0F);
         BuiltinItemRenderer.rotateDeg(pose, m * 168.0F, 0.0F, 1.0F, 0.0F);
         BuiltinItemRenderer.rotateDeg(pose, 15.0F - (mirrored ? 10.0F * aiming : 0.0F), 1.0F, 0.0F, 0.0F);
         pose.translate(m * 0.43F, 0.0F, 0.05F);
      }

      float recoil = GunEffectManager.getTimers(entity).getRecoil(entity, mirrored ? SplitShort.LEFT : SplitShort.RIGHT);
      pose.scale(scale, scale, scale);
      renderer.render(entity, stack, weapon, "EQUIPPED", 0.0F, recoil, mirrored, pose, buffers, light, overlay);
   }

   // fiel: INVENTORY do original (guiSetup + transforms literais, molde RenderItemChronosRifle)
   private void renderInventory(PoseStack pose, MultiBufferSource buffers, int light, int overlay, LivingEntity entity, ItemStack stack, FiskTagWeapon weapon, WeaponRenderer renderer) {
      BuiltinItemRenderer.guiSetup(pose);
      float scale = 0.9F;
      if (weapon.holdingPose == HoldingPose.DOUBLE) {
         pose.translate(-0.1F, -0.5F, -0.5F);
         BuiltinItemRenderer.rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
         BuiltinItemRenderer.rotateDeg(pose, 90.0F, 0.0F, 1.0F, 0.0F);
         pose.scale(scale, scale, scale);
      } else if (weapon.holdingPose == HoldingPose.DUAL) {
         pose.translate(-0.15F, -0.35F, -0.1F);
         BuiltinItemRenderer.rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
         pose.scale(scale, -scale, -scale);
         pose.pushPose();
         renderer.render(entity, stack, weapon, "INVENTORY", 0.0F, 0.0F, true, pose, buffers, light, overlay);
         pose.popPose();
         pose.translate(-0.7F / scale, 0.0F, 0.0F);
      } else {
         pose.translate(-0.15F, -0.45F, -0.5F);
         BuiltinItemRenderer.rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
         pose.scale(scale, -scale, -scale);
      }

      renderer.render(entity, stack, weapon, "INVENTORY", 0.0F, 0.0F, false, pose, buffers, light, overlay);
   }

   // fiel: ENTITY do original
   private void renderEntity(PoseStack pose, MultiBufferSource buffers, int light, int overlay, LivingEntity entity, ItemStack stack, FiskTagWeapon weapon, WeaponRenderer renderer) {
      BuiltinItemRenderer.compensateHalf(pose);
      if (weapon.holdingPose == HoldingPose.DOUBLE) {
         pose.translate(0.0F, -0.05F, -0.5F);
         BuiltinItemRenderer.rotateDeg(pose, 180.0F, 1.0F, 0.0F, 0.0F);
      } else if (weapon.holdingPose == HoldingPose.DUAL) {
         pose.translate(0.2F, 0.0F, -0.2F);
         pose.scale(1.0F, -1.0F, -1.0F);
         pose.pushPose();
         renderer.render(entity, stack, weapon, "ENTITY", 0.0F, 0.0F, true, pose, buffers, light, overlay);
         pose.popPose();
         pose.translate(-0.4F, 0.0F, 0.0F);
      } else {
         pose.translate(0.0F, 0.0F, -0.2F);
         pose.scale(1.0F, -1.0F, -1.0F);
      }

      renderer.render(entity, stack, weapon, "ENTITY", 0.0F, 0.0F, false, pose, buffers, light, overlay);
   }
}

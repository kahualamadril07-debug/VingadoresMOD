package com.fiskmods.fisktag.client.render.item;

import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.HoldingPose;
import com.fiskmods.heroes.client.GunEffectManager;
import com.fiskmods.heroes.client.render.item.weapon.IDualItemRenderer;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.EntityDisplayStandBaseClient;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHEnumHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public enum RenderItemFTWeapon implements IDualItemRenderer {
   INSTANCE;

   RenderItemFTWeapon() {
   }

   @Override
   public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
      return WeaponRenderer.get(ItemFTWeapon.get(stack)) != null;
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
      return type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY;
   }

   @Override
   public void renderItem(ItemRenderType type, ItemStack stack, LivingEntity entity, boolean mirrored, float m, Object... data) {
      FiskTagWeapon weapon = ItemFTWeapon.get(stack);
      WeaponRenderer renderer;
      if (weapon != null && (renderer = WeaponRenderer.get(weapon)) != null) {
         GL11.glDisable(2884);
         if (type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
            float aiming = FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity));
            float scope = Vars.SCOPE_TIMER.interpolate(entity);
            float cs = 0.0F;
            if (scope > 0.0F) {
               cs = 1.0F - Mth.cos(scope * (float) Math.PI / 2.0F);
               scope = Mth.sin(scope * (float) Math.PI / 2.0F);
            }

            if (weapon.holdingPose == HoldingPose.DOUBLE) {
               GL11.glTranslatef(0.6F + aiming * (-0.05F - scope * 1.525F), 0.2F + aiming * (0.1F - scope * 0.2F), -0.5F + aiming * (0.1F - scope * 0.6925F));
               GL11.glRotatef(-10.0F + aiming * (5.0F + scope * 6.0F), 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(200.0F + aiming * (5.0F - scope * 10.0F), 0.0F, 0.0F, 1.0F);
               GL11.glRotatef(50.0F + aiming * (50.0F - scope * 5.0F), 0.0F, 1.0F, 0.0F);
               GL11.glTranslatef(0.0F, scope * 0.2F, -scope * 1.2F);
            } else {
               GL11.glTranslatef(m * (0.8F - aiming * 0.1F - scope * 0.05F), 0.3F + aiming * 0.2F + scope * 0.15F, 0.1F - aiming * 0.5F - scope * 0.537F);
               GL11.glRotatef(m * 190.0F, 0.0F, 0.0F, 1.0F);
               GL11.glRotatef(m * (110.0F - aiming * 15.0F + scope * 0.5F), 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(-10.0F - aiming * 5.0F, 1.0F, 0.0F, 0.0F);
               if (scope > 0.0F) {
                  GL11.glRotatef(m * -scope * 1.5F, 0.0F, 0.0F, 1.0F);
               }
            }

            GunEffectManager.GunEffectTimers t = GunEffectManager.getTimers(entity);
            float recoil = t.getRecoil(entity, mirrored ? SplitShort.LEFT : SplitShort.RIGHT);
            renderer.render(entity, stack, weapon, type, cs, recoil, mirrored);
         } else if (type == ItemRenderType.EQUIPPED) {
            float aiming = FiskMath.curve(Vars.AIMING_TIMER.interpolate(entity));
            float scale = 1.2F;
            if (weapon.holdingPose == HoldingPose.DOUBLE) {
               float f = aiming * SHRenderHelper.interpolate(entity.rotationPitch, entity.prevRotationPitch) / 90.0F;
               boolean flag = entity instanceof EntityDisplayStandBaseClient;
               if (flag) {
                  f = 0.0F;
                  aiming = 0.0F;
               }

               GL11.glTranslatef(0.35F, 0.2F, flag ? -0.25F : -0.2F);
               GL11.glRotatef(flag ? 12.0F : 40.0F * (1.0F - aiming), 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(15.0F, 0.0F, 0.0F, 1.0F);
               GL11.glRotatef(flag ? -190.0F : -195.0F - aiming * 15.0F + Math.max(f - 0.4F, 0.0F) * 60.0F, 1.0F, 0.0F, 0.0F);
            } else {
               GL11.glRotatef(m * 195.0F, 0.0F, 0.0F, 1.0F);
               GL11.glRotatef(m * 168.0F, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(15.0F - (mirrored ? 10.0F * aiming : 0.0F), 1.0F, 0.0F, 0.0F);
               GL11.glTranslatef(m * 0.43F, 0.0F, 0.05F);
            }

            GunEffectManager.GunEffectTimers t = GunEffectManager.getTimers(entity);
            float recoil = t.getRecoil(entity, mirrored ? SplitShort.LEFT : SplitShort.RIGHT);
            GL11.glScalef(scale, scale, scale);
            renderer.render(entity, stack, weapon, type, 0.0F, recoil, mirrored);
         } else if (type == ItemRenderType.INVENTORY) {
            float scale = 0.9F;
            if (weapon.holdingPose == HoldingPose.DOUBLE) {
               GL11.glTranslatef(-0.1F, -0.5F, -0.5F);
               GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
               GL11.glScalef(scale, scale, scale);
            } else if (weapon.holdingPose == HoldingPose.DUAL) {
               GL11.glTranslatef(-0.15F, -0.35F, -0.1F);
               GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
               GL11.glScalef(scale, -scale, -scale);
               GL11.glPushMatrix();
               renderer.render(entity, stack, weapon, type, 0.0F, 0.0F, true);
               GL11.glPopMatrix();
               GL11.glTranslatef(-0.7F / scale, 0.0F, 0.0F);
            } else {
               GL11.glTranslatef(-0.15F, -0.45F, -0.5F);
               GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
               GL11.glScalef(scale, -scale, -scale);
            }

            renderer.render(entity, stack, weapon, type, 0.0F, 0.0F, false);
         } else if (type == ItemRenderType.ENTITY) {
            if (weapon.holdingPose == HoldingPose.DOUBLE) {
               GL11.glTranslatef(0.0F, -0.05F, -0.5F);
               GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
            } else if (weapon.holdingPose == HoldingPose.DUAL) {
               GL11.glTranslatef(0.2F, 0.0F, -0.2F);
               GL11.glScalef(1.0F, -1.0F, -1.0F);
               GL11.glPushMatrix();
               renderer.render(entity, stack, weapon, type, 0.0F, 0.0F, true);
               GL11.glPopMatrix();
               GL11.glTranslatef(-0.4F, 0.0F, 0.0F);
            } else {
               GL11.glTranslatef(0.0F, 0.0F, -0.2F);
               GL11.glScalef(1.0F, -1.0F, -1.0F);
            }

            renderer.render(entity, stack, weapon, type, 0.0F, 0.0F, false);
         } else if (type == SHEnumHelper.EQUIPPED_SUIT) {
            renderer.render(entity, stack, weapon, type, 0.0F, 0.0F, false);
         }

         GL11.glEnable(2884);
      }
   }
}

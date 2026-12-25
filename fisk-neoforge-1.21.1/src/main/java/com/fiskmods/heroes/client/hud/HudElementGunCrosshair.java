package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Port fiel de HudElementGunCrosshair (1.7.10): mira dinamica da arma; retorna false
 * para cancelar a mira vanilla. Primeiro frame apenas.
 * Adaptacao 1.21.1: field_74319_N (booleano 1.7.10 sem equivalente direto) tratado como
 * falso; blend customizado via RenderSystem.blendFunc; pose via GuiGraphics.
 */
public class HudElementGunCrosshair extends HudElement {
   private float offset;
   private float prevOffset;

   public HudElementGunCrosshair(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.CROSSHAIRS
         && this.mc.options.getCameraType().isFirstPerson()
         && !this.mc.options.hideGui) {
         float zoom = SHRenderHelper.interpolate(this.offset, this.prevOffset);
         if (zoom > -3.0F) {
            ItemStack stack = this.mc.player.getMainHandItem();
            HitResult rayTrace = null;
            if (!stack.isEmpty() && stack.getItem() instanceof IGun) {
               IGun stats = (IGun)stack.getItem();
               Bullet bullet = IGun.getBulletType(stack);
               float range = stats.getRange(stack, this.mc.player);
               if (bullet != null) {
                  range *= bullet.getRange();
               }

               rayTrace = Raytrace.rayTrace(this.mc.player, range, 0, 1.0F);
            }

            Entity hitEntity = rayTrace instanceof EntityHitResult ehr ? ehr.getEntity() : null;
            if (hitEntity != null && !hitEntity.is(this.mc.player)) {
               this.glColor(1.0F, 0.2F, 0.2F, 0.8F);
               RenderSystem.blendFunc(770, 771);
            } else {
               RenderSystem.blendFunc(775, 769);
            }

            this.bindTexture(ICONS);
            this.graphics.pose().pushPose();
            RenderSystem.enableBlend();
            this.graphics.pose().translate(width / 2 - 2.0F, height / 2 - 2.0F, 0.0F);
            this.blit(-5, -5, 15, 219, 15, 15);
            this.graphics.pose().translate(0.0F, -zoom, 0.0F);
            this.blit(0, -5, 5, 219, 5, 5);
            this.graphics.pose().translate(0.0F, zoom * 2.0F, 0.0F);
            this.blit(0, 5, 5, 229, 5, 5);
            this.graphics.pose().translate(-zoom, -zoom, 0.0F);
            this.blit(-5, 0, 0, 224, 5, 5);
            this.graphics.pose().translate(zoom * 2.0F, 0.0F, 0.0F);
            this.blit(5, 0, 10, 224, 5, 5);
            RenderSystem.blendFunc(770, 771);
            RenderSystem.disableBlend();
            this.graphics.pose().popPose();
            this.resetColor();
            return false;
         }
      }

      return true;
   }

   @Override
   public void updateTick() {
      ItemStack stack = this.mc.player.getMainHandItem();
      float target = -3.0F;
      if (!stack.isEmpty() && stack.getItem() instanceof IGun) {
         IGun stats = (IGun)stack.getItem();
         Bullet type = IGun.getBulletType(stack);
         float spread = stats.getSpread(stack, this.mc.player);
         if (IReloadableWeapon.getAmmo(stack) > 0 && type != null) {
            spread /= type.getAccuracy();
         }

         target = spread * 3.5F - 2.0F;
      }

      this.prevOffset = this.offset;
      if (Math.abs((this.offset = this.offset + (target - this.offset) / 3.0F) - target) < 1.0E-6) {
         this.offset = target;
      }
   }
}

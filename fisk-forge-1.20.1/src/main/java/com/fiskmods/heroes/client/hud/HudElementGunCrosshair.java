package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementGunCrosshair extends HudElement {
   private float offset;
   private float prevOffset;

   public HudElementGunCrosshair(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.CROSSHAIRS
         && this.mc.gameSettings.thirdPersonView == 0
         && (!this.mc.gameSettings.showDebugInfo || this.mc.gameSettings.hideGUI)) {
         float zoom = SHRenderHelper.interpolate(this.offset, this.prevOffset);
         if (zoom > -3.0F) {
            ItemStack stack = this.mc.thePlayer.getMainHandItem();
            MovingObjectPosition rayTrace = null;
            if (stack != null && stack.getItem() instanceof IGun) {
               IGun stats = (IGun)stack.getItem();
               Bullet bullet = IGun.getBulletType(stack);
               float range = stats.getRange(stack, this.mc.thePlayer);
               if (bullet != null) {
                  range *= bullet.getRange();
               }

               rayTrace = Raytrace.rayTrace(this.mc.thePlayer, range, 0, 1.0F);
            }

            if (rayTrace != null && rayTrace.entityHit != null && !rayTrace.entityHit.isInvisibleToPlayer(this.mc.thePlayer)) {
               GL11.glColor4f(1.0F, 0.2F, 0.2F, 0.8F);
               OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            } else {
               OpenGlHelper.glBlendFunc(775, 769, 1, 0);
            }

            this.mc.getTextureManager().bindTexture(ICONS);
            GL11.glPushMatrix();
            GL11.glEnable(3042);
            GL11.glTranslatef(width / 2 - 2.0F, height / 2 - 2.0F, 0.0F);
            this.drawTexturedModalRect(-5, -5, 15, 219, 15, 15);
            GL11.glTranslatef(0.0F, -zoom, 0.0F);
            this.drawTexturedModalRect(0, -5, 5, 219, 5, 5);
            GL11.glTranslatef(0.0F, zoom * 2.0F, 0.0F);
            this.drawTexturedModalRect(0, 5, 5, 229, 5, 5);
            GL11.glTranslatef(-zoom, -zoom, 0.0F);
            this.drawTexturedModalRect(-5, 0, 0, 224, 5, 5);
            GL11.glTranslatef(zoom * 2.0F, 0.0F, 0.0F);
            this.drawTexturedModalRect(5, 0, 10, 224, 5, 5);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            GL11.glDisable(3042);
            GL11.glPopMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.getTextureManager().bindTexture(Gui.icons);
            return false;
         }
      }

      return true;
   }

   @Override
   public void tick() {
      ItemStack stack = this.mc.thePlayer.getMainHandItem();
      float target = -3.0F;
      if (stack != null && stack.getItem() instanceof IGun) {
         IGun stats = (IGun)stack.getItem();
         Bullet type = IGun.getBulletType(stack);
         float spread = stats.getSpread(stack, this.mc.thePlayer);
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

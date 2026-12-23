package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

public class HudElementGunCrosshair extends HudElement {
   private float offset;
   private float prevOffset;

   public HudElementGunCrosshair(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.CROSSHAIRS
         && this.mc.field_71474_y.field_74320_O == 0
         && (!this.mc.field_71474_y.field_74330_P || this.mc.field_71474_y.field_74319_N)) {
         float zoom = SHRenderHelper.interpolate(this.offset, this.prevOffset);
         if (zoom > -3.0F) {
            ItemStack stack = this.mc.field_71439_g.func_70694_bm();
            MovingObjectPosition rayTrace = null;
            if (stack != null && stack.func_77973_b() instanceof IGun) {
               IGun stats = (IGun)stack.func_77973_b();
               Bullet bullet = IGun.getBulletType(stack);
               float range = stats.getRange(stack, this.mc.field_71439_g);
               if (bullet != null) {
                  range *= bullet.getRange();
               }

               rayTrace = Raytrace.rayTrace(this.mc.field_71439_g, range, 0, 1.0F);
            }

            if (rayTrace != null && rayTrace.field_72308_g != null && !rayTrace.field_72308_g.func_98034_c(this.mc.field_71439_g)) {
               GL11.glColor4f(1.0F, 0.2F, 0.2F, 0.8F);
               OpenGlHelper.func_148821_a(770, 771, 1, 0);
            } else {
               OpenGlHelper.func_148821_a(775, 769, 1, 0);
            }

            this.mc.func_110434_K().func_110577_a(ICONS);
            GL11.glPushMatrix();
            GL11.glEnable(3042);
            GL11.glTranslatef(width / 2 - 2.0F, height / 2 - 2.0F, 0.0F);
            this.func_73729_b(-5, -5, 15, 219, 15, 15);
            GL11.glTranslatef(0.0F, -zoom, 0.0F);
            this.func_73729_b(0, -5, 5, 219, 5, 5);
            GL11.glTranslatef(0.0F, zoom * 2.0F, 0.0F);
            this.func_73729_b(0, 5, 5, 229, 5, 5);
            GL11.glTranslatef(-zoom, -zoom, 0.0F);
            this.func_73729_b(-5, 0, 0, 224, 5, 5);
            GL11.glTranslatef(zoom * 2.0F, 0.0F, 0.0F);
            this.func_73729_b(5, 0, 10, 224, 5, 5);
            OpenGlHelper.func_148821_a(770, 771, 1, 0);
            GL11.glDisable(3042);
            GL11.glPopMatrix();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.func_110434_K().func_110577_a(Gui.field_110324_m);
            return false;
         }
      }

      return true;
   }

   @Override
   public void updateTick() {
      ItemStack stack = this.mc.field_71439_g.func_70694_bm();
      float target = -3.0F;
      if (stack != null && stack.func_77973_b() instanceof IGun) {
         IGun stats = (IGun)stack.func_77973_b();
         Bullet type = IGun.getBulletType(stack);
         float spread = stats.getSpread(stack, this.mc.field_71439_g);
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

package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.client.render.weapon.WeaponCrosshair;
import com.fiskmods.fisktag.client.render.weapon.WeaponOverlay;
import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.proxy.ClientProxyFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.GunEffectManager;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

public class HudElementWeaponOverlay extends HudElement {
   private float offset;
   private float prevOffset;

   public HudElementWeaponOverlay(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      ItemStack stack = this.mc.field_71439_g.func_70694_bm();
      if ((type == ElementType.ALL || type == ElementType.HELMET || type == ElementType.CROSSHAIRS)
         && stack != null
         && stack.func_77973_b() instanceof ItemFTWeapon) {
         if (this.mc.field_71474_y.field_74320_O != 0) {
            return type != ElementType.CROSSHAIRS || !FTHelper.isFiskTagActive(this.mc.field_71441_e);
         }

         FiskTagWeapon weapon = ItemFTWeapon.get(stack);
         WeaponRenderer renderer = WeaponRenderer.get(weapon);
         if (renderer == null) {
            return true;
         }

         if (type == ElementType.ALL) {
            GunEffectManager.GunEffectTimers t = GunEffectManager.getTimers(this.mc.field_71439_g);
            float recoil = t.getRecoil(this.mc.field_71439_g, SplitShort.RIGHT);
            float scope = Vars.SCOPE_TIMER.interpolate(this.mc.field_71439_g);
            renderer.setupRender(this.mc.field_71439_g, GLProxy.NULL, "HUD", scope, recoil, false);
         } else if (type == ElementType.HELMET && !renderer.getOverlays().isEmpty()) {
            Runnable draw = this.drawFromAspectRatio(width, height);

            for (WeaponOverlay overlay : renderer.getOverlays()) {
               ResourceLocation texture = renderer.getResource(this.mc.field_71439_g, stack, overlay.texture.get(0));
               if (texture != null) {
                  GL11.glDepthMask(false);
                  GL11.glDisable(2929);
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, overlay.opacity);
                  this.setupAlpha();
                  this.mc.func_110434_K().func_110577_a(texture);
                  draw.run();
                  this.finishAlpha();
                  GL11.glEnable(2929);
                  GL11.glDepthMask(true);
               }
            }
         } else if (type == ElementType.CROSSHAIRS) {
            WeaponCrosshair c = renderer.getCrosshair();
            float f = c.opacity * (1.0F - Math.max(GuiSelectWeapon.INSTANCE.getOpenTimer(), ClientProxyFT.GUI_OVERLAY.hudScoreboard.getOpenTimer()));
            if (!c.texture.isModified() && f >= 1.0F) {
               return true;
            }

            if (f <= 0.0F) {
               return false;
            }

            this.setupAlpha();
            OpenGlHelper.func_148821_a(775, 769, 1, 0);
            if (Vars.RECOIL.get(this.mc.field_71439_g) > 0.0F
               || Vars.RELOAD_TIMER.get(this.mc.field_71439_g) > 0.0F
               || weapon.isOutOfAmmo(this.mc.field_71439_g, stack)) {
               f *= 0.3F;
            }

            GL11.glColor4f(f, f, f, 1.0F);
            ResourceLocation texture = renderer.getResource(this.mc.field_71439_g, stack, c.texture.get(0));
            if (texture != null && c.width > 0 && c.height > 0) {
               this.mc.func_110434_K().func_110577_a(texture);
               renderer.drawCrosshair(width / 2, height / 2, this.field_73735_i, SHRenderHelper.interpolate(this.offset, this.prevOffset));
            }

            OpenGlHelper.func_148821_a(770, 771, 1, 0);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.finishAlpha();
            return false;
         }
      }

      return true;
   }

   private Runnable drawFromAspectRatio(int width, int height) {
      Tessellator tessellator = Tessellator.field_78398_a;
      double w = 16.0;
      double h = 9.0;
      double scaleX = w / (width < 0 ? w : width);
      double scaleY = h / (height < 0 ? h : height);
      double scale = 1.0 / Math.min(scaleX, scaleY);
      w *= scale;
      h *= scale;
      double minX = (width - w) / 2.0;
      double minY = (height - h) / 2.0;
      double maxX = minX + w;
      double maxY = minY + h;
      return () -> {
         tessellator.func_78382_b();
         tessellator.func_78374_a(minX, maxY, -90.0, 0.0, 1.0);
         tessellator.func_78374_a(maxX, maxY, -90.0, 1.0, 1.0);
         tessellator.func_78374_a(maxX, minY, -90.0, 1.0, 0.0);
         tessellator.func_78374_a(minX, minY, -90.0, 0.0, 0.0);
         tessellator.func_78381_a();
      };
   }

   @Override
   public void updateTick() {
      if (!this.mc.func_147113_T()) {
         ItemStack stack = this.mc.field_71439_g.func_70694_bm();
         float target = 0.0F;
         WeaponRenderer renderer;
         FiskTagWeapon weapon;
         if (stack != null && (weapon = ItemFTWeapon.get(stack)) != null && (renderer = WeaponRenderer.get(weapon)) != null) {
            WeaponCrosshair c = renderer.getCrosshair();
            float f = weapon.spread.get(this.mc.field_71439_g);
            target = c.baseDistance + (f < 1.0F ? -c.compressionDistance * (1.0F - f) : c.dilationDistance * (f - 1.0F));
         }

         this.prevOffset = this.offset;
         if (Math.abs((this.offset = this.offset + (target - this.offset) / 3.0F) - target) < 1.0E-6) {
            this.offset = target;
         }
      }
   }
}

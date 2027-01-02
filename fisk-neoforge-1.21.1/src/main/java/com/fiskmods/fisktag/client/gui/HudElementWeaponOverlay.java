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
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de HudElementWeaponOverlay (fisktag 1.7.10): overlays/mira de arma no HUD.
 * NOTA (1.21.1): o tipo ALL do dispatch 1.7 chega via postRender(ALL); o GLProxy.NULL
 * do original (sem equivalentes GL no port) vira um GLProxy sobre PoseStack temporário;
 * os overlays de tela cheia usam blit esticado com a mesma matemática de aspect do
 * original (textura assumida 256x256, como no quad UV 0..1 original).
 */
public class HudElementWeaponOverlay extends HudElement {
   private float offset;
   private float prevOffset;

   public HudElementWeaponOverlay(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      ItemStack stack = this.mc.player.getMainHandItem();
      if ((type == ElementType.HELMET || type == ElementType.CROSSHAIRS)
         && stack != null
         && stack.getItem() instanceof ItemFTWeapon) {
         if (this.mc.options.getCameraType() != CameraType.FIRST_PERSON) {
            return type != ElementType.CROSSHAIRS || !FTHelper.isFiskTagActive(this.mc.level);
         }

         FiskTagWeapon weapon = ItemFTWeapon.get(stack);
         WeaponRenderer renderer = WeaponRenderer.get(weapon);
         if (renderer == null) {
            return true;
         }

         if (type == ElementType.HELMET && !renderer.getOverlays().isEmpty()) {
            double w = 16.0;
            double h = 9.0;
            double scaleX = w / (width < 0 ? w : width);
            double scaleY = h / (height < 0 ? h : height);
            double scale = 1.0 / Math.min(scaleX, scaleY);
            w *= scale;
            h *= scale;
            int minX = (int)((width - w) / 2.0);
            int minY = (int)((height - h) / 2.0);

            for (WeaponOverlay overlay : renderer.getOverlays()) {
               ResourceLocation texture = renderer.getResource(this.mc.player, stack, overlay.texture.get(0));
               if (texture != null) {
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, overlay.opacity);
                  this.setupAlpha();
                  this.graphics.blit(texture, minX, minY, (int)w, (int)h, 0.0F, 0.0F, 256, 256, 256, 256);
                  this.finishAlpha();
                  RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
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
            if (Vars.RECOIL.get(this.mc.player) > 0.0F
               || Vars.RELOAD_TIMER.get(this.mc.player) > 0.0F
               || weapon.isOutOfAmmo(this.mc.player, stack)) {
               f *= 0.3F;
            }

            RenderSystem.setShaderColor(f, f, f, 1.0F);
            ResourceLocation texture = renderer.getResource(this.mc.player, stack, c.texture.get(0));
            if (texture != null && c.width > 0 && c.height > 0) {
               renderer.drawCrosshair(width / 2, height / 2, 0.0F, SHRenderHelper.interpolate(this.offset, this.prevOffset));
            }

            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            this.finishAlpha();
            return false;
         }
      }

      return true;
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type != ElementType.ALL) {
         return;
      }

      ItemStack stack = this.mc.player.getMainHandItem();
      if (stack == null || !(stack.getItem() instanceof ItemFTWeapon)) {
         return;
      }

      if (this.mc.options.getCameraType() != CameraType.FIRST_PERSON) {
         return;
      }

      FiskTagWeapon weapon = ItemFTWeapon.get(stack);
      WeaponRenderer renderer = WeaponRenderer.get(weapon);
      if (renderer == null) {
         return;
      }

      GunEffectManager.GunEffectTimers t = GunEffectManager.getTimers(this.mc.player);
      float recoil = t.getRecoil(this.mc.player, SplitShort.RIGHT);
      float scope = Vars.SCOPE_TIMER.interpolate(this.mc.player);
      renderer.setupRender(this.mc.player, new GLProxy(new PoseStack()), "HUD", scope, recoil, false);
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused()) {
         ItemStack stack = this.mc.player.getMainHandItem();
         float target = 0.0F;
         WeaponRenderer renderer;
         FiskTagWeapon weapon;
         if (stack != null && (weapon = ItemFTWeapon.get(stack)) != null && (renderer = WeaponRenderer.get(weapon)) != null) {
            WeaponCrosshair c = renderer.getCrosshair();
            float f = weapon.spread.get(this.mc.player);
            target = c.baseDistance + (f < 1.0F ? -c.compressionDistance * (1.0F - f) : c.dilationDistance * (f - 1.0F));
         }

         this.prevOffset = this.offset;
         if (Math.abs((this.offset = this.offset + (target - this.offset) / 3.0F) - target) < 1.0E-6) {
            this.offset = target;
         }
      }
   }
}

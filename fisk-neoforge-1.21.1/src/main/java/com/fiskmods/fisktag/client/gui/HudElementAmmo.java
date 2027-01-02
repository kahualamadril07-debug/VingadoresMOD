package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.client.hud.HudElementKeybinds;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de HudElementAmmo (fisktag 1.7.10): contador de munição e prompt de recarga.
 * NOTA (1.21.1): as balas em paralelogramo, o flash de tiro aditivo e o anel de recarga
 * em sextante do Tessellator viram fills/gradientes do GuiGraphics nas mesmas posições
 * e cores (o flash aditivo é reduzido a um retângulo translúcido).
 */
public class HudElementAmmo extends HudElement {
   private float reloadPrompt;
   private String reloadKey;
   private int prevAmmo = -1;
   private float shootTimer;
   private float prevShootTimer;
   private float reloadTimer;
   private float prevReloadTimer;

   public HudElementAmmo(Minecraft mc) {
      super(mc);
   }

   private static int argb(int rgb, int alpha) {
      return (alpha << 24) | (rgb & 0xFFFFFF);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type != ElementType.HOTBAR || !FTMapData.get(this.mc.level).isActive()) {
         return true;
      }

      if (!FTHelper.isPlaying(this.mc.player)) {
         return true;
      }

      if (this.reloadPrompt > 0.0F) {
         if (this.reloadKey == null) {
            return true;
         }

         String s = ChatFormatting.ITALIC + I18n.get("gui.ingame.reload", this.reloadKey);
         float t = this.mc.player.tickCount + ClientRenderHandler.renderTick;
         int a = Math.max(Math.round(255.0F * this.reloadPrompt * Math.min(0.7F + Mth.sin(t / 5.0F * (float)Math.PI / 2.0F) * 0.3F, 1.0F)), 4) << 24;
         int x = width / 2;
         int y = height / 2 + 50;
         this.setupAlpha();
         this.drawCentered(s, x, y, 16777215 | a);
         this.finishAlpha();
      }

      ItemStack stack = this.mc.player.getMainHandItem();
      FiskTagWeapon weapon;
      if (stack != null && (weapon = ItemFTWeapon.get(stack)) != null) {
         float time = this.mc.player.tickCount + partialTicks;
         boolean usesAmmo = weapon.usesAmmo();
         int ammo = IReloadableWeapon.getAmmo(stack);
         int max = usesAmmo ? weapon.getAmmo().amount : 1;
         int w = 80;
         int h = 20;
         int x = width - w - 20;
         int y = height - h - 18;
         this.setupAlpha();
         this.graphics.fill(x - w, y, x, y + h, argb(0, 50));
         this.graphics.fill(x, y, x + w, y + h, argb(0, 50));
         float cx = x + 20;
         float cy = y + 4;
         float cs = 2.0F - Math.min(max / 20.0F, 1.5F);
         float ch = h - 8;
         int c1 = ScoreTeam.optional(this.mc.player).map(FTTeam::getAmmoColor).orElseGet(() -> {
            WeaponRenderer renderer = WeaponRenderer.get(weapon);
            return renderer != null ? renderer.getBeamColor(this.mc.player) : -1;
         });
         int c2 = SHRenderHelper.getHalfShadowColor(c1);
         float cw;
         if (usesAmmo && !((cw = (w + cs) / max - cs) < 2.0F)) {
            float reload = SHRenderHelper.interpolate(this.reloadTimer, this.prevReloadTimer);
            float shoot = SHRenderHelper.interpolate(this.shootTimer, this.prevShootTimer);
            cx = x + w / 2;

            for (int i = 0; i < max; i++) {
               if (reload > 0.0F && i < ammo) {
                  float f = FiskMath.curve(Mth.clamp((1.0F - reload) * max - i, 0.0F, 1.0F));
                  if (f > 0.0F) {
                     this.graphics.fillGradient((int)(cx - cw - 3.5F), (int)(cy - ch * f + ch), (int)(cx - 3.5F), (int)(cy + ch), argb(c1, Math.round(255.0F * f)), argb(c1, 100));
                  }

                  if (f < 1.0F) {
                     this.graphics.fillGradient((int)(cx - cw - 3.5F), (int)(cy - ch * f + ch), (int)(cx - 3.5F), (int)(cy + ch), argb(c2, 100), argb(c2, 50));
                  }
               } else {
                  boolean filled = i < ammo;
                  if (shoot > 0.0F && i == ammo) {
                     filled = true;
                  }

                  int c = filled ? c1 : c2;
                  this.graphics.fillGradient((int)(cx - cw - 3.5F), (int)cy, (int)(cx - 3.5F), (int)(cy + ch), argb(c, filled ? 255 : 100), argb(c, filled ? 100 : 50));
                  if (shoot > 0.0F && i == ammo) {
                     float f = Mth.sin((float)Math.PI * shoot);
                     this.graphics.fill((int)(cx - cw - 3.5F - f), (int)(cy - f), (int)(cx - 3.5F + f), (int)(cy + ch + f), argb(c1, 18));
                  }
               }

               cx -= cw + cs;
            }
         } else {
            float f = usesAmmo ? (ammo > 0 ? Math.max((float)ammo / max, 1.0F / w) : 0.0F) : 1.0F;
            float reload = SHRenderHelper.interpolate(this.reloadTimer, this.prevReloadTimer);
            if (reload > 1.0F - f && usesAmmo) {
               f = 1.0F - reload;
            }

            cw = w * (1.0F - f);
            cx = x - w / 2;
            if (cw > 0.0F) {
               this.graphics.fillGradient((int)(cx - 3.5F), (int)cy, (int)(cx + cw - 3.5F), (int)(cy + ch), argb(c2, 100), argb(c2, 50));
            }

            if ((cw = w * f) > 0.0F) {
               float shoot = SHRenderHelper.interpolate(this.shootTimer, this.prevShootTimer);
               cx += w * (1.0F - f);
               this.graphics.fillGradient((int)(cx + 3.5F), (int)cy, (int)(cx + cw - 3.5F), (int)(cy + ch), argb(c1, 255), argb(c1, 100));
               if (shoot > 0.0F) {
                  float f0 = Mth.sin((float)Math.PI * shoot);
                  this.graphics.fill((int)(cx - f0), (int)(cy - f0), (int)(cx + cw + f0), (int)(cy + ch + f0), argb(c1, 18));
               }
            }
         }

         float timer = Vars.RELOAD_TIMER.interpolate(this.mc.player);
         if (timer > 0.0F && timer < 1.0F) {
            int corners = 6;
            int curr = Mth.floor(timer * corners);
            float angle = 360.0F / corners;
            float[] r = new float[]{10.0F, 18.0F};
            float x1 = x + w - 10;
            float y1 = y + h / 2;
            float alpha = 1.0F - Math.max(timer * 7.0F - 6.0F, 0.0F);

            for (int i = 0; i <= curr; i++) {
               float rad0 = (float)Math.toRadians(i * angle - 90.0F);
               float rad1 = (float)Math.toRadians((i + 1) * angle - 90.0F);
               float minX = Mth.cos(rad0);
               float maxX = Mth.cos(rad1);
               float minY = Mth.sin(rad0);
               float maxY = Mth.sin(rad1);
               float a = alpha;
               if (i == curr) {
                  float f = FiskMath.curve(FiskMath.animate(timer * corners, 1.0F, curr));
                  maxX = FiskMath.lerp(minX, maxX, f);
                  maxY = FiskMath.lerp(minY, maxY, f);
                  a = alpha * f * f;
               }

               float mx = (minX + maxX) / 2.0F;
               float my = (minY + maxY) / 2.0F;
               float rm = (r[0] + r[1]) / 2.0F;
               this.graphics.fill((int)(x1 + mx * rm) - 1, (int)(y1 + my * rm) - 1, (int)(x1 + mx * rm) + 2, (int)(y1 + my * rm) + 2, argb(-1, Math.round(255.0F * a)));
            }
         }

         this.finishAlpha();
         String s = usesAmmo ? ammo + ChatFormatting.DARK_GRAY.toString() + "/" + ChatFormatting.GRAY + max : "\u221e";
         this.drawString(s, x - w / 2 - 10 - this.stringWidth(s), (int)cy + 2, ammo == 0 && usesAmmo ? 12263456 : c1);
         return true;
      } else {
         return true;
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused()) {
         this.prevShootTimer = this.shootTimer;
         this.prevReloadTimer = this.reloadTimer;
         ItemStack stack = this.mc.player.getMainHandItem();
         boolean flag = false;
         FiskTagWeapon weapon;
         if (stack != null && (weapon = ItemFTWeapon.get(stack)) != null && weapon.usesAmmo()) {
            if (Vars.RELOAD_TIMER.get(this.mc.player) <= 0.0F && IReloadableWeapon.getAmmo(stack) <= 0) {
               HeroIteration iter = HeroTracker.iter(this.mc.player);
               KeyMapping key;
               if (iter != null && (key = iter.hero.getKey(this.mc.player, "GUN_RELOAD")) != null) {
                  this.reloadKey = HudElementKeybinds.getButtonName(HudElementKeybinds.keyCodeOf(key));
                  this.reloadPrompt = Math.min(this.reloadPrompt + 0.1F, 1.0F);
                  flag = true;
               }
            }

            int ammo = IReloadableWeapon.getAmmo(stack);
            if (ammo < this.prevAmmo) {
               this.shootTimer = this.prevShootTimer = 1.0F;
            }

            if (this.prevAmmo != -1 && ammo > this.prevAmmo) {
               this.reloadTimer = this.prevReloadTimer = (float)(ammo - this.prevAmmo) / weapon.getAmmo().amount;
            }

            this.prevAmmo = ammo;
         }

         if (this.shootTimer > 0.0F && (this.shootTimer -= 0.33333334F) < 0.0F) {
            this.shootTimer = 0.0F;
         }

         if (this.reloadTimer > 0.0F && (this.reloadTimer -= 0.1F) < 0.0F) {
            this.reloadTimer = 0.0F;
         }

         if (!flag && this.reloadPrompt > 0.0F) {
            this.reloadPrompt = Math.max(this.reloadPrompt - 0.2F, 0.0F);
         }

         if (this.reloadPrompt <= 0.0F) {
            this.reloadKey = null;
         }
      }
   }
}

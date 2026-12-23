package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.client.hud.HudElementKeybinds;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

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

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type != ElementType.HOTBAR || !FTMapData.get(this.mc.theWorld).isActive()) {
         return true;
      }

      if (!FTHelper.isPlaying(this.mc.thePlayer)) {
         return true;
      }

      if (this.reloadPrompt > 0.0F) {
         if (this.reloadKey == null) {
            return true;
         }

         String s = EnumChatFormatting.ITALIC + I18n.format("gui.ingame.reload", new Object[]{this.reloadKey});
         float t = this.mc.thePlayer.ticksExisted + FiskHeroes.proxy.getRenderTick();
         int a = Math.max(Math.round(255.0F * this.reloadPrompt * Math.min(0.7F + Mth.sin(t / 5.0F * (float) Math.PI / 2.0F) * 0.3F, 1.0F)), 4)
            << 24;
         int x = width / 2;
         int y = height / 2 + 50;
         this.setupAlpha();
         this.drawCenteredString(this.mc.fontRendererObj, s, x, y, 16777215 | a);
         this.finishAlpha();
      }

      ItemStack stack = this.mc.thePlayer.getHeldItem();
      FiskTagWeapon weapon;
      if (stack != null && (weapon = ItemFTWeapon.get(stack)) != null) {
         int a1 = 100;
         int padY = 4;
         float lean = 3.5F;
         float time = this.mc.thePlayer.ticksExisted + partialTicks;
         Tessellator tessellator = Tessellator.instance;
         boolean usesAmmo = weapon.usesAmmo();
         int ammo = IReloadableWeapon.getAmmo(stack);
         int max = usesAmmo ? weapon.getAmmo().amount : 1;
         int w = 80;
         int h = 20;
         int x = width - w - 20;
         int y = height - h - 18;
         this.setupAlpha();
         GL11.glDisable(3553);
         GL11.glShadeModel(7425);
         tessellator.startDrawingQuads();
         tessellator.setColorRGBA(0, 0, 0, 0);
         tessellator.addVertex(x - w, y + h, this.zLevel);
         tessellator.setColorRGBA(0, 0, 0, 100);
         tessellator.addVertex(x, y + h, this.zLevel);
         tessellator.addVertex(x, y, this.zLevel);
         tessellator.setColorRGBA(0, 0, 0, 0);
         tessellator.addVertex(x - w, y, this.zLevel);
         tessellator.setColorRGBA(0, 0, 0, 100);
         tessellator.addVertex(x, y + h, this.zLevel);
         tessellator.setColorRGBA(0, 0, 0, 0);
         tessellator.addVertex(x + w, y + h, this.zLevel);
         tessellator.addVertex(x + w, y, this.zLevel);
         tessellator.setColorRGBA(0, 0, 0, 100);
         tessellator.addVertex(x, y, this.zLevel);
         float cx = x + 20;
         float cy = y + 4;
         float cs = 2.0F - Math.min(max / 20.0F, 1.5F);
         float ch = h - 8;
         int c1 = ScoreTeam.optional(this.mc.thePlayer).map(FTTeam::getAmmoColor).orElseGet(() -> {
            WeaponRenderer renderer = WeaponRenderer.get(weapon);
            return renderer != null ? renderer.getBeamColor(this.mc.thePlayer) : -1;
         });
         int c2 = SHRenderHelper.getHalfShadowColor(c1);
         float cw;
         if (usesAmmo && !((cw = (w + cs) / max - cs) < 2.0F)) {
            float reload = SHRenderHelper.interpolate(this.reloadTimer, this.prevReloadTimer);
            float shoot = SHRenderHelper.interpolate(this.shootTimer, this.prevShootTimer);
            cx = x + w / 2;

            for (int i = 0; i < max; i++) {
               if (reload > 0.0F && i < ammo) {
                  float f = FiskMath.curve(Mth.clamp_float((1.0F - reload) * max - i, 0.0F, 1.0F));
                  if (f > 0.0F) {
                     tessellator.setColorRGBA_I(c1, 100);
                     tessellator.addVertex(cx - 3.5F, cy + ch, this.zLevel);
                     tessellator.setColorRGBA_I(c1, Math.round(255.0F * f));
                     tessellator.addVertex(cx - 3.5F + 3.5F * f * 2.0F, cy - ch * f + ch, this.zLevel);
                     tessellator.addVertex(cx - cw - 3.5F + 3.5F * f * 2.0F, cy - ch * f + ch, this.zLevel);
                     tessellator.setColorRGBA_I(c1, 100);
                     tessellator.addVertex(cx - cw - 3.5F, cy + ch, this.zLevel);
                  }

                  if (f < 1.0F) {
                     tessellator.setColorRGBA_I(c2, 50);
                     tessellator.addVertex(cx - 3.5F + 3.5F * f * 2.0F, cy - ch * f + ch, this.zLevel);
                     tessellator.setColorRGBA_I(c2, 100);
                     tessellator.addVertex(cx + 3.5F, cy, this.zLevel);
                     tessellator.addVertex(cx - cw + 3.5F, cy, this.zLevel);
                     tessellator.setColorRGBA_I(c2, 50);
                     tessellator.addVertex(cx - cw - 3.5F + 3.5F * f * 2.0F, cy - ch * f + ch, this.zLevel);
                  }
               } else {
                  boolean filled = i < ammo;
                  if (shoot > 0.0F && i == ammo) {
                     filled = true;
                  }

                  int c = filled ? c1 : c2;
                  tessellator.setColorRGBA_I(c, filled ? 100 : 50);
                  tessellator.addVertex(cx - 3.5F, cy + ch, this.zLevel);
                  tessellator.setColorRGBA_I(c, filled ? 255 : 100);
                  tessellator.addVertex(cx + 3.5F, cy, this.zLevel);
                  tessellator.addVertex(cx - cw + 3.5F, cy, this.zLevel);
                  tessellator.setColorRGBA_I(c, filled ? 100 : 50);
                  tessellator.addVertex(cx - cw - 3.5F, cy + ch, this.zLevel);
                  if (shoot > 0.0F && i == ammo) {
                     float f = Mth.sin((float) Math.PI * shoot);
                     float strength = 1.1F + 0.15F * f;
                     tessellator.draw();
                     tessellator.startDrawingQuads();

                     for (int j = 0; j < 8; j++) {
                        float f1 = (ch + f) / ch;
                        tessellator.setColorRGBA_I(c1, 18);
                        tessellator.addVertex(cx - 3.5F * f1 + f, cy + ch + f, this.zLevel);
                        tessellator.addVertex(cx + 3.5F * f1 + f, cy - f, this.zLevel);
                        tessellator.addVertex(cx - cw + 3.5F * f1 - f, cy - f, this.zLevel);
                        tessellator.addVertex(cx - cw - 3.5F * f1 - f, cy + ch + f, this.zLevel);
                        f *= strength;
                     }

                     GL11.glDepthMask(false);
                     GL11.glBlendFunc(770, 32772);
                     tessellator.draw();
                     GL11.glBlendFunc(770, 771);
                     GL11.glDepthMask(true);
                     tessellator.startDrawingQuads();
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
               tessellator.setColorRGBA_I(c2, 50);
               tessellator.addVertex(cx + cw - 3.5F, cy + ch, this.zLevel);
               tessellator.setColorRGBA_I(c2, 100);
               tessellator.addVertex(cx + cw + 3.5F, cy, this.zLevel);
               tessellator.addVertex(cx + 3.5F, cy, this.zLevel);
               tessellator.setColorRGBA_I(c2, 50);
               tessellator.addVertex(cx - 3.5F, cy + ch, this.zLevel);
            }

            if ((cw = w * f) > 0.0F) {
               float shoot = SHRenderHelper.interpolate(this.shootTimer, this.prevShootTimer);
               cx += w * (1.0F - f);
               tessellator.setColorRGBA_I(c1, 100);
               tessellator.addVertex(cx + cw - 3.5F, cy + ch, this.zLevel);
               tessellator.setColorRGBA_I(c1, 255);
               tessellator.addVertex(cx + cw + 3.5F, cy, this.zLevel);
               tessellator.addVertex(cx + 3.5F, cy, this.zLevel);
               tessellator.setColorRGBA_I(c1, 100);
               tessellator.addVertex(cx - 3.5F, cy + ch, this.zLevel);
               if (shoot > 0.0F) {
                  float f0 = Mth.sin((float) Math.PI * shoot);
                  float strength = 1.1F + 0.15F * f0;
                  tessellator.draw();
                  tessellator.startDrawingQuads();
                  cw = 10.0F;

                  for (int j = 0; j < 8; j++) {
                     float f1 = (ch + f0) / ch;
                     tessellator.setColorRGBA(0, 0, 0, 0);
                     tessellator.addVertex(cx + cw - 3.5F * f1 + f0, cy + ch + f0, this.zLevel);
                     tessellator.addVertex(cx + cw + 3.5F * f1 + f0, cy - f0, this.zLevel);
                     tessellator.setColorRGBA_I(c1, 18);
                     tessellator.addVertex(cx + 3.5F * f1 - f0, cy - f0, this.zLevel);
                     tessellator.addVertex(cx - 3.5F * f1 - f0, cy + ch + f0, this.zLevel);
                     f0 *= strength;
                  }

                  GL11.glDepthMask(false);
                  GL11.glBlendFunc(770, 32772);
                  tessellator.draw();
                  GL11.glBlendFunc(770, 771);
                  GL11.glDepthMask(true);
                  tessellator.startDrawingQuads();
               }
            }
         }

         float timer = Vars.RELOAD_TIMER.interpolate(this.mc.thePlayer);
         if (timer > 0.0F && timer < 1.0F) {
            int corners = 6;
            int curr = Mth.floor_float(timer * corners);
            float angle = 360.0F / corners;
            float[] r = new float[]{10.0F, 18.0F};
            tessellator.setColorOpaque_I(-1);
            float x1 = x + w - 10;
            float y1 = y + h / 2;
            float alpha = 1.0F - Math.max(timer * 7.0F - 6.0F, 0.0F);
            tessellator.setColorRGBA(255, 255, 255, Math.round(255.0F * alpha));

            for (int i = 0; i <= curr; i++) {
               float rad0 = (float)Math.toRadians(i * angle - 90.0F);
               float rad1 = (float)Math.toRadians((i + 1) * angle - 90.0F);
               float minX = Mth.cos(rad0);
               float maxX = Mth.cos(rad1);
               float minY = Mth.sin(rad0);
               float maxY = Mth.sin(rad1);
               if (i == curr) {
                  float f = FiskMath.curve(FiskMath.animate(timer * corners, 1.0F, curr));
                  maxX = FiskMath.lerp(minX, maxX, f);
                  maxY = FiskMath.lerp(minY, maxY, f);
                  tessellator.setColorRGBA(255, 255, 255, Math.round(255.0F * alpha * f * f));
               }

               tessellator.addVertex(x1 + maxX * r[0], y1 + maxY * r[0], this.zLevel);
               tessellator.addVertex(x1 + maxX * r[1], y1 + maxY * r[1], this.zLevel);
               tessellator.setColorRGBA(255, 255, 255, Math.round(255.0F * alpha));
               tessellator.addVertex(x1 + minX * r[1], y1 + minY * r[1], this.zLevel);
               tessellator.addVertex(x1 + minX * r[0], y1 + minY * r[0], this.zLevel);
            }
         }

         tessellator.draw();
         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
         this.finishAlpha();
         String s = usesAmmo ? ammo + EnumChatFormatting.DARK_GRAY.toString() + "/" + EnumChatFormatting.GRAY + max : "\u221e";
         this.drawString(this.mc.fontRendererObj, s, x - w / 2 - 10 - this.mc.fontRendererObj.getStringWidth(s), (int)cy + 2, ammo == 0 && usesAmmo ? 12263456 : c1);
         return true;
      } else {
         return true;
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.isGamePaused()) {
         this.prevShootTimer = this.shootTimer;
         this.prevReloadTimer = this.reloadTimer;
         ItemStack stack = this.mc.thePlayer.getHeldItem();
         boolean flag = false;
         FiskTagWeapon weapon;
         if (stack != null && (weapon = ItemFTWeapon.get(stack)) != null && weapon.usesAmmo()) {
            if (Vars.RELOAD_TIMER.get(this.mc.thePlayer) <= 0.0F && IReloadableWeapon.getAmmo(stack) <= 0) {
               HeroIteration iter = HeroTracker.iter(this.mc.thePlayer);
               KeyBinding key;
               if (iter != null && (key = iter.hero.getKey(this.mc.thePlayer, "GUN_RELOAD")) != null) {
                  this.reloadKey = HudElementKeybinds.getButtonName(key.getKeyCode());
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

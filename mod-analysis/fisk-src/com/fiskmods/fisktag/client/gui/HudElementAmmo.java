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
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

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
      if (type != ElementType.HOTBAR || !FTMapData.get(this.mc.field_71441_e).isActive()) {
         return true;
      }

      if (!FTHelper.isPlaying(this.mc.field_71439_g)) {
         return true;
      }

      if (this.reloadPrompt > 0.0F) {
         if (this.reloadKey == null) {
            return true;
         }

         String s = EnumChatFormatting.ITALIC + I18n.func_135052_a("gui.ingame.reload", new Object[]{this.reloadKey});
         float t = this.mc.field_71439_g.field_70173_aa + FiskHeroes.proxy.getRenderTick();
         int a = Math.max(Math.round(255.0F * this.reloadPrompt * Math.min(0.7F + MathHelper.func_76126_a(t / 5.0F * (float) Math.PI / 2.0F) * 0.3F, 1.0F)), 4)
            << 24;
         int x = width / 2;
         int y = height / 2 + 50;
         this.setupAlpha();
         this.func_73732_a(this.mc.field_71466_p, s, x, y, 16777215 | a);
         this.finishAlpha();
      }

      ItemStack stack = this.mc.field_71439_g.func_70694_bm();
      FiskTagWeapon weapon;
      if (stack != null && (weapon = ItemFTWeapon.get(stack)) != null) {
         int a1 = 100;
         int padY = 4;
         float lean = 3.5F;
         float time = this.mc.field_71439_g.field_70173_aa + partialTicks;
         Tessellator tessellator = Tessellator.field_78398_a;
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
         tessellator.func_78382_b();
         tessellator.func_78370_a(0, 0, 0, 0);
         tessellator.func_78377_a(x - w, y + h, this.field_73735_i);
         tessellator.func_78370_a(0, 0, 0, 100);
         tessellator.func_78377_a(x, y + h, this.field_73735_i);
         tessellator.func_78377_a(x, y, this.field_73735_i);
         tessellator.func_78370_a(0, 0, 0, 0);
         tessellator.func_78377_a(x - w, y, this.field_73735_i);
         tessellator.func_78370_a(0, 0, 0, 100);
         tessellator.func_78377_a(x, y + h, this.field_73735_i);
         tessellator.func_78370_a(0, 0, 0, 0);
         tessellator.func_78377_a(x + w, y + h, this.field_73735_i);
         tessellator.func_78377_a(x + w, y, this.field_73735_i);
         tessellator.func_78370_a(0, 0, 0, 100);
         tessellator.func_78377_a(x, y, this.field_73735_i);
         float cx = x + 20;
         float cy = y + 4;
         float cs = 2.0F - Math.min(max / 20.0F, 1.5F);
         float ch = h - 8;
         int c1 = ScoreTeam.optional(this.mc.field_71439_g).map(FTTeam::getAmmoColor).orElseGet(() -> {
            WeaponRenderer renderer = WeaponRenderer.get(weapon);
            return renderer != null ? renderer.getBeamColor(this.mc.field_71439_g) : -1;
         });
         int c2 = SHRenderHelper.getHalfShadowColor(c1);
         float cw;
         if (usesAmmo && !((cw = (w + cs) / max - cs) < 2.0F)) {
            float reload = SHRenderHelper.interpolate(this.reloadTimer, this.prevReloadTimer);
            float shoot = SHRenderHelper.interpolate(this.shootTimer, this.prevShootTimer);
            cx = x + w / 2;

            for (int i = 0; i < max; i++) {
               if (reload > 0.0F && i < ammo) {
                  float f = FiskMath.curve(MathHelper.func_76131_a((1.0F - reload) * max - i, 0.0F, 1.0F));
                  if (f > 0.0F) {
                     tessellator.func_78384_a(c1, 100);
                     tessellator.func_78377_a(cx - 3.5F, cy + ch, this.field_73735_i);
                     tessellator.func_78384_a(c1, Math.round(255.0F * f));
                     tessellator.func_78377_a(cx - 3.5F + 3.5F * f * 2.0F, cy - ch * f + ch, this.field_73735_i);
                     tessellator.func_78377_a(cx - cw - 3.5F + 3.5F * f * 2.0F, cy - ch * f + ch, this.field_73735_i);
                     tessellator.func_78384_a(c1, 100);
                     tessellator.func_78377_a(cx - cw - 3.5F, cy + ch, this.field_73735_i);
                  }

                  if (f < 1.0F) {
                     tessellator.func_78384_a(c2, 50);
                     tessellator.func_78377_a(cx - 3.5F + 3.5F * f * 2.0F, cy - ch * f + ch, this.field_73735_i);
                     tessellator.func_78384_a(c2, 100);
                     tessellator.func_78377_a(cx + 3.5F, cy, this.field_73735_i);
                     tessellator.func_78377_a(cx - cw + 3.5F, cy, this.field_73735_i);
                     tessellator.func_78384_a(c2, 50);
                     tessellator.func_78377_a(cx - cw - 3.5F + 3.5F * f * 2.0F, cy - ch * f + ch, this.field_73735_i);
                  }
               } else {
                  boolean filled = i < ammo;
                  if (shoot > 0.0F && i == ammo) {
                     filled = true;
                  }

                  int c = filled ? c1 : c2;
                  tessellator.func_78384_a(c, filled ? 100 : 50);
                  tessellator.func_78377_a(cx - 3.5F, cy + ch, this.field_73735_i);
                  tessellator.func_78384_a(c, filled ? 255 : 100);
                  tessellator.func_78377_a(cx + 3.5F, cy, this.field_73735_i);
                  tessellator.func_78377_a(cx - cw + 3.5F, cy, this.field_73735_i);
                  tessellator.func_78384_a(c, filled ? 100 : 50);
                  tessellator.func_78377_a(cx - cw - 3.5F, cy + ch, this.field_73735_i);
                  if (shoot > 0.0F && i == ammo) {
                     float f = MathHelper.func_76126_a((float) Math.PI * shoot);
                     float strength = 1.1F + 0.15F * f;
                     tessellator.func_78381_a();
                     tessellator.func_78382_b();

                     for (int j = 0; j < 8; j++) {
                        float f1 = (ch + f) / ch;
                        tessellator.func_78384_a(c1, 18);
                        tessellator.func_78377_a(cx - 3.5F * f1 + f, cy + ch + f, this.field_73735_i);
                        tessellator.func_78377_a(cx + 3.5F * f1 + f, cy - f, this.field_73735_i);
                        tessellator.func_78377_a(cx - cw + 3.5F * f1 - f, cy - f, this.field_73735_i);
                        tessellator.func_78377_a(cx - cw - 3.5F * f1 - f, cy + ch + f, this.field_73735_i);
                        f *= strength;
                     }

                     GL11.glDepthMask(false);
                     GL11.glBlendFunc(770, 32772);
                     tessellator.func_78381_a();
                     GL11.glBlendFunc(770, 771);
                     GL11.glDepthMask(true);
                     tessellator.func_78382_b();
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
               tessellator.func_78384_a(c2, 50);
               tessellator.func_78377_a(cx + cw - 3.5F, cy + ch, this.field_73735_i);
               tessellator.func_78384_a(c2, 100);
               tessellator.func_78377_a(cx + cw + 3.5F, cy, this.field_73735_i);
               tessellator.func_78377_a(cx + 3.5F, cy, this.field_73735_i);
               tessellator.func_78384_a(c2, 50);
               tessellator.func_78377_a(cx - 3.5F, cy + ch, this.field_73735_i);
            }

            if ((cw = w * f) > 0.0F) {
               float shoot = SHRenderHelper.interpolate(this.shootTimer, this.prevShootTimer);
               cx += w * (1.0F - f);
               tessellator.func_78384_a(c1, 100);
               tessellator.func_78377_a(cx + cw - 3.5F, cy + ch, this.field_73735_i);
               tessellator.func_78384_a(c1, 255);
               tessellator.func_78377_a(cx + cw + 3.5F, cy, this.field_73735_i);
               tessellator.func_78377_a(cx + 3.5F, cy, this.field_73735_i);
               tessellator.func_78384_a(c1, 100);
               tessellator.func_78377_a(cx - 3.5F, cy + ch, this.field_73735_i);
               if (shoot > 0.0F) {
                  float f0 = MathHelper.func_76126_a((float) Math.PI * shoot);
                  float strength = 1.1F + 0.15F * f0;
                  tessellator.func_78381_a();
                  tessellator.func_78382_b();
                  cw = 10.0F;

                  for (int j = 0; j < 8; j++) {
                     float f1 = (ch + f0) / ch;
                     tessellator.func_78370_a(0, 0, 0, 0);
                     tessellator.func_78377_a(cx + cw - 3.5F * f1 + f0, cy + ch + f0, this.field_73735_i);
                     tessellator.func_78377_a(cx + cw + 3.5F * f1 + f0, cy - f0, this.field_73735_i);
                     tessellator.func_78384_a(c1, 18);
                     tessellator.func_78377_a(cx + 3.5F * f1 - f0, cy - f0, this.field_73735_i);
                     tessellator.func_78377_a(cx - 3.5F * f1 - f0, cy + ch + f0, this.field_73735_i);
                     f0 *= strength;
                  }

                  GL11.glDepthMask(false);
                  GL11.glBlendFunc(770, 32772);
                  tessellator.func_78381_a();
                  GL11.glBlendFunc(770, 771);
                  GL11.glDepthMask(true);
                  tessellator.func_78382_b();
               }
            }
         }

         float timer = Vars.RELOAD_TIMER.interpolate(this.mc.field_71439_g);
         if (timer > 0.0F && timer < 1.0F) {
            int corners = 6;
            int curr = MathHelper.func_76141_d(timer * corners);
            float angle = 360.0F / corners;
            float[] r = new float[]{10.0F, 18.0F};
            tessellator.func_78378_d(-1);
            float x1 = x + w - 10;
            float y1 = y + h / 2;
            float alpha = 1.0F - Math.max(timer * 7.0F - 6.0F, 0.0F);
            tessellator.func_78370_a(255, 255, 255, Math.round(255.0F * alpha));

            for (int i = 0; i <= curr; i++) {
               float rad0 = (float)Math.toRadians(i * angle - 90.0F);
               float rad1 = (float)Math.toRadians((i + 1) * angle - 90.0F);
               float minX = MathHelper.func_76134_b(rad0);
               float maxX = MathHelper.func_76134_b(rad1);
               float minY = MathHelper.func_76126_a(rad0);
               float maxY = MathHelper.func_76126_a(rad1);
               if (i == curr) {
                  float f = FiskMath.curve(FiskMath.animate(timer * corners, 1.0F, curr));
                  maxX = FiskMath.lerp(minX, maxX, f);
                  maxY = FiskMath.lerp(minY, maxY, f);
                  tessellator.func_78370_a(255, 255, 255, Math.round(255.0F * alpha * f * f));
               }

               tessellator.func_78377_a(x1 + maxX * r[0], y1 + maxY * r[0], this.field_73735_i);
               tessellator.func_78377_a(x1 + maxX * r[1], y1 + maxY * r[1], this.field_73735_i);
               tessellator.func_78370_a(255, 255, 255, Math.round(255.0F * alpha));
               tessellator.func_78377_a(x1 + minX * r[1], y1 + minY * r[1], this.field_73735_i);
               tessellator.func_78377_a(x1 + minX * r[0], y1 + minY * r[0], this.field_73735_i);
            }
         }

         tessellator.func_78381_a();
         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
         this.finishAlpha();
         String s = usesAmmo ? ammo + EnumChatFormatting.DARK_GRAY.toString() + "/" + EnumChatFormatting.GRAY + max : "\u221e";
         this.func_73731_b(this.mc.field_71466_p, s, x - w / 2 - 10 - this.mc.field_71466_p.func_78256_a(s), (int)cy + 2, ammo == 0 && usesAmmo ? 12263456 : c1);
         return true;
      } else {
         return true;
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.func_147113_T()) {
         this.prevShootTimer = this.shootTimer;
         this.prevReloadTimer = this.reloadTimer;
         ItemStack stack = this.mc.field_71439_g.func_70694_bm();
         boolean flag = false;
         FiskTagWeapon weapon;
         if (stack != null && (weapon = ItemFTWeapon.get(stack)) != null && weapon.usesAmmo()) {
            if (Vars.RELOAD_TIMER.get(this.mc.field_71439_g) <= 0.0F && IReloadableWeapon.getAmmo(stack) <= 0) {
               HeroIteration iter = HeroTracker.iter(this.mc.field_71439_g);
               KeyBinding key;
               if (iter != null && (key = iter.hero.getKey(this.mc.field_71439_g, "GUN_RELOAD")) != null) {
                  this.reloadKey = HudElementKeybinds.getButtonName(key.func_151463_i());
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

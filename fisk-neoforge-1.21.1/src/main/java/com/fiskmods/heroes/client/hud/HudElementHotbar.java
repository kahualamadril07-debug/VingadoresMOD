package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.SHAttributes;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.common.hero.power.PowerHud;
import com.fiskmods.heroes.common.predicate.DataPredicate;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.TemperatureHelper;
import java.util.Comparator;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Port fiel de HudElementHotbar (1.7.10): barras acima do hotbar (protecao, encolhimento,
 * PowerHud CHARGE/PROGRESS, temperatura) e o aviso de massa.
 * Adaptacao 1.21.1: GuiIngameForge.left_height vira o cursor estatico propio (mesma base 39
 * e mesmos incrementos do original); getTotalArmorValue vira Player.getArmorValue();
 * modo criativo via Abilities.creativeMode.
 */
public class HudElementHotbar extends HudElement {
   private static final int MAX_MASS_WARNING_TIMER = 15;
   public static int leftHeight = 39;
   private HeroIteration iter;
   private int massWarningTimer;
   private ResourceLocation powerTexture;

   public HudElementHotbar(Minecraft mc) {
      super(mc);
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR) {
         boolean flag = this.mc.player.getAbilities().creativeMode;
         leftHeight = 39;
         this.iter = HeroTracker.iter(this.mc.player);
         if (flag) {
            this.renderArmorProtection(width, height);
         }

         this.renderShrinkCooldown(width, height, flag);
         if (this.iter != null) {
            HeroPackLoader.loaded()
               .ifPresent(
                  () -> this.iter
                     .hero
                     .getPowers()
                     .stream()
                     .flatMap(Power::getHudElements)
                     .sorted(Comparator.comparing(PowerHud::getType))
                     .forEach(t -> this.renderPowerHud(t, width, height, flag))
               );
         }

         if (flag) {
            this.renderTemperature(width, height);
         }

         this.finishAlpha();
      }
   }

   public void renderPowerHud(PowerHud hud, int width, int height, boolean flag) {
      if (hud.shouldRender(this.mc.player)) {
         switch (hud.getType()) {
            case CHARGE:
               this.powerTexture = hud.texture;
               this.renderCharge((e, h) -> true, 0, 0, 128, 16, hud.getData(this.mc.player), width, height, flag);
               break;
            case PROGRESS:
               this.powerTexture = hud.texture;
               this.renderCooldown((e, h) -> true, 0, 0, 128, 16, hud.getData(this.mc.player), width, height, flag);
         }
      }
   }

   public void renderArmorProtection(int width, int height) {
      this.setupAlpha();
      this.resetColor();
      float amount;
      if (this.iter != null && (amount = SHAttributes.getArmorProtection(this.mc.player, this.iter.hero)) > 0.0F) {
         int barWidth = Math.round(amount * 79.0F);
         int left = width / 2 - 91;
         int top = height - leftHeight;
         if (this.mc.player.getArmorValue() == 0) {
            top += 10;
         }

         this.bindTexture(ICONS);
         this.blit(left, top, 0, 0, 81, 9);
         if (barWidth > 0) {
            int barWidth1 = 0;
            if (this.iter != null
               && this.iter.hero.hasEnabledModifier(this.mc.player, Modifier.METAL_SKIN)
               && this.iter.hero.hasActiveModifier(this.mc.player, Modifier.FIRE_IMMUNITY)) {
               barWidth1 = barWidth - Math.round(Vars.METAL_HEAT.interpolate(this.mc.player) * barWidth);
               if (barWidth1 > 0) {
                  barWidth -= barWidth1;
               }
            }

            if (barWidth > 0) {
               this.blit(left + 1 + barWidth1, top + 1, 81 + barWidth1, 0, barWidth, 7);
            }

            if (barWidth1 > 0) {
               this.blit(left + 1, top + 1, 160, 0, barWidth1, 7);
            }
         }

         leftHeight += 10;
      }
   }

   public void renderShrinkCooldown(int width, int height, boolean flag) {
      this.setupAlpha();
      float t = Vars.QR_TIMER.get(this.mc.player);
      if (t > 0.0F) {
         this.bindTexture(ICONS);
         if (flag) {
            int left = width / 2 - 91;
            int top = height - leftHeight;
            if (this.mc.player.getArmorValue() == 0) {
               top += 14;
            }

            this.blit(left, top, 91, 19, 81, 5);
            this.glColor(t < 0.5F ? t * 2.0F : 1.0F, t >= 0.5F ? 1.0F - (t - 0.5F) * 2.0F : 1.0F, 0.0F, 1.0F);
            this.blit(left, top, 91, 24, (int)(81.0F * (1.0F - t)), 5);
            leftHeight += 6;
         } else {
            int left = width / 2 - 41;
            int top = height - leftHeight + 10;
            this.blit(left, top, 91, 19, 81, 5);
            this.glColor(t < 0.5F ? t * 2.0F : 1.0F, t >= 0.5F ? 1.0F - (t - 0.5F) * 2.0F : 1.0F, 0.0F, 1.0F);
            this.blit(left, top, 91, 24, (int)(81.0F * (1.0F - t)), 5);
            leftHeight += 6;
         }
      }

      if (this.massWarningTimer > 0) {
         float f = this.massWarningTimer;
         f = f > 7.0F ? 15.0F - f : f;
         float opacity = Mth.clamp(f / 15.0F * 1.75F, 0.0F, 1.0F);
         int color = 0xFF0000 | Math.round(255.0F * opacity) << 24;
         float x = width / 2;
         float y = height / 2 - 60;
         float scale = 4.0F;
         this.graphics.pose().pushPose();
         this.graphics.pose().translate(x, y, 0.0F);
         this.graphics.pose().scale(scale, scale, scale);
         this.drawCentered(I18n.get("gui.shrink_warning.line1"), 0, 0, color);
         this.graphics.pose().popPose();
         x = width / 2;
         y = height / 2 - 20;
         scale = 2.0F;
         this.graphics.pose().pushPose();
         this.graphics.pose().translate(x, y, 0.0F);
         this.graphics.pose().scale(scale, scale, scale);
         this.drawCentered(I18n.get("gui.shrink_warning.line2"), 0, 0, color);
         this.graphics.pose().popPose();
      }

      this.resetColor();
   }

   public void renderCharge(DataPredicate p, int u, int v, int uvWidth, int uvHeight, float t, int width, int height, boolean flag) {
      if (t > 0.0F && p.test(this.mc.player, this.iter)) {
         this.setupAlpha();
         this.resetColor();
         int left = width / 2 - 41;
         int top = height - leftHeight + 6;
         if (flag) {
            left -= 50;
            top -= 6;
            if (this.mc.player.getArmorValue() == 0) {
               top += 10;
            }
         }

         this.drawTexturedModalRect(left, top, u, v, 81, 9, uvWidth, uvHeight);
         this.drawTexturedModalRect(left + 1, top + 1, u, v + 9, (int)(79.0F * t), 7, uvWidth, uvHeight);
         leftHeight += 10;
      }
   }

   public void renderCooldown(DataPredicate p, int u, int v, int uvWidth, int uvHeight, float t, int width, int height, boolean flag) {
      if (t > 0.0F && p.test(this.mc.player, this.iter)) {
         this.setupAlpha();
         this.resetColor();
         int left = width / 2 - 41;
         int top = height - leftHeight + 10;
         if (flag) {
            left -= 50;
            top -= 10;
            if (this.mc.player.getArmorValue() == 0) {
               top += 14;
            }
         }

         this.drawTexturedModalRect(left, top, u, v, 81, 5, uvWidth, uvHeight);
         this.drawTexturedModalRect(left, top, u, v + 5, (int)(81.0F * (1.0F - t)), 5, uvWidth, uvHeight);
         leftHeight += 6;
      }
   }

   public void renderTemperature(int width, int height) {
      this.setupAlpha();
      int amount = TemperatureHelper.getTemperatureForGui();
      boolean cold = false;
      if (amount < 0) {
         amount *= -1;
         cold = true;
      }

      if (amount > 0) {
         this.bindTexture(ICONS);
         int left = width / 2 - 91;
         int top = height - leftHeight;
         if (this.mc.player.getArmorValue() == 0) {
            top += 10;
         }

         for (int i = 0; i < amount; i++) {
            this.blit(left + i * 12, top, 88, cold ? 234 : 243, 9, 9);
         }

         leftHeight += 10;
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused()) {
         if (this.massWarningTimer == 0
            && Modifier.SIZE_MANIPULATION.test(this.mc.player, this.iter)
            && Vars.QR_TIMER.get(this.mc.player) > 0.8F
            && Rule.ALLOW_QR.get(this.mc.player, this.iter)) {
            this.massWarningTimer = 15;
         }

         if (this.iter != null) {
            this.iter.hero.getPowers().stream().flatMap(Power::getHudElements).forEach(t -> t.onUpdate(this.mc.player));
         }

         if (this.massWarningTimer > 0) {
            this.massWarningTimer--;
         }
      }
   }

   public void drawTexturedModalRect(int x, int y, int u, int v, int w, int h, int uvWidth, int uvHeight) {
      this.graphics.blit(this.powerTexture, x, y, w, h, u, v, w, h, uvWidth, uvHeight);
   }
}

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
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.util.Mth;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.common.ForgeHooks;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementHotbar extends HudElement {
   private static final int MAX_MASS_WARNING_TIMER = 15;
   private HeroIteration iter;
   private int massWarningTimer;

   public HudElementHotbar(Minecraft mc) {
      super(mc);
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR) {
         boolean flag = this.mc.playerController.shouldDrawHUD();
         this.iter = HeroTracker.iter(this.mc.thePlayer);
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
      if (hud.shouldRender(this.mc.thePlayer)) {
         switch (hud.getType()) {
            case CHARGE:
               this.mc.getTextureManager().bindTexture(hud.texture);
               this.renderCharge((e, h) -> true, 0, 0, 128, 16, hud.getData(this.mc.thePlayer), width, height, flag);
               break;
            case PROGRESS:
               this.mc.getTextureManager().bindTexture(hud.texture);
               this.renderCooldown((e, h) -> true, 0, 0, 128, 16, hud.getData(this.mc.thePlayer), width, height, flag);
         }
      }
   }

   public void renderArmorProtection(int width, int height) {
      this.setupAlpha();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      float amount;
      if (this.iter != null && (amount = SHAttributes.getArmorProtection(this.mc.thePlayer, this.iter.hero)) > 0.0F) {
         int barWidth = Math.round(amount * 79.0F);
         int left = width / 2 - 91;
         int top = height - GuiIngameForge.left_height;
         if (ForgeHooks.getTotalArmorValue(this.mc.thePlayer) == 0) {
            top += 10;
         }

         this.mc.getTextureManager().bindTexture(ICONS);
         this.drawTexturedModalRect(left, top, 0, 0, 81, 9);
         if (barWidth > 0) {
            int barWidth1 = 0;
            if (this.iter != null
               && this.iter.hero.hasEnabledModifier(this.mc.thePlayer, Modifier.METAL_SKIN)
               && this.iter.hero.hasActiveModifier(this.mc.thePlayer, Modifier.FIRE_IMMUNITY)) {
               barWidth1 = barWidth - Math.round(Vars.METAL_HEAT.interpolate(this.mc.thePlayer) * barWidth);
               if (barWidth1 > 0) {
                  barWidth -= barWidth1;
               }
            }

            if (barWidth > 0) {
               this.drawTexturedModalRect(left + 1 + barWidth1, top + 1, 81 + barWidth1, 0, barWidth, 7);
            }

            if (barWidth1 > 0) {
               this.drawTexturedModalRect(left + 1, top + 1, 160, 0, barWidth1, 7);
            }
         }

         GuiIngameForge.left_height += 10;
      }
   }

   public void renderShrinkCooldown(int width, int height, boolean flag) {
      this.setupAlpha();
      float t = Vars.QR_TIMER.get(this.mc.thePlayer);
      if (t > 0.0F) {
         this.mc.getTextureManager().bindTexture(ICONS);
         if (flag) {
            int left = width / 2 - 91;
            int top = height - GuiIngameForge.left_height;
            if (ForgeHooks.getTotalArmorValue(this.mc.thePlayer) == 0) {
               top += 14;
            }

            this.drawTexturedModalRect(left, top, 91, 19, 81, 5);
            GL11.glColor4f(t < 0.5F ? t * 2.0F : 1.0F, t >= 0.5F ? 1.0F - (t - 0.5F) * 2.0F : 1.0F, 0.0F, 1.0F);
            this.drawTexturedModalRect(left, top, 91, 24, (int)(81.0F * (1.0F - t)), 5);
            GuiIngameForge.left_height += 6;
         } else {
            int left = width / 2 - 41;
            int top = height - GuiIngameForge.left_height + 10;
            this.drawTexturedModalRect(left, top, 91, 19, 81, 5);
            GL11.glColor4f(t < 0.5F ? t * 2.0F : 1.0F, t >= 0.5F ? 1.0F - (t - 0.5F) * 2.0F : 1.0F, 0.0F, 1.0F);
            this.drawTexturedModalRect(left, top, 91, 24, (int)(81.0F * (1.0F - t)), 5);
            GuiIngameForge.left_height += 6;
         }
      }

      if (this.massWarningTimer > 0) {
         float f = this.massWarningTimer;
         f = f > 7.0F ? 15.0F - f : f;
         float opacity = Mth.clamp_float(f / 15.0F * 1.75F, 0.0F, 1.0F);
         int color = 0xFF0000 | Math.round(255.0F * opacity) << 24;
         float x = width / 2;
         float y = height / 2 - 60;
         float scale = 4.0F;
         GL11.glPushMatrix();
         GL11.glTranslatef(x, y, 0.0F);
         GL11.glScalef(scale, scale, scale);
         this.drawCenteredString(this.mc.fontRendererObj, I18n.format("gui.shrink_warning.line1", new Object[0]), 0, 0, color);
         GL11.glTranslatef(-x, -y, 0.0F);
         GL11.glPopMatrix();
         x = width / 2;
         y = height / 2 - 20;
         scale = 2.0F;
         GL11.glPushMatrix();
         GL11.glTranslatef(x, y, 0.0F);
         GL11.glScalef(scale, scale, scale);
         this.drawCenteredString(this.mc.fontRendererObj, I18n.format("gui.shrink_warning.line2", new Object[0]), 0, 0, color);
         GL11.glTranslatef(-x, -y, 0.0F);
         GL11.glPopMatrix();
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void renderCharge(DataPredicate p, int u, int v, int uvWidth, int uvHeight, float t, int width, int height, boolean flag) {
      if (t > 0.0F && p.test(this.mc.thePlayer, this.iter)) {
         this.setupAlpha();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         int left = width / 2 - 41;
         int top = height - GuiIngameForge.left_height + 6;
         if (flag) {
            left -= 50;
            top -= 6;
            if (ForgeHooks.getTotalArmorValue(this.mc.thePlayer) == 0) {
               top += 10;
            }
         }

         this.drawTexturedModalRect(left, top, u, v, 81, 9, uvWidth, uvHeight);
         this.drawTexturedModalRect(left + 1, top + 1, u, v + 9, (int)(79.0F * t), 7, uvWidth, uvHeight);
         GuiIngameForge.left_height += 10;
      }
   }

   public void renderCooldown(DataPredicate p, int u, int v, int uvWidth, int uvHeight, float t, int width, int height, boolean flag) {
      if (t > 0.0F && p.test(this.mc.thePlayer, this.iter)) {
         this.setupAlpha();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         int left = width / 2 - 41;
         int top = height - GuiIngameForge.left_height + 10;
         if (flag) {
            left -= 50;
            top -= 10;
            if (ForgeHooks.getTotalArmorValue(this.mc.thePlayer) == 0) {
               top += 14;
            }
         }

         this.drawTexturedModalRect(left, top, u, v, 81, 5, uvWidth, uvHeight);
         this.drawTexturedModalRect(left, top, u, v + 5, (int)(81.0F * (1.0F - t)), 5, uvWidth, uvHeight);
         GuiIngameForge.left_height += 6;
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
         this.mc.getTextureManager().bindTexture(ICONS);
         int left = width / 2 - 91;
         int top = height - GuiIngameForge.left_height;
         if (ForgeHooks.getTotalArmorValue(this.mc.thePlayer) == 0) {
            top += 10;
         }

         for (int i = 0; i < amount; i++) {
            this.drawTexturedModalRect(left + i * 12, top, 88, cold ? 234 : 243, 9, 9);
         }

         GuiIngameForge.left_height += 10;
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.isGamePaused()) {
         if (this.massWarningTimer == 0
            && Modifier.SIZE_MANIPULATION.test(this.mc.thePlayer, this.iter)
            && Vars.QR_TIMER.get(this.mc.thePlayer) > 0.8F
            && Rule.ALLOW_QR.get(this.mc.thePlayer, this.iter)) {
            this.massWarningTimer = 15;
         }

         if (this.iter != null) {
            this.iter.hero.getPowers().stream().flatMap(Power::getHudElements).forEach(t -> t.onUpdate(this.mc.thePlayer));
         }

         if (this.massWarningTimer > 0) {
            this.massWarningTimer--;
         }
      }
   }

   public void drawTexturedModalRect(int x, int y, int u, int v, int w, int h, int uvWidth, int uvHeight) {
      float f = 1.0F / uvWidth;
      float f1 = 1.0F / uvHeight;
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(x, y + h, this.zLevel, u * f, (v + h) * f1);
      tessellator.addVertexWithUV(x + w, y + h, this.zLevel, (u + w) * f, (v + h) * f1);
      tessellator.addVertexWithUV(x + w, y, this.zLevel, (u + w) * f, v * f1);
      tessellator.addVertexWithUV(x, y, this.zLevel, u * f, v * f1);
      tessellator.draw();
   }
}

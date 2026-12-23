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
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.GuiIngameForge;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.common.ForgeHooks;
import org.lwjgl.opengl.GL11;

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
         boolean flag = this.mc.field_71442_b.func_78755_b();
         this.iter = HeroTracker.iter(this.mc.field_71439_g);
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
      if (hud.shouldRender(this.mc.field_71439_g)) {
         switch (hud.getType()) {
            case CHARGE:
               this.mc.func_110434_K().func_110577_a(hud.texture);
               this.renderCharge((e, h) -> true, 0, 0, 128, 16, hud.getData(this.mc.field_71439_g), width, height, flag);
               break;
            case PROGRESS:
               this.mc.func_110434_K().func_110577_a(hud.texture);
               this.renderCooldown((e, h) -> true, 0, 0, 128, 16, hud.getData(this.mc.field_71439_g), width, height, flag);
         }
      }
   }

   public void renderArmorProtection(int width, int height) {
      this.setupAlpha();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      float amount;
      if (this.iter != null && (amount = SHAttributes.getArmorProtection(this.mc.field_71439_g, this.iter.hero)) > 0.0F) {
         int barWidth = Math.round(amount * 79.0F);
         int left = width / 2 - 91;
         int top = height - GuiIngameForge.left_height;
         if (ForgeHooks.getTotalArmorValue(this.mc.field_71439_g) == 0) {
            top += 10;
         }

         this.mc.func_110434_K().func_110577_a(ICONS);
         this.func_73729_b(left, top, 0, 0, 81, 9);
         if (barWidth > 0) {
            int barWidth1 = 0;
            if (this.iter != null
               && this.iter.hero.hasEnabledModifier(this.mc.field_71439_g, Modifier.METAL_SKIN)
               && this.iter.hero.hasActiveModifier(this.mc.field_71439_g, Modifier.FIRE_IMMUNITY)) {
               barWidth1 = barWidth - Math.round(Vars.METAL_HEAT.interpolate(this.mc.field_71439_g) * barWidth);
               if (barWidth1 > 0) {
                  barWidth -= barWidth1;
               }
            }

            if (barWidth > 0) {
               this.func_73729_b(left + 1 + barWidth1, top + 1, 81 + barWidth1, 0, barWidth, 7);
            }

            if (barWidth1 > 0) {
               this.func_73729_b(left + 1, top + 1, 160, 0, barWidth1, 7);
            }
         }

         GuiIngameForge.left_height += 10;
      }
   }

   public void renderShrinkCooldown(int width, int height, boolean flag) {
      this.setupAlpha();
      float t = Vars.QR_TIMER.get(this.mc.field_71439_g);
      if (t > 0.0F) {
         this.mc.func_110434_K().func_110577_a(ICONS);
         if (flag) {
            int left = width / 2 - 91;
            int top = height - GuiIngameForge.left_height;
            if (ForgeHooks.getTotalArmorValue(this.mc.field_71439_g) == 0) {
               top += 14;
            }

            this.func_73729_b(left, top, 91, 19, 81, 5);
            GL11.glColor4f(t < 0.5F ? t * 2.0F : 1.0F, t >= 0.5F ? 1.0F - (t - 0.5F) * 2.0F : 1.0F, 0.0F, 1.0F);
            this.func_73729_b(left, top, 91, 24, (int)(81.0F * (1.0F - t)), 5);
            GuiIngameForge.left_height += 6;
         } else {
            int left = width / 2 - 41;
            int top = height - GuiIngameForge.left_height + 10;
            this.func_73729_b(left, top, 91, 19, 81, 5);
            GL11.glColor4f(t < 0.5F ? t * 2.0F : 1.0F, t >= 0.5F ? 1.0F - (t - 0.5F) * 2.0F : 1.0F, 0.0F, 1.0F);
            this.func_73729_b(left, top, 91, 24, (int)(81.0F * (1.0F - t)), 5);
            GuiIngameForge.left_height += 6;
         }
      }

      if (this.massWarningTimer > 0) {
         float f = this.massWarningTimer;
         f = f > 7.0F ? 15.0F - f : f;
         float opacity = MathHelper.func_76131_a(f / 15.0F * 1.75F, 0.0F, 1.0F);
         int color = 0xFF0000 | Math.round(255.0F * opacity) << 24;
         float x = width / 2;
         float y = height / 2 - 60;
         float scale = 4.0F;
         GL11.glPushMatrix();
         GL11.glTranslatef(x, y, 0.0F);
         GL11.glScalef(scale, scale, scale);
         this.func_73732_a(this.mc.field_71466_p, I18n.func_135052_a("gui.shrink_warning.line1", new Object[0]), 0, 0, color);
         GL11.glTranslatef(-x, -y, 0.0F);
         GL11.glPopMatrix();
         x = width / 2;
         y = height / 2 - 20;
         scale = 2.0F;
         GL11.glPushMatrix();
         GL11.glTranslatef(x, y, 0.0F);
         GL11.glScalef(scale, scale, scale);
         this.func_73732_a(this.mc.field_71466_p, I18n.func_135052_a("gui.shrink_warning.line2", new Object[0]), 0, 0, color);
         GL11.glTranslatef(-x, -y, 0.0F);
         GL11.glPopMatrix();
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void renderCharge(DataPredicate p, int u, int v, int uvWidth, int uvHeight, float t, int width, int height, boolean flag) {
      if (t > 0.0F && p.test(this.mc.field_71439_g, this.iter)) {
         this.setupAlpha();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         int left = width / 2 - 41;
         int top = height - GuiIngameForge.left_height + 6;
         if (flag) {
            left -= 50;
            top -= 6;
            if (ForgeHooks.getTotalArmorValue(this.mc.field_71439_g) == 0) {
               top += 10;
            }
         }

         this.drawTexturedModalRect(left, top, u, v, 81, 9, uvWidth, uvHeight);
         this.drawTexturedModalRect(left + 1, top + 1, u, v + 9, (int)(79.0F * t), 7, uvWidth, uvHeight);
         GuiIngameForge.left_height += 10;
      }
   }

   public void renderCooldown(DataPredicate p, int u, int v, int uvWidth, int uvHeight, float t, int width, int height, boolean flag) {
      if (t > 0.0F && p.test(this.mc.field_71439_g, this.iter)) {
         this.setupAlpha();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         int left = width / 2 - 41;
         int top = height - GuiIngameForge.left_height + 10;
         if (flag) {
            left -= 50;
            top -= 10;
            if (ForgeHooks.getTotalArmorValue(this.mc.field_71439_g) == 0) {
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
         this.mc.func_110434_K().func_110577_a(ICONS);
         int left = width / 2 - 91;
         int top = height - GuiIngameForge.left_height;
         if (ForgeHooks.getTotalArmorValue(this.mc.field_71439_g) == 0) {
            top += 10;
         }

         for (int i = 0; i < amount; i++) {
            this.func_73729_b(left + i * 12, top, 88, cold ? 234 : 243, 9, 9);
         }

         GuiIngameForge.left_height += 10;
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.func_147113_T()) {
         if (this.massWarningTimer == 0
            && Modifier.SIZE_MANIPULATION.test(this.mc.field_71439_g, this.iter)
            && Vars.QR_TIMER.get(this.mc.field_71439_g) > 0.8F
            && Rule.ALLOW_QR.get(this.mc.field_71439_g, this.iter)) {
            this.massWarningTimer = 15;
         }

         if (this.iter != null) {
            this.iter.hero.getPowers().stream().flatMap(Power::getHudElements).forEach(t -> t.onUpdate(this.mc.field_71439_g));
         }

         if (this.massWarningTimer > 0) {
            this.massWarningTimer--;
         }
      }
   }

   public void drawTexturedModalRect(int x, int y, int u, int v, int w, int h, int uvWidth, int uvHeight) {
      float f = 1.0F / uvWidth;
      float f1 = 1.0F / uvHeight;
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();
      tessellator.func_78374_a(x, y + h, this.field_73735_i, u * f, (v + h) * f1);
      tessellator.func_78374_a(x + w, y + h, this.field_73735_i, (u + w) * f, (v + h) * f1);
      tessellator.func_78374_a(x + w, y, this.field_73735_i, (u + w) * f, v * f1);
      tessellator.func_78374_a(x, y, this.field_73735_i, u * f, v * f1);
      tessellator.func_78381_a();
   }
}

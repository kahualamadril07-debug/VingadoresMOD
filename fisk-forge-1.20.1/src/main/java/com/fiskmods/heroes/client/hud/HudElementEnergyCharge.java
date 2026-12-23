package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEnergyManip;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementEnergyCharge extends HudElement {
   public HudElementEnergyCharge(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      float f;
      if (type == ElementType.HOTBAR && (f = Vars.ENERGY_CHARGE.interpolate(this.mc.thePlayer)) > 0.0F) {
         HeroIteration iter = HeroTracker.iter(this.mc.thePlayer);
         float f1;
         if (iter != null && (f1 = Math.min(f / 0.5F, 1.0F)) > 0.0F) {
            int w = 40;
            int h = 10;
            int x = (width - 40) / 2;
            int y = height / 2;
            this.setupAlpha();
            GL11.glDisable(3553);
            GL11.glColor4f(0.0F, 0.0F, 0.0F, f1 * 0.1F);
            this.drawTexturedModalRect(x, y, 0, 0, w, h);
            SHRenderHelper.setGlColor(AbstractRenderPropColor.get(iter, this.mc.thePlayer, RenderPropEnergyManip.class, SHRenderHelper.RED), f1 * 0.7F);
            this.drawTexturedModalRect(x + 1, y + 1, 0, 0, Mth.ceiling_double_int(f * (w - 2)), h - 2);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3553);
            this.finishAlpha();
         }
      }

      return true;
   }
}

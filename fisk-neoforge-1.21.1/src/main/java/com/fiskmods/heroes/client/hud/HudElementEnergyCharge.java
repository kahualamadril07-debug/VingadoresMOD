package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.client.render.hero.property.AbstractRenderPropColor;
import com.fiskmods.heroes.client.render.hero.property.RenderPropEnergyManip;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

/** Port fiel de HudElementEnergyCharge (1.7.10): barra central de carga de energia. */
public class HudElementEnergyCharge extends HudElement {
   public HudElementEnergyCharge(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      float f;
      if (type == ElementType.HOTBAR && (f = Vars.ENERGY_CHARGE.interpolate(this.mc.player)) > 0.0F) {
         HeroIteration iter = HeroTracker.iter(this.mc.player);
         float f1;
         if (iter != null && (f1 = Math.min(f / 0.5F, 1.0F)) > 0.0F) {
            int w = 40;
            int h = 10;
            int x = (width - 40) / 2;
            int y = height / 2;
            this.setupAlpha();
            this.glColor(0.0F, 0.0F, 0.0F, f1 * 0.1F);
            this.fillRect(x, y, w, h);
            net.minecraft.world.phys.Vec3 c = AbstractRenderPropColor.get(iter, this.mc.player, RenderPropEnergyManip.class, SHRenderHelper.RED);
            this.glColor((float)c.x, (float)c.y, (float)c.z, f1 * 0.7F);
            this.fillRect(x + 1, y + 1, Mth.floor(f * (w - 2)), h - 2);
            this.resetColor();
            this.finishAlpha();
         }
      }

      return true;
   }
}

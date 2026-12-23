package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementFlashbang extends HudElement {
   private StatusEffect effect;

   public HudElementFlashbang(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HELMET && this.effect != null) {
         Tessellator tessellator = Tessellator.instance;
         float f = this.effect.duration - partialTicks;
         GL11.glDepthMask(false);
         GL11.glDisable(2929);
         GL11.glDisable(3553);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, Math.min(f / 20.0F, 0.9F + Mth.sin(f / 8.0F) * 0.1F));
         this.setupAlpha();
         tessellator.startDrawingQuads();
         tessellator.addVertex(0.0, height, -90.0);
         tessellator.addVertex(width, height, -90.0);
         tessellator.addVertex(width, 0.0, -90.0);
         tessellator.addVertex(0.0, 0.0, -90.0);
         tessellator.draw();
         this.finishAlpha();
         GL11.glEnable(3553);
         GL11.glEnable(2929);
         GL11.glDepthMask(true);
      }

      return true;
   }

   @Override
   public void updateTick() {
      this.effect = StatusEffect.get(this.mc.thePlayer, StatEffect.FLASHBANG);
   }
}

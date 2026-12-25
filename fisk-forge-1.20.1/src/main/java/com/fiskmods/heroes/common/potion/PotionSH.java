package com.fiskmods.heroes.common.potion;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

public class PotionSH extends MobEffect {
   private int statusIconIndex = -1;

   public PotionSH(int id, boolean negative, int color) {
      super(id, negative, color);
   }

   protected MobEffect setIconIndex(int x, int y) {
      this.statusIconIndex = x + y * 8;
      return this;
   }

   @SideOnly(Side.CLIENT)
   public int getStatusIconIndex() {
      return this.statusIconIndex;
   }

   @SideOnly(Side.CLIENT)
   public void renderInventoryEffect(int x, int y, MobEffectInstance effect, Minecraft mc) {
      int i = this.getStatusIconIndex();
      mc.getTextureManager().bindTexture(HudElement.ICONS);
      this.drawTexturedModalRect(mc, x + 6, y + 7, 184 + i % 4 * 18, 9 + i / 4 * 18, 18, 18);
   }

   @SideOnly(Side.CLIENT)
   public void drawTexturedModalRect(Minecraft mc, int x, int y, int u, int v, int w, int h) {
      if (mc.currentScreen != null) {
         mc.currentScreen.drawTexturedModalRect(x, y, u, v, w, h);
      } else {
         float zLevel = 0.0F;
         float f = 0.00390625F;
         float f1 = 0.00390625F;
         Tessellator tessellator = Tessellator.instance;
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(x + 0, y + h, zLevel, (u + 0) * f, (v + h) * f1);
         tessellator.addVertexWithUV(x + w, y + h, zLevel, (u + w) * f, (v + h) * f1);
         tessellator.addVertexWithUV(x + w, y + 0, zLevel, (u + w) * f, (v + 0) * f1);
         tessellator.addVertexWithUV(x + 0, y + 0, zLevel, (u + 0) * f, (v + 0) * f1);
         tessellator.draw();
      }
   }
}

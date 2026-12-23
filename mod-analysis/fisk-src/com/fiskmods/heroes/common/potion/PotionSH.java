package com.fiskmods.heroes.common.potion;

import com.fiskmods.heroes.client.hud.HudElement;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class PotionSH extends Potion {
   private int statusIconIndex = -1;

   public PotionSH(int id, boolean negative, int color) {
      super(id, negative, color);
   }

   protected Potion func_76399_b(int x, int y) {
      this.statusIconIndex = x + y * 8;
      return this;
   }

   @SideOnly(Side.CLIENT)
   public int func_76392_e() {
      return this.statusIconIndex;
   }

   @SideOnly(Side.CLIENT)
   public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft mc) {
      int i = this.func_76392_e();
      mc.func_110434_K().func_110577_a(HudElement.ICONS);
      this.drawTexturedModalRect(mc, x + 6, y + 7, 184 + i % 4 * 18, 9 + i / 4 * 18, 18, 18);
   }

   @SideOnly(Side.CLIENT)
   public void drawTexturedModalRect(Minecraft mc, int x, int y, int u, int v, int w, int h) {
      if (mc.field_71462_r != null) {
         mc.field_71462_r.func_73729_b(x, y, u, v, w, h);
      } else {
         float zLevel = 0.0F;
         float f = 0.00390625F;
         float f1 = 0.00390625F;
         Tessellator tessellator = Tessellator.field_78398_a;
         tessellator.func_78382_b();
         tessellator.func_78374_a(x + 0, y + h, zLevel, (u + 0) * f, (v + h) * f1);
         tessellator.func_78374_a(x + w, y + h, zLevel, (u + w) * f, (v + h) * f1);
         tessellator.func_78374_a(x + w, y + 0, zLevel, (u + w) * f, (v + 0) * f1);
         tessellator.func_78374_a(x + 0, y + 0, zLevel, (u + 0) * f, (v + 0) * f1);
         tessellator.func_78381_a();
      }
   }
}

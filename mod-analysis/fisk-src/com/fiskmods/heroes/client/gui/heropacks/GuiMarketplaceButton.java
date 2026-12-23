package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.config.SHClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.OpenGlHelper;
import org.lwjgl.opengl.GL11;

public class GuiMarketplaceButton extends GuiButton {
   public GuiMarketplaceButton(int id, int x, int y) {
      super(id, x, y, 20, 20, "");
   }

   public void func_146112_a(Minecraft mc, int mouseX, int mouseY) {
      if (this.field_146125_m) {
         mc.func_110434_K().func_110577_a(HudElement.WIDGETS);
         this.field_146123_n = mouseX >= this.field_146128_h
            && mouseY >= this.field_146129_i
            && mouseX < this.field_146128_h + this.field_146120_f
            && mouseY < this.field_146129_i + this.field_146121_g;
         int i = this.func_146114_a(this.field_146123_n);
         GL11.glEnable(3042);
         OpenGlHelper.func_148821_a(770, 771, 1, 0);
         GL11.glBlendFunc(770, 771);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.func_73729_b(this.field_146128_h, this.field_146129_i, 236, 60 + i * this.field_146121_g, this.field_146120_f, this.field_146121_g);
         if (SHClientConfig.marketplacePrompt.getInt() < 1) {
            float alpha = 1.0F - 0.3F * ((float)Math.sin(Math.PI * System.currentTimeMillis() / 600.0) + 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
            this.func_73729_b(this.field_146128_h + this.field_146120_f - 6, this.field_146129_i - 1, 99, 0, 7, 9);
         }
      }
   }
}

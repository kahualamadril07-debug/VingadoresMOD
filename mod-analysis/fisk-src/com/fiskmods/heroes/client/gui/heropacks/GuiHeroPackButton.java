package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.client.hud.HudElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.resources.I18n;
import org.lwjgl.opengl.GL11;

public class GuiHeroPackButton extends GuiButton {
   public GuiHeroPackButton(int x, int y) {
      super("HP".hashCode(), x, y, 150, 20, I18n.func_135052_a("gui.options.heropacks", new Object[0]));
   }

   public void func_146112_a(Minecraft mc, int mouseX, int mouseY) {
      if (this.field_146125_m) {
         this.field_146124_l = mc.field_71441_e == null || mc.func_71387_A();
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
         this.func_73729_b(this.field_146128_h, this.field_146129_i, 106, i * 20, this.field_146120_f, this.field_146121_g);
         int color = 14737632;
         if (this.packedFGColour != 0) {
            color = this.packedFGColour;
         } else if (!this.field_146124_l) {
            color = 10526880;
         } else if (this.field_146123_n) {
            color = 16777120;
         }

         this.func_73732_a(
            mc.field_71466_p, this.field_146126_j, this.field_146128_h + this.field_146120_f / 2, this.field_146129_i + (this.field_146121_g - 8) / 2, color
         );
      }
   }

   public boolean func_146116_c(Minecraft mc, int mouseX, int mouseY) {
      if (super.func_146116_c(mc, mouseX, mouseY)) {
         mc.func_147108_a(new GuiScreenHeroPacks(mc.field_71462_r));
         return true;
      } else {
         return false;
      }
   }
}

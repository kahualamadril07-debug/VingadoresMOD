package com.fiskmods.heroes.client.gui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

@SideOnly(Side.CLIENT)
public class GuiScreenReloading extends GuiScreen {
   private final GuiScreen prevGui;
   public GuiScreen nextGui;
   private boolean locked = true;

   public GuiScreenReloading() {
      this.prevGui = this.nextGui = Minecraft.func_71410_x().field_71462_r;
   }

   public boolean isLocked() {
      return this.locked;
   }

   public void finish() {
      this.locked = false;
      this.field_146297_k.func_147108_a(this.nextGui);
   }

   protected void func_73869_a(char c, int key) {
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      if (this.prevGui != null) {
         this.prevGui.func_73863_a(mouseX, mouseY, partialTicks);
         this.func_73733_a(0, 0, this.field_146294_l, this.field_146295_m, -1072689136, -804253680);
      } else {
         this.func_146276_q_();
      }

      this.func_73732_a(
         this.field_146289_q, I18n.func_135052_a("gui.reloading_packs", new Object[0]), this.field_146294_l / 2, this.field_146295_m / 2 - 50, 16777215
      );
      super.func_73863_a(mouseX, mouseY, partialTicks);
   }
}

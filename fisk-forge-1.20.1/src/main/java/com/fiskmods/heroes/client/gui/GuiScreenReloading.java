package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.common.compat.I18n;

@SideOnly(Side.CLIENT)
public class GuiScreenReloading extends GuiScreen {
   private final GuiScreen prevGui;
   public GuiScreen nextGui;
   private boolean locked = true;

   public GuiScreenReloading() {
      this.prevGui = this.nextGui = Minecraft.getMinecraft().currentScreen;
   }

   public boolean isLocked() {
      return this.locked;
   }

   public void finish() {
      this.locked = false;
      this.mc.displayGuiScreen(this.nextGui);
   }

   protected void keyPressed(char c, int key) {
   }

   public void render(int mouseX, int mouseY, float partialTicks) {
      if (this.prevGui != null) {
         this.prevGui.render(mouseX, mouseY, partialTicks);
         this.renderGradientBackground(0, 0, this.width, this.height, -1072689136, -804253680);
      } else {
         this.renderBackground();
      }

      this.drawCenteredString(
         this.font, I18n.format("gui.reloading_packs", new Object[0]), this.width / 2, this.height / 2 - 50, 16777215
      );
      super.render(mouseX, mouseY, partialTicks);
   }
}

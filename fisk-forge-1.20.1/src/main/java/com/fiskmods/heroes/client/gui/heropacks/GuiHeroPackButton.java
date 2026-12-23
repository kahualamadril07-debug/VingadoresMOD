package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.client.hud.HudElement;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.common.compat.I18n;
import com.fiskmods.heroes.client.compat.GL11;

public class GuiHeroPackButton extends GuiButton {
   public GuiHeroPackButton(int x, int y) {
      super("HP".hashCode(), x, y, 150, 20, I18n.format("gui.options.heropacks", new Object[0]));
   }

   public void drawButton(Minecraft mc, int mouseX, int mouseY) {
      if (this.visible) {
         this.enabled = mc.theWorld == null || mc.isIntegratedServerRunning();
         mc.getTextureManager().bindTexture(HudElement.WIDGETS);
         this.hovered = mouseX >= this.xPosition
            && mouseY >= this.yPosition
            && mouseX < this.xPosition + this.width
            && mouseY < this.yPosition + this.height;
         int i = this.getHoverState(this.hovered);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glBlendFunc(770, 771);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.drawTexturedModalRect(this.xPosition, this.yPosition, 106, i * 20, this.width, this.height);
         int color = 14737632;
         if (this.packedFGColour != 0) {
            color = this.packedFGColour;
         } else if (!this.enabled) {
            color = 10526880;
         } else if (this.hovered) {
            color = 16777120;
         }

         this.drawCenteredString(
            mc.fontRendererObj, this.displayString, this.xPosition + this.width / 2, this.yPosition + (this.height - 8) / 2, color
         );
      }
   }

   public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
      if (super.mousePressed(mc, mouseX, mouseY)) {
         mc.displayGuiScreen(new GuiScreenHeroPacks(mc.currentScreen));
         return true;
      } else {
         return false;
      }
   }
}

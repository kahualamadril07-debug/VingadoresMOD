package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.common.config.SHClientConfig;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.GL11;

public class GuiMarketplaceButton extends GuiButton {
   public GuiMarketplaceButton(int id, int x, int y) {
      super(id, x, y, 20, 20, "");
   }

   public void drawButton(Minecraft mc, int mouseX, int mouseY) {
      if (this.visible) {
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
         this.drawTexturedModalRect(this.xPosition, this.yPosition, 236, 60 + i * this.height, this.width, this.height);
         if (SHClientConfig.marketplacePrompt.getInt() < 1) {
            float alpha = 1.0F - 0.3F * ((float)Math.sin(Math.PI * System.currentTimeMillis() / 600.0) + 1.0F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
            this.drawTexturedModalRect(this.xPosition + this.width - 6, this.yPosition - 1, 99, 0, 7, 9);
         }
      }
   }
}

package com.fiskmods.heroes.client.gui.marketplace;

import java.awt.Rectangle;

public class MarketplaceButton {
   public final Rectangle bounds = new Rectangle();
   private boolean isHovering;

   public MarketplaceButton() {
   }

   public void checkHoverState(int mouseX, int mouseY) {
      this.isHovering = this.bounds.contains(mouseX, mouseY);
   }

   public void setHovering(boolean isHovering) {
      this.isHovering = isHovering;
   }

   public boolean isHovering() {
      return this.isHovering;
   }

   public void draw(GuiScreenMarketplace gui, int x, int y, int w, int h, int[] colors, int mouseX, int mouseY) {
      this.bounds.setBounds(x, y, w, h);
      this.checkHoverState(mouseX, mouseY);
      if (this.isHovering) {
         gui.drawUntexturedRect(this.bounds.x, this.bounds.y, this.bounds.width, this.bounds.height, colors[0]);
         gui.drawUntexturedRect(this.bounds.x, this.bounds.y, this.bounds.width - 1, this.bounds.height - 2, colors[1]);
      } else {
         gui.drawUntexturedRect(this.bounds.x, this.bounds.y, this.bounds.width, this.bounds.height, colors[2]);
         gui.drawUntexturedRect(this.bounds.x, this.bounds.y, this.bounds.width - 1, this.bounds.height - 2, colors[3]);
      }
   }
}

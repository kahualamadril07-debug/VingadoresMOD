package com.fiskmods.heroes.client.gui.marketplace;

public class GuiMarketplaceLicensePane extends GuiPane<GuiScreenMarketplaceLicense> {
   public GuiMarketplaceLicensePane(GuiScreenMarketplaceLicense parent, int width) {
      super(parent, width);
   }

   @Override
   public void draw(int x, int y, int mouseX, int mouseY, float partialTicks) {
      for (String s : this.mc.fontRendererObj.listFormattedStringToWidth(this.parent.callback.text, this.width - 12)) {
         this.mc.fontRendererObj.drawString(s, x + 4, this.contentOffset, 12303291);
         this.contentOffset = this.contentOffset + this.mc.fontRendererObj.FONT_HEIGHT;
      }

      this.contentOffset += 10;
   }
}

package com.fiskmods.heroes.client.gui.marketplace;

public class GuiMarketplaceLicensePane extends GuiPane<GuiScreenMarketplaceLicense> {
   public GuiMarketplaceLicensePane(GuiScreenMarketplaceLicense parent, int width) {
      super(parent, width);
   }

   @Override
   public void draw(int x, int y, int mouseX, int mouseY, float partialTicks) {
      for (String s : this.mc.field_71466_p.func_78271_c(this.parent.callback.text, this.width - 12)) {
         this.mc.field_71466_p.func_78276_b(s, x + 4, this.contentOffset, 12303291);
         this.contentOffset = this.contentOffset + this.mc.field_71466_p.field_78288_b;
      }

      this.contentOffset += 10;
   }
}

package com.fiskmods.heroes.client.gui.marketplace;

import com.fiskmods.heroes.marketplace.MarketplaceException;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.common.compat.I18n;

@SideOnly(Side.CLIENT)
public class GuiMarketplaceError extends GuiScreen {
   private final GuiScreen parent;
   private final MarketplaceException exception;
   private List<String> text;

   public GuiMarketplaceError(GuiScreen parent, MarketplaceException exception) {
      this.parent = parent;
      this.exception = exception;
   }

   public void initGui() {
      this.buttonList.clear();
      this.buttonList
         .add(
            new GuiButton(
               0, this.width / 2 - 100, this.height / 4 + 120 + 12, I18n.format("gui.heropacks.marketplace.error.back", new Object[0])
            )
         );
      this.text = this.fontRendererObj.listFormattedStringToWidth(this.exception.getMessage().replace(": ", ":\n"), this.width - 50);
   }

   protected void actionPerformed(GuiButton button) {
      if (button.id == 0) {
         this.mc.displayGuiScreen(this.parent);
      }
   }

   protected void keyTyped(char c, int key) {
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.drawCenteredString(
         this.fontRendererObj,
         I18n.format("gui.heropacks.marketplace.error.title", new Object[0]),
         this.width / 2,
         this.height / 2 - 50,
         11184810
      );
      if (this.text != null) {
         int y = this.height / 2 - 30;

         for (String s : this.text) {
            this.drawCenteredString(this.fontRendererObj, s, this.width / 2, y, -1);
            y += this.fontRendererObj.FONT_HEIGHT;
         }
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
   }
}

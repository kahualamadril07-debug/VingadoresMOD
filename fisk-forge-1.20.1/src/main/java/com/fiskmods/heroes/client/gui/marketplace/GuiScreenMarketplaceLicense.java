package com.fiskmods.heroes.client.gui.marketplace;

import com.fiskmods.heroes.marketplace.MarketplaceLicense;
import com.fiskmods.heroes.client.compat.config.GuiCheckBox;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.common.compat.I18n;
import com.fiskmods.heroes.client.compat.input.Mouse;

public class GuiScreenMarketplaceLicense extends GuiScreen {
   private final GuiScreen parent;
   public final MarketplaceLicense.LicenseCallback callback;
   private GuiScrollPane<GuiMarketplaceLicensePane> licensePane;
   private GuiCheckBox agreeCheckBox;
   private GuiButton agreeButton;
   private boolean response;

   public GuiScreenMarketplaceLicense(GuiScreen parent, MarketplaceLicense.LicenseCallback callback) {
      this.parent = parent;
      this.callback = callback;
   }

   public void initGui() {
      int w = Math.min(this.width * 2 / 3, Math.max(this.width - 20, 400));
      int y = Math.min(this.height * 9 / 10, this.height - 60);
      int top = Math.max(this.height / 10, 30 + this.mc.fontRendererObj.FONT_HEIGHT);
      int bottom = Math.min(this.height * 9 / 10, y);
      this.licensePane = new GuiScrollPane<>(new GuiMarketplaceLicensePane(this, w), (this.width - w) / 2, top, w, bottom - top);
      y += 10;
      this.buttonList
         .add(
            this.agreeButton = new GuiButton(
               1, this.width / 2 + 5, y, 150, 20, I18n.format("gui.heropacks.marketplace.license.continue", new Object[0])
            )
         );
      this.buttonList
         .add(
            this.agreeCheckBox = new GuiCheckBox(
               0, this.width / 2 + 10, y + 25, I18n.format("gui.heropacks.marketplace.license.agree", new Object[0]), false
            )
         );
      this.buttonList
         .add(new GuiButton(-1, this.width / 2 - 155, y, 150, 20, I18n.format("gui.heropacks.marketplace.license.cancel", new Object[0])));
      this.updateScreen();
   }

   public void updateScreen() {
      this.licensePane.update();
      this.agreeButton.enabled = this.agreeCheckBox.isChecked();
   }

   protected void actionPerformed(GuiButton button) {
      if (button.id != 0) {
         this.response = button.id > 0;
         this.mc.displayGuiScreen(this.parent);
      }
   }

   public void onGuiClosed() {
      this.callback.respond(this.response);
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.fontRendererObj, I18n.format("gui.heropacks.marketplace.license.title", new Object[0]), this.width / 2, 6, -1);
      this.drawCenteredString(this.fontRendererObj, this.callback.fileName, this.width / 2, 26, 16777045);
      this.licensePane.drawScreen(mouseX, mouseY, partialTicks);
      Mouse.getDWheel();
      super.drawScreen(mouseX, mouseY, partialTicks);
   }
}

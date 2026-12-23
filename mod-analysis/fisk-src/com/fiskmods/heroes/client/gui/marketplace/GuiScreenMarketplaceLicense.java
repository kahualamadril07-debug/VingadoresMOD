package com.fiskmods.heroes.client.gui.marketplace;

import com.fiskmods.heroes.marketplace.MarketplaceLicense;
import cpw.mods.fml.client.config.GuiCheckBox;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import org.lwjgl.input.Mouse;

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

   public void func_73866_w_() {
      int w = Math.min(this.field_146294_l * 2 / 3, Math.max(this.field_146294_l - 20, 400));
      int y = Math.min(this.field_146295_m * 9 / 10, this.field_146295_m - 60);
      int top = Math.max(this.field_146295_m / 10, 30 + this.field_146297_k.field_71466_p.field_78288_b);
      int bottom = Math.min(this.field_146295_m * 9 / 10, y);
      this.licensePane = new GuiScrollPane<>(new GuiMarketplaceLicensePane(this, w), (this.field_146294_l - w) / 2, top, w, bottom - top);
      y += 10;
      this.field_146292_n
         .add(
            this.agreeButton = new GuiButton(
               1, this.field_146294_l / 2 + 5, y, 150, 20, I18n.func_135052_a("gui.heropacks.marketplace.license.continue", new Object[0])
            )
         );
      this.field_146292_n
         .add(
            this.agreeCheckBox = new GuiCheckBox(
               0, this.field_146294_l / 2 + 10, y + 25, I18n.func_135052_a("gui.heropacks.marketplace.license.agree", new Object[0]), false
            )
         );
      this.field_146292_n
         .add(new GuiButton(-1, this.field_146294_l / 2 - 155, y, 150, 20, I18n.func_135052_a("gui.heropacks.marketplace.license.cancel", new Object[0])));
      this.func_73876_c();
   }

   public void func_73876_c() {
      this.licensePane.update();
      this.agreeButton.field_146124_l = this.agreeCheckBox.isChecked();
   }

   protected void func_146284_a(GuiButton button) {
      if (button.field_146127_k != 0) {
         this.response = button.field_146127_k > 0;
         this.field_146297_k.func_147108_a(this.parent);
      }
   }

   public void func_146281_b() {
      this.callback.respond(this.response);
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      this.func_146276_q_();
      this.func_73732_a(this.field_146289_q, I18n.func_135052_a("gui.heropacks.marketplace.license.title", new Object[0]), this.field_146294_l / 2, 6, -1);
      this.func_73732_a(this.field_146289_q, this.callback.fileName, this.field_146294_l / 2, 26, 16777045);
      this.licensePane.drawScreen(mouseX, mouseY, partialTicks);
      Mouse.getDWheel();
      super.func_73863_a(mouseX, mouseY, partialTicks);
   }
}

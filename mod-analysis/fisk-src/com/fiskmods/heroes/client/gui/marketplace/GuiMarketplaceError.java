package com.fiskmods.heroes.client.gui.marketplace;

import com.fiskmods.heroes.marketplace.MarketplaceException;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

@SideOnly(Side.CLIENT)
public class GuiMarketplaceError extends GuiScreen {
   private final GuiScreen parent;
   private final MarketplaceException exception;
   private List<String> text;

   public GuiMarketplaceError(GuiScreen parent, MarketplaceException exception) {
      this.parent = parent;
      this.exception = exception;
   }

   public void func_73866_w_() {
      this.field_146292_n.clear();
      this.field_146292_n
         .add(
            new GuiButton(
               0, this.field_146294_l / 2 - 100, this.field_146295_m / 4 + 120 + 12, I18n.func_135052_a("gui.heropacks.marketplace.error.back", new Object[0])
            )
         );
      this.text = this.field_146289_q.func_78271_c(this.exception.getMessage().replace(": ", ":\n"), this.field_146294_l - 50);
   }

   protected void func_146284_a(GuiButton button) {
      if (button.field_146127_k == 0) {
         this.field_146297_k.func_147108_a(this.parent);
      }
   }

   protected void func_73869_a(char c, int key) {
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      this.func_146276_q_();
      this.func_73732_a(
         this.field_146289_q,
         I18n.func_135052_a("gui.heropacks.marketplace.error.title", new Object[0]),
         this.field_146294_l / 2,
         this.field_146295_m / 2 - 50,
         11184810
      );
      if (this.text != null) {
         int y = this.field_146295_m / 2 - 30;

         for (String s : this.text) {
            this.func_73732_a(this.field_146289_q, s, this.field_146294_l / 2, y, -1);
            y += this.field_146289_q.field_78288_b;
         }
      }

      super.func_73863_a(mouseX, mouseY, partialTicks);
   }
}

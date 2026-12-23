package com.fiskmods.heroes.client.gui.marketplace;

import com.fiskmods.heroes.client.gui.GuiAbstractList;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.marketplace.MarketplacePack;
import com.fiskmods.heroes.marketplace.curse.schemas.CFMod;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.awt.Dimension;
import java.util.List;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.EnumChatFormatting;

public class GuiMarketplaceList extends GuiAbstractList<MarketplacePack> {
   private final GuiScreenMarketplace parent;

   public GuiMarketplaceList(GuiScreenMarketplace parent, List<MarketplacePack> list, int x, int y, int listWidth, int listHeight) {
      super(list, x, y, listWidth, listHeight, 44);
      this.parent = parent;
   }

   protected void elementClicked(int index, boolean doubleClick) {
      if (this.entries.get(index).getMod().allowModDistribution) {
         this.parent.select(index);
      }
   }

   protected boolean isSelected(int index) {
      return this.parent.isSelected(index) && this.entries.get(index).getMod().allowModDistribution;
   }

   @Override
   protected void drawSlotBackground(float scroll) {
      this.drawDirtBackground(scroll);
   }

   protected void drawSlot(int index, int boxRight, int y, int height, Tessellator tessellator) {
      MarketplacePack pack = this.entries.get(index);
      if (pack != null) {
         CFMod mod = pack.getMod();
         int size = 24;
         if (mod.allowModDistribution) {
            int maxWidth = 108;
            String author = SHRenderHelper.shortenStringToLength(
               this.mc.field_71466_p, I18n.func_135052_a("gui.heropacks.marketplace.list.author", new Object[]{mod.authors[0].name}), maxWidth
            );
            this.mc
               .field_71466_p
               .func_78276_b(SHRenderHelper.shortenStringToLength(this.mc.field_71466_p, mod.name, maxWidth + size + 4), this.left + 5, y + 3, -1);
            this.mc.field_71466_p.func_78276_b(author, this.left + size + 9, y + 15, 12303291);
            if (this.parent.marketplace.isInstalled(pack)) {
               this.mc
                  .field_71466_p
                  .func_78276_b(I18n.func_135052_a("gui.heropacks.marketplace.list.installed", new Object[0]), this.left + size + 9, y + 26, 5635925);
            }

            String s = SHFormatHelper.formatNumber(mod.downloadCount);
            this.mc.field_71466_p.func_78276_b(s, this.right - 11 - this.mc.field_71466_p.func_78256_a(s), y + 30, 12303291);
            this.mc.func_110434_K().func_110577_a(HudElement.WIDGETS);
            this.parent.func_73729_b(this.right - 20 - this.mc.field_71466_p.func_78256_a(s), y + 30, 46, 0, 7, 9);
         } else {
            this.mc.field_71466_p.func_78276_b(mod.name, this.left + 5, y + 4, 7368816);
            this.mc
               .field_71466_p
               .func_78276_b(
                  EnumChatFormatting.RED + I18n.func_135052_a("gui.heropacks.marketplace.list.unavailable", new Object[0]),
                  this.left + size + 12,
                  y + 19,
                  12303291
               );
         }

         if (mod.logo.thumbnailUrl != null) {
            this.parent.drawLoadingImage(mod.logo.load(pack.domain, true), this.left + 5, y + 13, new Dimension(size, size), true);
         }
      }
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      super.drawScreen(mouseX, mouseY, partialTicks);
      if (this.entries.isEmpty()) {
         this.parent
            .func_73732_a(
               this.mc.field_71466_p,
               I18n.func_135052_a("gui.heropacks.marketplace.list.noResults", new Object[0]),
               this.left + this.listWidth / 2,
               this.top + (this.listHeight - this.mc.field_71466_p.field_78288_b) / 2,
               7368816
            );
      }
   }
}

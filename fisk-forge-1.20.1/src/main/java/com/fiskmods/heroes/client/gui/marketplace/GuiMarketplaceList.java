package com.fiskmods.heroes.client.gui.marketplace;

import com.fiskmods.heroes.client.gui.GuiAbstractList;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.marketplace.MarketplacePack;
import com.fiskmods.heroes.marketplace.curse.schemas.CFMod;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.awt.Dimension;
import java.util.List;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.common.compat.I18n;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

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
               this.mc.fontRendererObj, I18n.format("gui.heropacks.marketplace.list.author", new Object[]{mod.authors[0].name}), maxWidth
            );
            this.mc
               .fontRendererObj
               .drawString(SHRenderHelper.shortenStringToLength(this.mc.fontRendererObj, mod.name, maxWidth + size + 4), this.left + 5, y + 3, -1);
            this.mc.fontRendererObj.drawString(author, this.left + size + 9, y + 15, 12303291);
            if (this.parent.marketplace.isInstalled(pack)) {
               this.mc
                  .fontRendererObj
                  .drawString(I18n.format("gui.heropacks.marketplace.list.installed", new Object[0]), this.left + size + 9, y + 26, 5635925);
            }

            String s = SHFormatHelper.formatNumber(mod.downloadCount);
            this.mc.fontRendererObj.drawString(s, this.right - 11 - this.mc.fontRendererObj.getStringWidth(s), y + 30, 12303291);
            this.mc.getTextureManager().bindTexture(HudElement.WIDGETS);
            this.parent.drawTexturedModalRect(this.right - 20 - this.mc.fontRendererObj.getStringWidth(s), y + 30, 46, 0, 7, 9);
         } else {
            this.mc.fontRendererObj.drawString(mod.name, this.left + 5, y + 4, 7368816);
            this.mc
               .fontRendererObj
               .drawString(
                  EnumChatFormatting.RED + I18n.format("gui.heropacks.marketplace.list.unavailable", new Object[0]),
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
            .drawCenteredString(
               this.mc.fontRendererObj,
               I18n.format("gui.heropacks.marketplace.list.noResults", new Object[0]),
               this.left + this.listWidth / 2,
               this.top + (this.listHeight - this.mc.fontRendererObj.FONT_HEIGHT) / 2,
               7368816
            );
      }
   }
}

package com.fiskmods.heroes.client.gui.marketplace;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.client.texture.CachedImage;
import com.fiskmods.heroes.client.texture.ThreadCachedImage;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.marketplace.FileInfo;
import com.fiskmods.heroes.marketplace.MarketplaceInstallation;
import com.fiskmods.heroes.marketplace.RemoteMarketplace;
import com.fiskmods.heroes.marketplace.curse.schemas.CFFile;
import com.fiskmods.heroes.marketplace.curse.schemas.CFFileIndex;
import com.fiskmods.heroes.marketplace.curse.schemas.CFImage;
import com.fiskmods.heroes.marketplace.curse.schemas.CFMod;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import com.fiskmods.heroes.client.compat.PositionedSoundRecord;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;

public class GuiMarketplacePane extends GuiPane<GuiScreenMarketplace> {
   private int imageW;
   private int padding;
   private int left;
   private int hoveredImageIndex = -1;
   public int selectedImageIndex;
   private final MarketplaceButton downloadButton = new MarketplaceButton();
   private final MarketplaceButton updateButton = new MarketplaceButton();
   private final MarketplaceButton linkButton = new MarketplaceButton();

   public GuiMarketplacePane(GuiScreenMarketplace parent, int width) {
      super(parent, width);
   }

   public void copyFrom(GuiMarketplacePane pane) {
      this.selectedImageIndex = pane.selectedImageIndex;
   }

   @Override
   public void onMouseClicked(int mouseX, int mouseY, int button) {
      if (button == 0) {
         if (this.hoveredImageIndex > -1) {
            this.selectedImageIndex = this.hoveredImageIndex;
         } else if (this.parent.selectedPack != null) {
            if (this.linkButton.isHovering()) {
               this.parent.clickLink(this.parent.selectedPack.getMod().getWebsiteUrl());
               this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            } else if (this.downloadButton.isHovering()) {
               this.parent.installFile();
               this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            } else if (this.updateButton.isHovering()) {
               this.parent.updateFile();
               this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
            }
         }
      }
   }

   @Override
   public void draw(int x, int y, int mouseX, int mouseY, float partialTicks) {
      if (this.parent.selectedPack != null) {
         CFMod mod = this.parent.selectedPack.getMod();
         this.parent.drawCenteredString(this.mc.fontRendererObj, mod.name, x + this.width / 2, y + 6, 16777215);
         this.contentOffset += 26;
         this.imageW = Math.min(this.width, this.parent.width / 2);
         this.padding = (this.width - this.imageW) / 2;
         this.left = x + this.padding;
         this.drawDescription(mod, x, y, mouseX, mouseY);
         this.drawDivider();
         this.drawDownload(mod, x, y, mouseX, mouseY);
         if (mod.screenshots.length > 0) {
            this.drawDivider();
            this.drawImages(mod, x, y, mouseX, mouseY);
         }

         this.contentOffset += 10;
      }
   }

   public void drawDivider() {
      this.contentOffset += 16;
      this.parent.drawUntexturedRect(this.left, this.contentOffset, this.width - this.padding * 2, 1.0F, 3158064);
      this.contentOffset += 17;
   }

   public void drawParagraph(String text, boolean centered) {
      for (String s : this.mc.fontRendererObj.listFormattedStringToWidth(text, this.imageW)) {
         this.mc
            .fontRendererObj
            .drawString(s, centered ? this.left + (this.imageW - this.mc.fontRendererObj.getStringWidth(s)) / 2 : this.left, this.contentOffset, 12303291);
         this.contentOffset = this.contentOffset + this.mc.fontRendererObj.FONT_HEIGHT;
      }
   }

   public void drawImage(String url, ResourceLocation location) {
      CachedImage image = ThreadCachedImage.getOrLoad(location, url);
      int imageH = this.imageW * 9 / 16;
      if (!image.isLoading()) {
         imageH = Math.min(image.getHeight() * this.imageW / image.getWidth(), imageH);
      }

      this.parent.drawLoadingImage(image, this.left, this.contentOffset, new Dimension(this.imageW, imageH), true);
      this.contentOffset += imageH;
   }

   public void drawDescription(CFMod mod, int x, int y, int mouseX, int mouseY) {
      if (!mod.summary.isEmpty()) {
         this.drawParagraph(mod.summary, true);
         this.contentOffset = (int)(this.contentOffset + this.mc.fontRendererObj.FONT_HEIGHT * 1.5F);
      }

      CFFileIndex index = mod.latestFile();
      CFFile file = RemoteMarketplace.getOrQueryFile(index);
      String displayName = I18n.format("gui.heropacks.marketplace.info.loading", new Object[0]);
      if (file != null) {
         displayName = file.displayName;
      }

      List<Pair<String, String>> rows = new ArrayList<>();
      DateFormat df = SimpleDateFormat.getDateInstance();
      rows.add(Pair.of(I18n.format("gui.heropacks.marketplace.info.updated", new Object[0]), df.format(mod.dateReleased)));
      rows.add(Pair.of(I18n.format("gui.heropacks.marketplace.info.latest", new Object[0]), displayName));
      rows.add(Pair.of(I18n.format("gui.heropacks.marketplace.info.downloads", new Object[0]), SHFormatHelper.formatNumber(mod.downloadCount)));
      int xoff = this.left;

      for (int i = 0; i < rows.size(); i++) {
         Pair<String, String> p = rows.get(i);
         String value = p.getValue();
         int w = Math.max(this.mc.fontRendererObj.getStringWidth(p.getKey()), this.mc.fontRendererObj.getStringWidth(value));
         if (i > 0 && xoff + w <= x + this.width - this.padding) {
            this.contentOffset = this.contentOffset - this.mc.fontRendererObj.FONT_HEIGHT * 2;
         } else {
            if (i > 0) {
               xoff = this.left;
               this.contentOffset = this.contentOffset + this.mc.fontRendererObj.FONT_HEIGHT / 2;
            }

            if (xoff + this.mc.fontRendererObj.getStringWidth(value) > x + this.width) {
               value = this.mc.fontRendererObj.trimStringToWidth(value, x + this.width - xoff - 6).trim() + "...";
            }
         }

         this.mc.fontRendererObj.drawString(p.getKey(), xoff, this.contentOffset, 12303291);
         this.mc.fontRendererObj.drawString(value, xoff, this.contentOffset = this.contentOffset + this.mc.fontRendererObj.FONT_HEIGHT, -1);
         this.contentOffset = this.contentOffset + this.mc.fontRendererObj.FONT_HEIGHT;
         xoff += w + 14;
      }

      String s = I18n.format("gui.heropacks.marketplace.info.openPage", new Object[0]);
      int w = this.mc.fontRendererObj.getStringWidth(s);
      this.contentOffset = this.contentOffset + this.mc.fontRendererObj.FONT_HEIGHT;
      this.linkButton.bounds.setRect(this.left - 1, this.contentOffset - 1, w + 10, this.mc.fontRendererObj.FONT_HEIGHT + 2);
      this.linkButton.checkHoverState(mouseX, mouseY);
      int color = this.linkButton.isHovering() ? 16762424 : 7039999;
      this.mc.fontRendererObj.drawString(s, this.left, this.contentOffset, color);
      this.mc.getTextureManager().bindTexture(HudElement.WIDGETS);
      this.parent.drawTexturedModalRect(this.left + w + 1, this.contentOffset, 53, 0, 8, 9);
      this.parent.drawUntexturedRect(this.left - 1, this.contentOffset + this.mc.fontRendererObj.FONT_HEIGHT - 1, w + 9, 1.0F, color);
      this.contentOffset = this.contentOffset + this.mc.fontRendererObj.FONT_HEIGHT;
   }

   public void drawImages(CFMod mod, int x, int y, int mouseX, int mouseY) {
      this.hoveredImageIndex = -1;
      if (mod.screenshots.length > 0) {
         if (this.selectedImageIndex < 0 || this.selectedImageIndex >= mod.screenshots.length) {
            this.selectedImageIndex = 0;
         }

         CFImage screenshot = mod.screenshots[this.selectedImageIndex];
         CachedImage image = screenshot.load(this.parent.selectedPack.domain, false);
         int imageH = this.imageW * 9 / 16;
         this.parent.drawLoadingImage(image, this.left, this.contentOffset, new Dimension(this.imageW, imageH), true);
         this.contentOffset += imageH + 3;
         this.parent.drawCenteredString(this.mc.fontRendererObj, screenshot.title, x + this.width / 2, this.contentOffset, 16777215);
         this.contentOffset = this.contentOffset + this.mc.fontRendererObj.FONT_HEIGHT + 4;
         int left = x;
         int sx = 40;
         int sy = 22;
         int pad = 2;
         int columns = Mth.clamp_int(Mth.floor_float((float)(this.width + pad - 1) / (sx + pad)), 1, mod.screenshots.length);
         left = (int)(left + (this.width + pad - columns * (sx + pad)) / 2.0F);
         int xoff = left;

         for (int i = 0; i < mod.screenshots.length; i++) {
            image = mod.screenshots[i].load(this.parent.selectedPack.domain, true);
            if (i > 0 && xoff + sx > x + this.width) {
               xoff = left;
               this.contentOffset += pad + sy;
            }

            this.parent.drawLoadingImage(image, xoff, this.contentOffset, new Dimension(sx, sy), true);
            if (new Rectangle(xoff - pad / 2, this.contentOffset - pad / 2, sx + pad, sy + pad).contains(mouseX, mouseY)) {
               this.hoveredImageIndex = i;
            }

            boolean flag = i == this.hoveredImageIndex || i == this.selectedImageIndex;
            this.parent.drawUntexturedRect(xoff, this.contentOffset, sx, sy, flag ? -1 : 0, flag ? 51 : 102);
            xoff += sx + pad;
         }

         this.contentOffset += pad + sy;
      }
   }

   public void drawDownload(CFMod mod, int x, int y, int mouseX, int mouseY) {
      CFFileIndex index = mod.latestFile();
      CFFile file = RemoteMarketplace.getOrQueryFile(index);
      if (file != null) {
         boolean installed = this.parent.marketplace.isInstalled(this.parent.selectedPack);
         int w = 100;
         int h = 16;
         this.updateButton.setHovering(false);
         if (installed) {
            MarketplaceInstallation installation = this.parent.marketplace.getInstallation(this.parent.selectedPack.domain);
            this.drawDownloadButton(
               this.downloadButton,
               installation,
               x,
               w,
               h,
               I18n.format("gui.heropacks.marketplace.download.uninstall", new Object[0]),
               false,
               new int[]{11546406, 16736335, 8200989, 13386297},
               mouseX,
               mouseY
            );
            if (!this.parent.marketplace.isInstalled(this.parent.selectedPack, file)) {
               this.contentOffset += 4;
               this.drawDownloadButton(
                  this.updateButton,
                  file,
                  x,
                  w,
                  h,
                  I18n.format("gui.heropacks.marketplace.download.update", new Object[0]),
                  true,
                  new int[]{10982180, 15916619, 7825436, 12758070},
                  mouseX,
                  mouseY
               );
            }
         } else {
            this.drawDownloadButton(
               this.downloadButton,
               file,
               x,
               w,
               h,
               I18n.format("gui.heropacks.marketplace.download.install", new Object[0]),
               true,
               new int[]{2522150, 4448323, 2054943, 3712312},
               mouseX,
               mouseY
            );
         }

         if (file.downloadManager.getTracker() != null && (installed || file.downloadManager.isInProgress())) {
            this.contentOffset += 6;
            this.parent.drawUntexturedRect(this.left, this.contentOffset, this.width - this.padding * 2, 10.0F, 2105376);
            this.parent.drawUntexturedRect(this.left + 1, this.contentOffset + 1, this.width - this.padding * 2 - 2, 8.0F, 4210752);
            float f = file.downloadManager.getTracker().getProgress();
            this.parent.drawUntexturedRect(this.left + 1, this.contentOffset + 1, (this.width - this.padding * 2 - 2) * f, 8.0F, 5622869);
            String s = file.downloadManager.isInProgress()
               ? Math.round(f * 100.0F) + "%"
               : I18n.format("gui.heropacks.marketplace.download.completed", new Object[0]);
            this.mc
               .fontRendererObj
               .drawString(s, this.left + (this.width - this.padding * 2 - this.mc.fontRendererObj.getStringWidth(s)) / 2, this.contentOffset + 1, -1);
            this.contentOffset += 10;
         }
      }
   }

   private void drawDownloadButton(
      MarketplaceButton button, FileInfo fileInfo, int x, int w, int h, String text, boolean icon, int[] buttonColor, int mouseX, int mouseY
   ) {
      button.draw(this.parent, this.left, this.contentOffset, w, h, buttonColor, mouseX, mouseY);
      int textWidth = this.mc.fontRendererObj.getStringWidth(text);
      int y1 = this.contentOffset + 1 + (h - this.mc.fontRendererObj.FONT_HEIGHT) / 2;
      int color = -1;
      if (icon) {
         textWidth += 10;
         this.mc.getTextureManager().bindTexture(HudElement.WIDGETS);
         if ((color & -67108864) == 0) {
            color |= -16777216;
         }

         SHRenderHelper.setGlColor((color & 16579836) >> 2 | color & 0xFF000000);
         this.parent.drawTexturedModalRect(this.left + (w + textWidth) / 2 - 7, y1 + 1, 46, 0, 7, 9);
         SHRenderHelper.setGlColor(color);
         this.parent.drawTexturedModalRect(this.left + (w + textWidth) / 2 - 8, y1, 46, 0, 7, 9);
      }

      int x1 = this.left + w + 8;
      List<String> list = this.mc.fontRendererObj.listFormattedStringToWidth(fileInfo.displayName(), x + this.width - this.padding - x1);
      this.mc.fontRendererObj.drawStringWithShadow(text, this.left + (w - textWidth) / 2, y1, color);

      for (int i = 0; i < list.size(); i++) {
         this.mc.fontRendererObj.drawStringWithShadow(list.get(i), x1, y1 + this.mc.fontRendererObj.FONT_HEIGHT * i, -1);
      }

      String s1 = "(" + SHFormatHelper.formatFileSize(fileInfo.size()) + ")";
      int lines = list.size();
      w = this.mc.fontRendererObj.getStringWidth(list.get(list.size() - 1));
      if (w + this.mc.fontRendererObj.getStringWidth(" " + s1) <= x + this.width - this.padding - x1) {
         this.mc.fontRendererObj.drawStringWithShadow(" " + s1, x1 + w, y1 + this.mc.fontRendererObj.FONT_HEIGHT * (lines - 1), 12303291);
      } else {
         this.mc.fontRendererObj.drawStringWithShadow(s1, x1, y1 + this.mc.fontRendererObj.FONT_HEIGHT * lines, 12303291);
         lines++;
      }

      if (lines > 1) {
         this.contentOffset = (int)(this.contentOffset + this.mc.fontRendererObj.FONT_HEIGHT * (lines - 1.5F));
      }

      this.contentOffset += h;
   }

   public class ScrollPane extends GuiScrollPane<GuiMarketplacePane> {
      public ScrollPane(int x, int y, int width, int height) {
         super(GuiMarketplacePane.this, x, y, width, height);
      }

      @Override
      protected void drawBackground(int right, int bottom, float scroll) {
         this.drawDirtBackground(right, bottom, scroll);
      }
   }
}

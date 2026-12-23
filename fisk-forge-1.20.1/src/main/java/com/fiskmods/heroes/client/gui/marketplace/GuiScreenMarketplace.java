package com.fiskmods.heroes.client.gui.marketplace;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.gui.heropacks.GuiScreenHeroPacks;
import com.fiskmods.heroes.client.texture.CachedImage;
import com.fiskmods.heroes.marketplace.LocalMarketplace;
import com.fiskmods.heroes.marketplace.MarketplacePack;
import com.fiskmods.heroes.marketplace.RemoteMarketplace;
import java.awt.Desktop;
import java.awt.Dimension;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.GuiButton;
import net.minecraft.client.gui.components.GuiConfirmOpenLink;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.GuiYesNoCallback;
import com.fiskmods.heroes.common.compat.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.fiskmods.heroes.client.compat.input.Keyboard;
import com.fiskmods.heroes.client.compat.input.Mouse;

public class GuiScreenMarketplace extends GuiScreen implements GuiYesNoCallback {
   private static final int LEFT = 10;
   private static final int TOP = 24;
   private static final int LISTW = 150;
   private static final Logger LOGGER = LogManager.getLogger();
   public static final int PROMPT = 1;
   private final GuiScreenHeroPacks parent;
   private final List<MarketplacePack> packs = new ArrayList<>();
   private final List<MarketplacePack> listPacks = new ArrayList<>();
   private final List<MarketplacePack> packQueue = new ArrayList<>();
   public final LocalMarketplace marketplace;
   private GuiMarketplaceList marketplaceList;
   private GuiScrollPane<GuiMarketplacePane> marketplacePane;
   private GuiTextField searchField;
   public MarketplacePack selectedPack;
   private int selectedIndex = -1;
   private int listHeight;
   private boolean loading;
   private boolean shouldUpdateFilteredPacks;
   private URI clickedURI;
   public GuiScreenMarketplace.SortingMethod sortingMethod = GuiScreenMarketplace.SortingMethod.DATE;

   public GuiScreenMarketplace(GuiScreenHeroPacks parent, LocalMarketplace marketplace) {
      this.parent = parent;
      this.marketplace = marketplace;
      this.init();
   }

   private void init() {
      this.loading = true;
      RemoteMarketplace.init(pack -> {
         synchronized (this.packQueue) {
            this.packQueue.add(pack);
         }
      }, () -> {
         this.loading = false;
         this.shouldUpdateFilteredPacks = true;
      }, e -> Minecraft.getMinecraft().displayGuiScreen(new GuiMarketplaceError(this.parent, e)));
   }

   public void initGui() {
      this.listHeight = this.height - 24 - 35;
      this.buttonList.add(new GuiButton(0, 10, 24 + this.listHeight + 5, 150, 20, I18n.format("gui.done", new Object[0])));
      int padding = 30;
      GuiMarketplacePane pane = new GuiMarketplacePane(this, this.width - 10 - 150 - padding * 2);
      if (this.marketplacePane != null) {
         pane.copyFrom(this.marketplacePane.pane);
      }

      int h = this.fontRendererObj.FONT_HEIGHT + 6;
      this.listHeight -= h + 3;
      this.searchField = new GuiTextField(this.fontRendererObj, 11, 24 + this.listHeight + 1, 148, h);
      this.searchField.setMaxStringLength(31);
      this.searchField.setTextColor(-1);
      this.marketplaceList = new GuiMarketplaceList(this, this.listPacks, 10, 24, 150, this.listHeight);
      this.marketplacePane = pane.new ScrollPane(170, 24, this.width - 150 - 30, this.height - 48);
      Keyboard.enableRepeatEvents(true);
      if (!this.loading) {
         this.updateFilteredPacks();
      }
   }

   public void updateScreen() {
      synchronized (this.packQueue) {
         if (!this.packQueue.isEmpty()) {
            this.packs.addAll(this.packQueue);
            this.packQueue.clear();
            this.updateFilteredPacks();
         }
      }

      if (this.shouldUpdateFilteredPacks) {
         this.updateFilteredPacks();
         this.shouldUpdateFilteredPacks = false;
      }

      this.marketplaceList.update();
      if (this.selectedPack != null) {
         this.marketplacePane.update();
      }
   }

   private void sortPacks() {
      this.listPacks.sort(MarketplacePack.AVAILABLE.thenComparing(this.sortingMethod));
   }

   private void updateFilteredPacks() {
      MarketplacePack pack = this.selectedPack;
      String s = this.searchField.getText().toLowerCase(Locale.ROOT).trim();
      this.listPacks.clear();
      if (s.isEmpty()) {
         this.listPacks.addAll(this.packs);
      } else {
         this.packs
            .stream()
            .filter(
               t -> t.domain.contains(s)
                  || t.getMod().name.toLowerCase(Locale.ROOT).contains(s)
                  || t.getMod().authors[0].name.toLowerCase(Locale.ROOT).contains(s)
            )
            .forEach(this.listPacks::add);
      }

      this.sortPacks();
      if (this.selectedPack != null) {
         this.selectedIndex = this.listPacks.indexOf(pack);
      }
   }

   protected void actionPerformed(GuiButton button) {
      if (!this.loading) {
         if (button.enabled) {
            switch (button.id) {
               case 0:
                  this.mc.displayGuiScreen(this.parent);
                  return;
               case 1:
                  this.sortingMethod = GuiScreenMarketplace.SortingMethod.values()[(this.sortingMethod.ordinal() + 1)
                     % GuiScreenMarketplace.SortingMethod.values().length];
                  this.updateFilteredPacks();
                  return;
            }
         }

         super.actionPerformed(button);
      }
   }

   protected void keyTyped(char c, int key) {
      if (!this.loading) {
         if (key == 1) {
            this.mc.displayGuiScreen(this.parent);
         } else if (key == 15 && !this.searchField.isFocused()) {
            this.searchField.setFocused(true);
         } else if (this.searchField.textboxKeyTyped(c, key)) {
            this.updateFilteredPacks();
         }
      }
   }

   public void select(int index) {
      if (!this.loading) {
         if (this.selectedIndex != index) {
            this.marketplacePane.resetScroll();
            this.marketplacePane.pane.selectedImageIndex = 0;
         }

         this.selectedIndex = index;
         this.selectedPack = index >= 0 && index <= this.listPacks.size() ? this.listPacks.get(this.selectedIndex) : null;
      }
   }

   public boolean isSelected(int index) {
      return index == this.selectedIndex;
   }

   public void confirmClicked(boolean confirm, int id) {
      if (id == 0) {
         if (confirm) {
            this.openLink(this.clickedURI);
         }

         this.clickedURI = null;
         this.mc.displayGuiScreen(this);
      }
   }

   public void clickLink(String url) {
      try {
         URI uri = new URI(url);
         if (this.mc.gameSettings.chatLinksPrompt) {
            this.clickedURI = uri;
            this.mc.displayGuiScreen(new GuiConfirmOpenLink(this, url, 0, true));
         } else {
            this.openLink(uri);
         }
      } catch (URISyntaxException e) {
         LOGGER.error("Can't open url " + url, e);
      }
   }

   private void openLink(URI uri) {
      try {
         Desktop.getDesktop().browse(uri);
      } catch (Throwable t) {
         LOGGER.error("Couldn't open link", t);
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int button) {
      if (!this.loading) {
         if (this.selectedPack != null) {
            this.marketplacePane.onMouseClicked(mouseX, mouseY, button);
         }

         this.searchField.mouseClicked(mouseX, mouseY, button);
         super.mouseClicked(mouseX, mouseY, button);
      }
   }

   public void onGuiClosed() {
      Keyboard.enableRepeatEvents(false);
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.loading) {
         mouseY = Integer.MIN_VALUE;
         mouseX = Integer.MIN_VALUE;
      }

      this.drawBackground(0);
      this.drawCenteredString(this.fontRendererObj, I18n.format("gui.heropacks.marketplace.title", new Object[0]), this.width / 2, 6, -1);
      this.marketplaceList.drawScreen(mouseX, mouseY, partialTicks);
      this.searchField.drawTextBox();
      if (this.selectedPack != null) {
         this.marketplacePane.drawScreen(mouseX, mouseY, partialTicks);
      }

      Mouse.getDWheel();
      super.drawScreen(mouseX, mouseY, partialTicks);
      if (this.loading) {
         this.drawLoadingSquares(0.0F, 0.0F, this.width, this.height);
      }
   }

   public void drawUntexturedRect(float x, float y, float width, float height, int color, int alpha) {
      SHRenderHooks.drawUntexturedRect(x, y, width, height, this.zLevel, color, alpha);
   }

   public void drawUntexturedRect(float x, float y, float width, float height, int color) {
      SHRenderHooks.drawUntexturedRect(x, y, width, height, this.zLevel, color);
   }

   public void drawLoadingSquares(float x, float y, float width, float height) {
      SHRenderHooks.drawLoadingSquares(x, y, width, height, this.zLevel);
   }

   public void drawLoadingImage(CachedImage image, float x, float y, Dimension maxSize, boolean center) {
      image.draw(x, y, this.zLevel, maxSize, center, v -> this.drawLoadingSquares(v.x, v.y, v.width, v.height));
   }

   public void installFile() {
      if (this.marketplace.isInstalled(this.selectedPack.domain)) {
         this.marketplace.uninstall(this.mc.thePlayer, this.selectedPack.domain);
      } else {
         this.marketplace.install(this.mc.thePlayer, this.selectedPack);
      }
   }

   public void updateFile() {
      if (this.marketplace.isInstalled(this.selectedPack.domain)) {
         this.marketplace.update(this.mc.thePlayer, this.selectedPack);
      }
   }

   public enum SortingMethod implements Comparator<MarketplacePack> {
      NAME(t -> t.getMod().name),
      DATE(t -> -t.getMod().dateReleased.getTime()),
      DOWNLOADS(t -> -t.getMod().downloadCount);

      private final Comparator<MarketplacePack> comparator;

      <T extends Comparable<T>> SortingMethod(Function<MarketplacePack, T> keyExtractor) {
         this.comparator = Comparator.comparing(keyExtractor);
      }

      public int compare(MarketplacePack o1, MarketplacePack o2) {
         return this.comparator.compare(o1, o2);
      }
   }
}

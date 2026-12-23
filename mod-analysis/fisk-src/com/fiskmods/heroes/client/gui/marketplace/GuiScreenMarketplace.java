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
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiConfirmOpenLink;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.GuiYesNoCallback;
import net.minecraft.client.resources.I18n;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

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
      }, e -> Minecraft.func_71410_x().func_147108_a(new GuiMarketplaceError(this.parent, e)));
   }

   public void func_73866_w_() {
      this.listHeight = this.field_146295_m - 24 - 35;
      this.field_146292_n.add(new GuiButton(0, 10, 24 + this.listHeight + 5, 150, 20, I18n.func_135052_a("gui.done", new Object[0])));
      int padding = 30;
      GuiMarketplacePane pane = new GuiMarketplacePane(this, this.field_146294_l - 10 - 150 - padding * 2);
      if (this.marketplacePane != null) {
         pane.copyFrom(this.marketplacePane.pane);
      }

      int h = this.field_146289_q.field_78288_b + 6;
      this.listHeight -= h + 3;
      this.searchField = new GuiTextField(this.field_146289_q, 11, 24 + this.listHeight + 1, 148, h);
      this.searchField.func_146203_f(31);
      this.searchField.func_146193_g(-1);
      this.marketplaceList = new GuiMarketplaceList(this, this.listPacks, 10, 24, 150, this.listHeight);
      this.marketplacePane = pane.new ScrollPane(170, 24, this.field_146294_l - 150 - 30, this.field_146295_m - 48);
      Keyboard.enableRepeatEvents(true);
      if (!this.loading) {
         this.updateFilteredPacks();
      }
   }

   public void func_73876_c() {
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
      String s = this.searchField.func_146179_b().toLowerCase(Locale.ROOT).trim();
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

   protected void func_146284_a(GuiButton button) {
      if (!this.loading) {
         if (button.field_146124_l) {
            switch (button.field_146127_k) {
               case 0:
                  this.field_146297_k.func_147108_a(this.parent);
                  return;
               case 1:
                  this.sortingMethod = GuiScreenMarketplace.SortingMethod.values()[(this.sortingMethod.ordinal() + 1)
                     % GuiScreenMarketplace.SortingMethod.values().length];
                  this.updateFilteredPacks();
                  return;
            }
         }

         super.func_146284_a(button);
      }
   }

   protected void func_73869_a(char c, int key) {
      if (!this.loading) {
         if (key == 1) {
            this.field_146297_k.func_147108_a(this.parent);
         } else if (key == 15 && !this.searchField.func_146206_l()) {
            this.searchField.func_146195_b(true);
         } else if (this.searchField.func_146201_a(c, key)) {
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

   public void func_73878_a(boolean confirm, int id) {
      if (id == 0) {
         if (confirm) {
            this.openLink(this.clickedURI);
         }

         this.clickedURI = null;
         this.field_146297_k.func_147108_a(this);
      }
   }

   public void clickLink(String url) {
      try {
         URI uri = new URI(url);
         if (this.field_146297_k.field_71474_y.field_74358_q) {
            this.clickedURI = uri;
            this.field_146297_k.func_147108_a(new GuiConfirmOpenLink(this, url, 0, true));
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

   protected void func_73864_a(int mouseX, int mouseY, int button) {
      if (!this.loading) {
         if (this.selectedPack != null) {
            this.marketplacePane.onMouseClicked(mouseX, mouseY, button);
         }

         this.searchField.func_146192_a(mouseX, mouseY, button);
         super.func_73864_a(mouseX, mouseY, button);
      }
   }

   public void func_146281_b() {
      Keyboard.enableRepeatEvents(false);
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      if (this.loading) {
         mouseY = Integer.MIN_VALUE;
         mouseX = Integer.MIN_VALUE;
      }

      this.func_146278_c(0);
      this.func_73732_a(this.field_146289_q, I18n.func_135052_a("gui.heropacks.marketplace.title", new Object[0]), this.field_146294_l / 2, 6, -1);
      this.marketplaceList.drawScreen(mouseX, mouseY, partialTicks);
      this.searchField.func_146194_f();
      if (this.selectedPack != null) {
         this.marketplacePane.drawScreen(mouseX, mouseY, partialTicks);
      }

      Mouse.getDWheel();
      super.func_73863_a(mouseX, mouseY, partialTicks);
      if (this.loading) {
         this.drawLoadingSquares(0.0F, 0.0F, this.field_146294_l, this.field_146295_m);
      }
   }

   public void drawUntexturedRect(float x, float y, float width, float height, int color, int alpha) {
      SHRenderHooks.drawUntexturedRect(x, y, width, height, this.field_73735_i, color, alpha);
   }

   public void drawUntexturedRect(float x, float y, float width, float height, int color) {
      SHRenderHooks.drawUntexturedRect(x, y, width, height, this.field_73735_i, color);
   }

   public void drawLoadingSquares(float x, float y, float width, float height) {
      SHRenderHooks.drawLoadingSquares(x, y, width, height, this.field_73735_i);
   }

   public void drawLoadingImage(CachedImage image, float x, float y, Dimension maxSize, boolean center) {
      image.draw(x, y, this.field_73735_i, maxSize, center, v -> this.drawLoadingSquares(v.x, v.y, v.width, v.height));
   }

   public void installFile() {
      if (this.marketplace.isInstalled(this.selectedPack.domain)) {
         this.marketplace.uninstall(this.field_146297_k.field_71439_g, this.selectedPack.domain);
      } else {
         this.marketplace.install(this.field_146297_k.field_71439_g, this.selectedPack);
      }
   }

   public void updateFile() {
      if (this.marketplace.isInstalled(this.selectedPack.domain)) {
         this.marketplace.update(this.field_146297_k.field_71439_g, this.selectedPack);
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

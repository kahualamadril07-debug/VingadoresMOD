package com.fiskmods.heroes.client.gui.nodes;

import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.fabricator.FabricatorRegistry;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.item.ItemSuitDrive;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.MessageFabricator;
import com.fiskmods.heroes.common.network.MessageItemTrigger;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitDatabase;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.PackReference;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.Gui;
import com.fiskmods.heroes.client.compat.IProgressMeter;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.StringUtil;
import com.fiskmods.heroes.client.compat.input.Keyboard;
import com.fiskmods.heroes.client.compat.input.Mouse;

@SideOnly(Side.CLIENT)
public class GuiSuitDownload extends GuiScreen implements IProgressMeter {
   private static final int LISTW = 180;
   private static final int LISTH = 164;
   private static final int LISTSP = 6;
   private GuiSuitNodeList nodeList;
   private GuiSuitNodeList driveList;
   private GuiTextField searchField;
   private final LinkedList<Hero> unlockedSuits = new LinkedList<>();
   private final List<Hero> selectedSuits = new ArrayList<>();
   private ItemStack prevItemStack;
   private Runnable moveOp;
   private boolean loadingStats = true;
   private boolean dirty;
   private final TileEntitySuitDatabase tileentity;

   public GuiSuitDownload(TileEntitySuitDatabase tile) {
      this.tileentity = tile;
   }

   public void initGui() {
      super.initGui();
      this.nodeList = new GuiSuitNodeList(this, this.unlockedSuits, true, this.width / 2 - 180 - 6, (this.height - 164) / 2, 180, 164);
      this.driveList = new GuiSuitNodeList(this, this.selectedSuits, false, this.width / 2 + 6, (this.height - 164) / 2, 180, 164);
      Keyboard.enableRepeatEvents(true);
      this.searchField = new GuiTextField(
         this.fontRendererObj, this.width / 2 - 180 - 6, (this.height + 164) / 2 + 6, 180, this.fontRendererObj.FONT_HEIGHT + 6
      );
      this.searchField.setMaxStringLength(31);
      this.searchField.setTextColor(-1);
      SHNetworkManager.wrapper.sendToServer(new MessageFabricator.Request());
   }

   public void doneLoading() {
      if (this.loadingStats) {
         this.updateSuits(this.mc.thePlayer.getHeldItem());
         this.updateUnlockedSuits();
         this.loadingStats = false;
      }
   }

   public void updateScreen() {
      ItemStack stack = this.mc.thePlayer.getHeldItem();
      if (!ItemStack.areItemStacksEqual(stack, this.prevItemStack)) {
         this.updateSuits(this.prevItemStack = stack);
      }

      if (this.moveOp != null) {
         this.moveOp.run();
         this.moveOp = null;
      }

      this.driveList.update();
      this.nodeList.update();
   }

   private void updateSuits(ItemStack stack) {
      this.selectedSuits.clear();
      if (stack != null && stack.getItem() == ModItems.suitDrive) {
         ItemSuitDrive.getHeroes(stack).forEach(this.selectedSuits::add);
      }
   }

   private void updateUnlockedSuits() {
      String s = this.searchField.getText().toLowerCase(Locale.ROOT);
      this.unlockedSuits.clear();

      for (FabricatorNode node : FabricatorRegistry.nodes()) {
         if (node.getSuit() != null && node.get(this.mc.thePlayer).isUnlocked() && !this.selectedSuits.contains(node.getSuit())) {
            if (!StringUtils.isNullOrEmpty(s)) {
               Hero h = node.getSuit();
               if (!h.getLocalizedName().toLowerCase(Locale.ROOT).contains(s)
                  && (h.getVersion() == null || !I18n.format(h.getVersion(), new Object[0]).toLowerCase(Locale.ROOT).contains(s))
                  && !h.getName().contains(s)) {
                  PackReference ref = HeroPackLoader.INSTANCE.getPack(h.getRegistryName().getResourceDomain());
                  if (ref == null
                     || !ref.name.toLowerCase(Locale.ROOT).contains(s)
                     || ref.watermark != null && !ref.watermark.toLowerCase(Locale.ROOT).contains(s)) {
                     continue;
                  }
               }
            }

            this.unlockedSuits.add(node.getSuit());
         }
      }

      this.unlockedSuits.sort(null);
   }

   public boolean canMove(boolean add) {
      return !add || this.selectedSuits.size() < 8;
   }

   public void move(int index, boolean add) {
      this.dirty = true;
      this.moveOp = () -> {
         if (add) {
            if (index < this.unlockedSuits.size()) {
               this.selectedSuits.add(this.unlockedSuits.get(index));
               this.unlockedSuits.remove(index);
            }
         } else if (index < this.selectedSuits.size()) {
            this.selectedSuits.remove(index);
            this.updateUnlockedSuits();
         }
      };
   }

   protected void keyTyped(char c, int key) {
      if (key == 15 && !this.searchField.isFocused()) {
         this.searchField.setFocused(true);
      } else if (this.searchField.textboxKeyTyped(c, key)) {
         this.updateUnlockedSuits();
      } else if (key == this.mc.gameSettings.keyBindInventory.getKeyCode()) {
         this.mc.displayGuiScreen(null);
         this.mc.setIngameFocus();
      } else {
         super.keyTyped(c, key);
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      super.mouseClicked(mouseX, mouseY, mouseButton);
      this.searchField.mouseClicked(mouseX, mouseY, mouseButton);
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void onGuiClosed() {
      if (this.tileentity != null) {
         this.tileentity.sendToServer(buf -> buf.writeBoolean(false));
      }

      if (this.dirty && this.mc.thePlayer != null) {
         MessageItemTrigger.IItemDataCallback.sendDataToServer(
            this.mc.thePlayer.getHeldItem(), buf -> ItemSuitDrive.toBytes(buf, this.selectedSuits)
         );
      }

      Keyboard.enableRepeatEvents(false);
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.mc != null) {
         this.drawDefaultBackground();
      }

      if (!this.loadingStats) {
         int y = (this.height - 164) / 2 - this.fontRendererObj.FONT_HEIGHT - 4;
         this.drawCenteredString(this.fontRendererObj, I18n.format("gui.suit_download.unlocked", new Object[0]), (this.width - 180 - 6) / 2, y, -1);
         this.drawCenteredString(this.fontRendererObj, I18n.format("gui.suit_download.stored", new Object[0]), (this.width + 180 + 6) / 2, y, -1);
         this.driveList.drawScreen(mouseX, mouseY, partialTicks);
         this.nodeList.drawScreen(mouseX, mouseY, partialTicks);
         this.searchField.drawTextBox();
         Mouse.getDWheel();
      }
   }
}

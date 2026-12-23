package com.fiskmods.heroes.client.gui.nodes;

import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.fabricator.FabricatorData;
import com.fiskmods.heroes.common.network.MessageFabricator;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitDatabase;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.PositionedSoundRecord;
import com.fiskmods.heroes.client.compat.GuiButton;
import com.fiskmods.heroes.client.compat.GuiScreen;
import com.fiskmods.heroes.client.compat.IProgressMeter;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.input.Keyboard;
import com.fiskmods.heroes.client.compat.input.Mouse;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class GuiHeroTree extends GuiScreen implements IProgressMeter, FabricatorColors {
   private static String lastOpenedNode;
   private static String lastSearch;
   private static NodeTree.OverviewType lastOverview;
   public final NodeTree tree = new NodeTree(this);
   public final Sidebar sidebar = new Sidebar(this);
   public TextBox searchBox;
   private GuiHeroTree.Button backButton;
   private GuiHeroTree.Button branchButton;
   public boolean unlocking;
   public int unlockAmount;
   private float unlockTimer;
   private float prevUnlockTimer;
   private boolean loadingStats = true;
   private final TileEntitySuitDatabase tileentity;

   public GuiHeroTree(TileEntitySuitDatabase tile) {
      this.tileentity = tile;
   }

   public void initGui() {
      super.initGui();
      int x = 15;
      int y = 15;
      this.buttonList.add(new GuiHeroTree.Button(0, x, y));
      x += 18;
      this.buttonList.add(new GuiHeroTree.Button(1, x, y));
      x += 18;
      this.buttonList.add(new GuiHeroTree.Button(2, x, y));
      List var10000 = this.buttonList;
      int var10004 = SHClientConfig.databaseBranchPruning.getBoolean() ? 5 : 4;
      x += 30;
      var10000.add(this.branchButton = new GuiHeroTree.Button(var10004, x, y));
      x += 30;
      this.buttonList.add(this.backButton = new GuiHeroTree.Button(3, x, y));
      Keyboard.enableRepeatEvents(true);
      if (this.searchBox == null) {
         x += 30;
         this.searchBox = new TextBox(this.fontRendererObj, x, y, 160, 14);
         this.searchBox.setMaxStringLength(64);
         this.searchBox.setChangeListener(this::updateSearch);
      }

      SHNetworkManager.wrapper.sendToServer(new MessageFabricator.Request());
      if (!this.loadingStats) {
         this.tree.onResized();
      } else if (lastSearch != null) {
         this.searchBox.setText(lastSearch);
         lastSearch = null;
      }
   }

   public void updateSearch(String s) {
      this.tree.initNodes();
   }

   public void doneLoading() {
      if (this.loadingStats) {
         this.tree.initNodes();
         if (lastOverview != null) {
            this.tree.resetNavigation(lastOverview);
         } else if (lastOpenedNode != null) {
            Node node = this.tree.getNode(lastOpenedNode);
            if (node != null) {
               this.tree.navigateTo(node);
            }

            lastOpenedNode = null;
         }

         lastOverview = null;
         this.loadingStats = false;
      }
   }

   public void updateScreen() {
      this.prevUnlockTimer = this.unlockTimer;
      if (this.unlocking) {
         if (this.unlockAmount > -6) {
            if (--this.unlockAmount >= 0) {
               this.sidebar.addParticle(this.unlockAmount, 8);
            }
         } else {
            this.unlockTimer += 0.071428575F;
            if (this.prevUnlockTimer <= 0.0F) {
               this.mc
                  .getSoundHandler()
                  .playSound(
                     PositionedSoundRecord.createPositionedSoundRecord(
                        new ResourceLocation(SHSounds.BLOCK_SUITDATABASE_UNLOCK.toString()), 0.9F + new Random().nextFloat() * 0.2F
                     )
                  );
            }

            if (this.unlockTimer > 1.0F) {
               if (this.sidebar.selected() != null) {
                  FabricatorData.NodeEntry e = this.sidebar.selected().entry.get(this.mc.thePlayer);
                  if (e.canUnlock(this.mc.thePlayer)) {
                     e.unlock(this.mc.thePlayer);
                     SHNetworkManager.wrapper.sendToServer(new MessageFabricator.Unlock(e));
                  }
               }

               this.unlockTimer = 0.0F;
               this.unlocking = false;
            }
         }
      }

      this.tree.update();
      this.sidebar.update();
      this.searchBox.update();

      for (Object obj : this.buttonList) {
         if (obj instanceof GuiHeroTree.Button) {
            ((GuiHeroTree.Button)obj).update();
         }
      }

      if (this.backButton != null) {
         this.backButton.enabled = this.tree.canGoBack();
      }

      if (this.searchBox != null) {
         this.searchBox.setEnabled(this.tree.getOverview() != null);
      }
   }

   public void triggerUnlock(int amount) {
      this.unlocking = true;
      this.unlockAmount = amount;
   }

   public float getUnlockTimer() {
      return SHRenderHelper.interpolate(this.unlockTimer, this.prevUnlockTimer);
   }

   protected void actionPerformed(GuiButton button) {
      if (button.id == 3) {
         this.tree.navigateBack();
      } else if (button.id != 4 && button.id != 5) {
         this.tree.resetNavigation(button.id - 1);
      } else {
         SHClientConfig.databaseBranchPruning.set(button.id == 4);
         SHConfig.configFile.save();
         this.branchButton.id = 9 - button.id;
         this.tree.initNodes();
      }
   }

   protected void keyTyped(char c, int key) {
      if (!this.searchBox.textboxKeyTyped(c, key) && (key == 1 || key == this.mc.gameSettings.keyBindInventory.getKeyCode())) {
         this.mc.displayGuiScreen(null);
         this.mc.setIngameFocus();
      }
   }

   protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
      if (!this.unlocking) {
         super.mouseClicked(mouseX, mouseY, mouseButton);
         this.searchBox.mouseClicked(mouseX, mouseY, mouseButton);
         if (mouseX >= 15 && mouseX < this.searchBox.xPosition + this.searchBox.width && mouseY >= 15 && mouseY < 29) {
            return;
         }

         this.tree.mouseClicked(mouseX, mouseY, mouseButton, this.mc);
         this.sidebar.mouseClicked(mouseX, mouseY, mouseButton, this.mc);
      }
   }

   public boolean doesGuiPauseGame() {
      return false;
   }

   public void onGuiClosed() {
      lastOpenedNode = this.tree.focused() != null ? this.tree.focused().entry.getName() : null;
      lastSearch = this.searchBox.getText();
      lastOverview = this.tree.getOverview();
      if (this.tileentity != null) {
         this.tileentity.sendToServer(buf -> buf.writeBoolean(false));
      }

      Keyboard.enableRepeatEvents(false);
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      if (this.mc != null) {
         this.drawDefaultBackground();
      }

      if (!this.loadingStats) {
         int mx = mouseX;
         int my = mouseY;
         if (mouseX >= 15 && mouseX < this.searchBox.xPosition + this.searchBox.width && mouseY >= 15 && mouseY < 29) {
            mouseY = Integer.MIN_VALUE;
            mouseX = Integer.MIN_VALUE;
            Mouse.getDWheel();
         }

         this.tree.drawTree(mouseX, mouseY, this.zLevel, partialTicks, itemRender, this.mc, this.fontRendererObj);
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 0.0F, this.zLevel + 700.0F);
         this.searchBox.drawTextBox(mx, my, partialTicks, this.mc);
         this.sidebar.drawSidebar(mouseX, mouseY, partialTicks, this.mc, this.fontRendererObj);
         super.drawScreen(mx, my, partialTicks);
         List<String> text = this.sidebar.getHoverText(this.mc.thePlayer);
         if (!text.isEmpty()) {
            this.drawHoveringText(text, mx, my, this.fontRendererObj);
         }

         GL11.glPopMatrix();
         this.tree.scrollInput(mouseX, mouseY);
      }
   }

   private static class Button extends GuiButton {
      public float hover;
      public float prevHover;

      public Button(int id, int x, int y) {
         super(id, x, y, 14, 14, null);
      }

      public void update() {
         this.prevHover = this.hover;
         this.hover = this.hover + ((this.enabled ? (this.hovered ? 1 : 0) : -1) - this.hover) / 4.0F;
      }

      public void drawButton(Minecraft mc, int mouseX, int mouseY) {
         if (this.visible) {
            mc.getTextureManager().bindTexture(HudElement.WIDGETS);
            this.hovered = mouseX >= this.xPosition
               && mouseY >= this.yPosition
               && mouseX < this.xPosition + this.width
               && mouseY < this.yPosition + this.height;
            float f = SHRenderHelper.interpolate(this.hover, this.prevHover);
            int color;
            if (f < 0.0F) {
               color = SHRenderHelper.blend(4615027, 3033164, -f);
            } else {
               color = SHRenderHelper.blend(4615027, 11400191, f);
            }

            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            GL11.glBlendFunc(770, 771);
            SHRenderHelper.setGlColor(color);
            this.drawTexturedModalRect(
               this.xPosition, this.yPosition, this.id * this.width, 102, this.width, this.height
            );
         }
      }
   }
}

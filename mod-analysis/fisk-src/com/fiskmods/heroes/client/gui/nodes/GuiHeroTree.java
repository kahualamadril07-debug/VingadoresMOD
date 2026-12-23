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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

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

   public void func_73866_w_() {
      super.func_73866_w_();
      int x = 15;
      int y = 15;
      this.field_146292_n.add(new GuiHeroTree.Button(0, x, y));
      x += 18;
      this.field_146292_n.add(new GuiHeroTree.Button(1, x, y));
      x += 18;
      this.field_146292_n.add(new GuiHeroTree.Button(2, x, y));
      List var10000 = this.field_146292_n;
      int var10004 = SHClientConfig.databaseBranchPruning.getBoolean() ? 5 : 4;
      x += 30;
      var10000.add(this.branchButton = new GuiHeroTree.Button(var10004, x, y));
      x += 30;
      this.field_146292_n.add(this.backButton = new GuiHeroTree.Button(3, x, y));
      Keyboard.enableRepeatEvents(true);
      if (this.searchBox == null) {
         x += 30;
         this.searchBox = new TextBox(this.field_146289_q, x, y, 160, 14);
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

   public void func_146509_g() {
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

   public void func_73876_c() {
      this.prevUnlockTimer = this.unlockTimer;
      if (this.unlocking) {
         if (this.unlockAmount > -6) {
            if (--this.unlockAmount >= 0) {
               this.sidebar.addParticle(this.unlockAmount, 8);
            }
         } else {
            this.unlockTimer += 0.071428575F;
            if (this.prevUnlockTimer <= 0.0F) {
               this.field_146297_k
                  .func_147118_V()
                  .func_147682_a(
                     PositionedSoundRecord.func_147674_a(
                        new ResourceLocation(SHSounds.BLOCK_SUITDATABASE_UNLOCK.toString()), 0.9F + new Random().nextFloat() * 0.2F
                     )
                  );
            }

            if (this.unlockTimer > 1.0F) {
               if (this.sidebar.selected() != null) {
                  FabricatorData.NodeEntry e = this.sidebar.selected().entry.get(this.field_146297_k.field_71439_g);
                  if (e.canUnlock(this.field_146297_k.field_71439_g)) {
                     e.unlock(this.field_146297_k.field_71439_g);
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

      for (Object obj : this.field_146292_n) {
         if (obj instanceof GuiHeroTree.Button) {
            ((GuiHeroTree.Button)obj).update();
         }
      }

      if (this.backButton != null) {
         this.backButton.field_146124_l = this.tree.canGoBack();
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

   protected void func_146284_a(GuiButton button) {
      if (button.field_146127_k == 3) {
         this.tree.navigateBack();
      } else if (button.field_146127_k != 4 && button.field_146127_k != 5) {
         this.tree.resetNavigation(button.field_146127_k - 1);
      } else {
         SHClientConfig.databaseBranchPruning.set(button.field_146127_k == 4);
         SHConfig.configFile.save();
         this.branchButton.field_146127_k = 9 - button.field_146127_k;
         this.tree.initNodes();
      }
   }

   protected void func_73869_a(char c, int key) {
      if (!this.searchBox.textboxKeyTyped(c, key) && (key == 1 || key == this.field_146297_k.field_71474_y.field_151445_Q.func_151463_i())) {
         this.field_146297_k.func_147108_a(null);
         this.field_146297_k.func_71381_h();
      }
   }

   protected void func_73864_a(int mouseX, int mouseY, int mouseButton) {
      if (!this.unlocking) {
         super.func_73864_a(mouseX, mouseY, mouseButton);
         this.searchBox.mouseClicked(mouseX, mouseY, mouseButton);
         if (mouseX >= 15 && mouseX < this.searchBox.xPosition + this.searchBox.width && mouseY >= 15 && mouseY < 29) {
            return;
         }

         this.tree.mouseClicked(mouseX, mouseY, mouseButton, this.field_146297_k);
         this.sidebar.mouseClicked(mouseX, mouseY, mouseButton, this.field_146297_k);
      }
   }

   public boolean func_73868_f() {
      return false;
   }

   public void func_146281_b() {
      lastOpenedNode = this.tree.focused() != null ? this.tree.focused().entry.getName() : null;
      lastSearch = this.searchBox.getText();
      lastOverview = this.tree.getOverview();
      if (this.tileentity != null) {
         this.tileentity.sendToServer(buf -> buf.writeBoolean(false));
      }

      Keyboard.enableRepeatEvents(false);
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      if (this.field_146297_k != null) {
         this.func_146276_q_();
      }

      if (!this.loadingStats) {
         int mx = mouseX;
         int my = mouseY;
         if (mouseX >= 15 && mouseX < this.searchBox.xPosition + this.searchBox.width && mouseY >= 15 && mouseY < 29) {
            mouseY = Integer.MIN_VALUE;
            mouseX = Integer.MIN_VALUE;
            Mouse.getDWheel();
         }

         this.tree.drawTree(mouseX, mouseY, this.field_73735_i, partialTicks, field_146296_j, this.field_146297_k, this.field_146289_q);
         GL11.glPushMatrix();
         GL11.glTranslatef(0.0F, 0.0F, this.field_73735_i + 700.0F);
         this.searchBox.drawTextBox(mx, my, partialTicks, this.field_146297_k);
         this.sidebar.drawSidebar(mouseX, mouseY, partialTicks, this.field_146297_k, this.field_146289_q);
         super.func_73863_a(mx, my, partialTicks);
         List<String> text = this.sidebar.getHoverText(this.field_146297_k.field_71439_g);
         if (!text.isEmpty()) {
            this.drawHoveringText(text, mx, my, this.field_146289_q);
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
         this.hover = this.hover + ((this.field_146124_l ? (this.field_146123_n ? 1 : 0) : -1) - this.hover) / 4.0F;
      }

      public void func_146112_a(Minecraft mc, int mouseX, int mouseY) {
         if (this.field_146125_m) {
            mc.func_110434_K().func_110577_a(HudElement.WIDGETS);
            this.field_146123_n = mouseX >= this.field_146128_h
               && mouseY >= this.field_146129_i
               && mouseX < this.field_146128_h + this.field_146120_f
               && mouseY < this.field_146129_i + this.field_146121_g;
            float f = SHRenderHelper.interpolate(this.hover, this.prevHover);
            int color;
            if (f < 0.0F) {
               color = SHRenderHelper.blend(4615027, 3033164, -f);
            } else {
               color = SHRenderHelper.blend(4615027, 11400191, f);
            }

            GL11.glEnable(3042);
            OpenGlHelper.func_148821_a(770, 771, 1, 0);
            GL11.glBlendFunc(770, 771);
            SHRenderHelper.setGlColor(color);
            this.func_73729_b(
               this.field_146128_h, this.field_146129_i, this.field_146127_k * this.field_146120_f, 102, this.field_146120_f, this.field_146121_g
            );
         }
      }
   }
}

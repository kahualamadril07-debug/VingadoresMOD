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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StringUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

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

   public void func_73866_w_() {
      super.func_73866_w_();
      this.nodeList = new GuiSuitNodeList(this, this.unlockedSuits, true, this.field_146294_l / 2 - 180 - 6, (this.field_146295_m - 164) / 2, 180, 164);
      this.driveList = new GuiSuitNodeList(this, this.selectedSuits, false, this.field_146294_l / 2 + 6, (this.field_146295_m - 164) / 2, 180, 164);
      Keyboard.enableRepeatEvents(true);
      this.searchField = new GuiTextField(
         this.field_146289_q, this.field_146294_l / 2 - 180 - 6, (this.field_146295_m + 164) / 2 + 6, 180, this.field_146289_q.field_78288_b + 6
      );
      this.searchField.func_146203_f(31);
      this.searchField.func_146193_g(-1);
      SHNetworkManager.wrapper.sendToServer(new MessageFabricator.Request());
   }

   public void func_146509_g() {
      if (this.loadingStats) {
         this.updateSuits(this.field_146297_k.field_71439_g.func_70694_bm());
         this.updateUnlockedSuits();
         this.loadingStats = false;
      }
   }

   public void func_73876_c() {
      ItemStack stack = this.field_146297_k.field_71439_g.func_70694_bm();
      if (!ItemStack.func_77989_b(stack, this.prevItemStack)) {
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
      if (stack != null && stack.func_77973_b() == ModItems.suitDrive) {
         ItemSuitDrive.getHeroes(stack).forEach(this.selectedSuits::add);
      }
   }

   private void updateUnlockedSuits() {
      String s = this.searchField.func_146179_b().toLowerCase(Locale.ROOT);
      this.unlockedSuits.clear();

      for (FabricatorNode node : FabricatorRegistry.nodes()) {
         if (node.getSuit() != null && node.get(this.field_146297_k.field_71439_g).isUnlocked() && !this.selectedSuits.contains(node.getSuit())) {
            if (!StringUtils.func_151246_b(s)) {
               Hero h = node.getSuit();
               if (!h.getLocalizedName().toLowerCase(Locale.ROOT).contains(s)
                  && (h.getVersion() == null || !I18n.func_135052_a(h.getVersion(), new Object[0]).toLowerCase(Locale.ROOT).contains(s))
                  && !h.getName().contains(s)) {
                  PackReference ref = HeroPackLoader.INSTANCE.getPack(h.getRegistryName().func_110624_b());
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

   protected void func_73869_a(char c, int key) {
      if (key == 15 && !this.searchField.func_146206_l()) {
         this.searchField.func_146195_b(true);
      } else if (this.searchField.func_146201_a(c, key)) {
         this.updateUnlockedSuits();
      } else if (key == this.field_146297_k.field_71474_y.field_151445_Q.func_151463_i()) {
         this.field_146297_k.func_147108_a(null);
         this.field_146297_k.func_71381_h();
      } else {
         super.func_73869_a(c, key);
      }
   }

   protected void func_73864_a(int mouseX, int mouseY, int mouseButton) {
      super.func_73864_a(mouseX, mouseY, mouseButton);
      this.searchField.func_146192_a(mouseX, mouseY, mouseButton);
   }

   public boolean func_73868_f() {
      return false;
   }

   public void func_146281_b() {
      if (this.tileentity != null) {
         this.tileentity.sendToServer(buf -> buf.writeBoolean(false));
      }

      if (this.dirty && this.field_146297_k.field_71439_g != null) {
         MessageItemTrigger.IItemDataCallback.sendDataToServer(
            this.field_146297_k.field_71439_g.func_70694_bm(), buf -> ItemSuitDrive.toBytes(buf, this.selectedSuits)
         );
      }

      Keyboard.enableRepeatEvents(false);
   }

   public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
      if (this.field_146297_k != null) {
         this.func_146276_q_();
      }

      if (!this.loadingStats) {
         int y = (this.field_146295_m - 164) / 2 - this.field_146289_q.field_78288_b - 4;
         this.func_73732_a(this.field_146289_q, I18n.func_135052_a("gui.suit_download.unlocked", new Object[0]), (this.field_146294_l - 180 - 6) / 2, y, -1);
         this.func_73732_a(this.field_146289_q, I18n.func_135052_a("gui.suit_download.stored", new Object[0]), (this.field_146294_l + 180 + 6) / 2, y, -1);
         this.driveList.drawScreen(mouseX, mouseY, partialTicks);
         this.nodeList.drawScreen(mouseX, mouseY, partialTicks);
         this.searchField.func_146194_f();
         Mouse.getDWheel();
      }
   }
}

package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.client.gui.GuiQuiver;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.enchantment.SHEnchantments;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public class InventoryQuiver extends InventoryItem<InventoryQuiver> {
   public static final InventoryItemFactory<InventoryQuiver> FACTORY = new InventoryItemFactory<>(
      InventoryQuiver::new, InventoryQuiver::new, t -> t.getItem() == ModItems.quiver
   );

   private InventoryQuiver(Player player, ItemStack stack) {
      super(player, stack);
   }

   private InventoryQuiver(Player player, int slot) {
      super(player, slot);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public GuiContainer createGui(InventoryPlayer inventory) {
      return new GuiQuiver(inventory, this);
   }

   public ItemStack getCurrentArrow() {
      int i = this.getFirstSlotID();
      int k = Vars.SELECTED_ARROW.get(this.thePlayer);
      if (this.stacks[k] != null) {
         i = k;
      }

      if (i < 0) {
         i = 0;
      }

      return this.getStackInSlot(i);
   }

   public void consumeArrowItemStack() {
      int i = this.getFirstSlotID();
      int k = Vars.SELECTED_ARROW.get(this.thePlayer);
      if (this.stacks[k] != null) {
         i = k;
      }

      if (i >= 0) {
         if (--this.stacks[i].stackSize <= 0) {
            this.stacks[i] = null;
         }

         this.markDirty();
      }
   }

   public String getInventoryName() {
      return "gui.quiver";
   }

   public int getSizeInventory() {
      return 5;
   }

   public int getInventoryStackLimit() {
      ItemStack stack = this.getContainerItem();
      return stack != null ? 16 + 16 * EnchantmentHelper.getEnchantmentLevel(SHEnchantments.capacity.effectId, stack) : 16;
   }

   @Override
   public boolean isItemValid(ItemStack stack) {
      return stack.getItem() == ModItems.trickArrow;
   }
}

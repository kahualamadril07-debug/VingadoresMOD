package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.client.gui.GuiQuiver;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.enchantment.SHEnchantments;
import com.fiskmods.heroes.common.item.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

public class InventoryQuiver extends InventoryItem<InventoryQuiver> {
   public static final InventoryItemFactory<InventoryQuiver> FACTORY = new InventoryItemFactory<>(
      InventoryQuiver::new, InventoryQuiver::new, t -> t.func_77973_b() == ModItems.quiver
   );

   private InventoryQuiver(EntityPlayer player, ItemStack stack) {
      super(player, stack);
   }

   private InventoryQuiver(EntityPlayer player, int slot) {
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

      return this.func_70301_a(i);
   }

   public void consumeArrowItemStack() {
      int i = this.getFirstSlotID();
      int k = Vars.SELECTED_ARROW.get(this.thePlayer);
      if (this.stacks[k] != null) {
         i = k;
      }

      if (i >= 0) {
         if (--this.stacks[i].field_77994_a <= 0) {
            this.stacks[i] = null;
         }

         this.func_70296_d();
      }
   }

   public String func_145825_b() {
      return "gui.quiver";
   }

   public int func_70302_i_() {
      return 5;
   }

   public int func_70297_j_() {
      ItemStack stack = this.getContainerItem();
      return stack != null ? 16 + 16 * EnchantmentHelper.func_77506_a(SHEnchantments.capacity.field_77352_x, stack) : 16;
   }

   @Override
   public boolean isItemValid(ItemStack stack) {
      return stack.func_77973_b() == ModItems.trickArrow;
   }
}

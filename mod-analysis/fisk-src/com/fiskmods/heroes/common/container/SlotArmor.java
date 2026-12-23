package com.fiskmods.heroes.common.container;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class SlotArmor extends Slot {
   protected final EntityPlayer player;
   protected final int armorIndex;

   public SlotArmor(IInventory inventory, int armorIndex, int index, int x, int y, EntityPlayer player) {
      super(inventory, index, x, y);
      this.armorIndex = armorIndex;
      this.player = player;
   }

   public int func_75219_a() {
      return 1;
   }

   public boolean func_75214_a(ItemStack stack) {
      return stack != null && stack.func_77973_b().isValidArmor(stack, this.armorIndex, this.player);
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_75212_b() {
      return ItemArmor.func_94602_b(this.armorIndex);
   }
}

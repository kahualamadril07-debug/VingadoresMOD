package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.hero.HeroTracker;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

public class SlotSuitCore extends Slot {
   public SlotSuitCore(IInventory inventory, int index, int x, int y) {
      super(inventory, index, x, y);
   }

   public int func_75219_a() {
      return 1;
   }

   public boolean func_75214_a(ItemStack stack) {
      return HeroTracker.isHeroCore(stack);
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_75212_b() {
      return ItemArmor.func_94602_b(1);
   }
}

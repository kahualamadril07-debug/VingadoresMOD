package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.hero.HeroTracker;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IIcon;

public class SlotSuitCore extends Slot {
   public SlotSuitCore(Container inventory, int index, int x, int y) {
      super(inventory, index, x, y);
   }

   public int getSlotStackLimit() {
      return 1;
   }

   public boolean isItemValid(ItemStack stack) {
      return HeroTracker.isHeroCore(stack);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getBackgroundIconIndex() {
      return ItemArmor.getBackgroundIcon(1);
   }
}

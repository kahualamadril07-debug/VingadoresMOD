package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.inventory.AbstractContainerMenu;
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
      return ArmorItem.getBackgroundIcon(1);
   }
}

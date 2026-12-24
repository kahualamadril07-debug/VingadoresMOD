package com.fiskmods.heroes.common.container;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IIcon;

public class SlotArmor extends Slot {
   protected final Player player;
   protected final int armorIndex;

   public SlotArmor(Container inventory, int armorIndex, int index, int x, int y, Player player) {
      super(inventory, index, x, y);
      this.armorIndex = armorIndex;
      this.player = player;
   }

   public int getSlotStackLimit() {
      return 1;
   }

   public boolean isItemValid(ItemStack stack) {
      return stack != null && stack.getItem().isValidArmor(stack, this.armorIndex, this.player);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getBackgroundIconIndex() {
      return ArmorItem.getBackgroundIcon(this.armorIndex);
   }
}

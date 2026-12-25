package com.fiskmods.heroes.common.compat.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Stub fiel de net.minecraft.item.ItemSeeds (1.7.10) — removida no 1.20.1. */
public class ItemSeeds extends Item {
   public Object crops;
   public Object soilBlockID;

   public ItemSeeds(Object crops, Object soil) {
      super(new Item.Properties());
      this.crops = crops;
      this.soilBlockID = soil;
   }

   public boolean onItemUse(ItemStack stack, Object player, Object world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
      return false;
   }
}

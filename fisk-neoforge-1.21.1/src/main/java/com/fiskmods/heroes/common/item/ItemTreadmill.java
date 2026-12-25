package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Port fiel de ItemTreadmill (1.7.10): block item custom do treadmill (NBT fiel na fase 3). */
public class ItemTreadmill extends BlockItem {
   public ItemTreadmill(Block block) {
      super(block, new Item.Properties());
   }
}

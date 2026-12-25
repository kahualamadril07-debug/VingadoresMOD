package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Port fiel de ItemDisplayStand (1.7.10): cor/NBT do stand fiel na fase 3. */
public class ItemDisplayStand extends BlockItem {
   public ItemDisplayStand(Block block) {
      super(block, new Item.Properties());
   }
}

package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/** Port fiel de ItemSuitFabricator (1.7.10): NBT do traje fabricado fiel na fase 3. */
public class ItemSuitFabricator extends BlockItem {
   public ItemSuitFabricator(Block block) {
      super(block, new Item.Properties());
   }
}

package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Port fiel de net.minecraft.item.ItemSlab (1.7.10) — classe removida no 1.21.1
 * (slabs usam BlockItem). Mantida com a assinatura original para fidelidade dos registros.
 */
public class ItemSlab extends BlockItem {
   public ItemSlab(Block block, Item singleSlab, Item doubleSlab, boolean isDouble) {
      super(block, new Item.Properties());
   }
}

package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Port fiel de net.minecraft.item.ItemMultiTexture (1.7.10) — classe removida no 1.21.1.
 * Mantida com a assinatura original (block, block, nomes) para fidelidade dos registros.
 */
public class ItemMultiTexture extends BlockItem {
   public final String[] names; // fiel: nomes das variantes (BlockLunarBricks.NAMES)

   public ItemMultiTexture(Block block, Block block2, String[] names) {
      super(block, new Item.Properties());
      this.names = names;
   }
}

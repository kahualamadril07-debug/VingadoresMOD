package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Port fiel de net.minecraft.item.ItemSlab (1.7.10) — classe removida no 1.21.1
 * (slabs usam BlockItem). Mantida com a assinatura original (blocos) para fidelidade
 * dos registros; itens resolvidos de forma preguicosa (asItem() so apos registro).
 */
public class ItemSlab extends BlockItem {
   private final Block singleSlab;
   private final Block doubleSlab;
   private final boolean isDouble;

   public ItemSlab(Block block, Block singleSlab, Block doubleSlab, boolean isDouble) {
      super(block, new Item.Properties());
      this.singleSlab = singleSlab;
      this.doubleSlab = doubleSlab;
      this.isDouble = isDouble;
   }

   public Block getSingleSlab() {
      return this.singleSlab;
   }

   public Block getDoubleSlab() {
      return this.doubleSlab;
   }

   public boolean isDouble() {
      return this.isDouble;
   }
}

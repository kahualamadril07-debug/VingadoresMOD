package com.fiskmods.heroes.common;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class BlockStack {
   public Block block;
   public int metadata;

   public BlockStack(Block block, int metadata) {
      this.block = block;
      this.metadata = metadata;
   }

   public BlockStack(Block block) {
      this(block, 0);
   }

   public static BlockStack fromItemStack(ItemStack stack) {
      return stack != null && stack.func_77973_b() instanceof ItemBlock
         ? new BlockStack(Block.func_149634_a(stack.func_77973_b()), stack.func_77960_j())
         : null;
   }

   public static ItemStack toItemStackSafe(BlockStack stack) {
      return stack != null && stack.block != null && stack.block != Blocks.field_150350_a ? new ItemStack(stack.block, 1, stack.metadata) : null;
   }

   public static String toStringSafe(BlockStack stack) {
      return stack != null ? stack.toString() : "empty";
   }

   public static BlockStack fromString(String id) {
      if (id != null) {
         int metadata = 0;
         if (id.contains("@")) {
            metadata = Integer.valueOf(id.substring(id.lastIndexOf("@") + 1));
            id = id.substring(0, id.lastIndexOf("@"));
         }

         Block block = (Block)Block.field_149771_c.func_82594_a(id);
         if (block != null) {
            return new BlockStack(block, metadata);
         }
      }

      return null;
   }

   public BlockStack copy() {
      return new BlockStack(this.block, this.metadata);
   }

   @Override
   public int hashCode() {
      return Block.field_149771_c.func_148757_b(this.block) | this.metadata << 28;
   }

   @Override
   public String toString() {
      return Block.field_149771_c.func_148750_c(this.block) + "@" + this.metadata;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      }

      if (!(obj instanceof BlockStack)) {
         return false;
      }

      BlockStack stack = (BlockStack)obj;
      return stack.block == this.block && stack.metadata == this.metadata;
   }
}

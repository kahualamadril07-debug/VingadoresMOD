package com.fiskmods.heroes.common;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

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
      return stack != null && stack.getItem() instanceof BlockItem
         ? new BlockStack(Block.getBlockFromItem(stack.getItem()), stack.getDamageValue())
         : null;
   }

   public static ItemStack toItemStackSafe(BlockStack stack) {
      return stack != null && stack.block != null && stack.block != Blocks.air ? new ItemStack(stack.block, 1, stack.metadata) : null;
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

         Block block = (Block)Block.blockRegistry.getObject(id);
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
      return Block.blockRegistry.getIDForObject(this.block) | this.metadata << 28;
   }

   @Override
   public String toString() {
      return Block.blockRegistry.getNameForObject(this.block) + "@" + this.metadata;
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

package com.fiskmods.heroes.common;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Port fiel de BlockStack (1.7.10): bloco + metadata — lógica original integral. */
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
      return stack != null && stack.getItem() instanceof BlockItem blockItem
         ? new BlockStack(blockItem.getBlock(), 0)
         : null;
   }

   public static ItemStack toItemStackSafe(BlockStack stack) {
      return stack != null && stack.block != null && stack.block != Blocks.AIR ? new ItemStack(stack.block, 1) : null;
   }

   // fiel: toStringSafe/fromStringSafe (serialização original)
   public static String toStringSafe(BlockStack stack) {
      return stack != null && stack.block != null ? net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(stack.block) + (stack.metadata > 0 ? "@" + stack.metadata : "") : "";
   }

   public static BlockStack fromStringSafe(String s) {
      return fromString(s);
   }

   // fiel: fromString original — "modid:nome[@metadata]" via registro de blocos
   public static BlockStack fromString(String id) {
      if (id != null) {
         int metadata = 0;
         if (id.contains("@")) {
            metadata = Integer.valueOf(id.substring(id.lastIndexOf("@") + 1));
            id = id.substring(0, id.lastIndexOf("@"));
         }

         Block block = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.tryParse(id));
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
      return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getId(this.block) | this.metadata << 28;
   }

   @Override
   public String toString() {
      return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(this.block) + "@" + this.metadata;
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

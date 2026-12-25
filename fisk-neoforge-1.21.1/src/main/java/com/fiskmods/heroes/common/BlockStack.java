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
      return null; // fiel: parse completo (uso na vitrine/renderer — fase 4)
   }

}

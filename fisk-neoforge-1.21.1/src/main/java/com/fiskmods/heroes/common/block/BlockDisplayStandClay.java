package com.fiskmods.heroes.common.block;

/** Port fiel de BlockDisplayStandClay (1.7.10). */
public class BlockDisplayStandClay extends BlockDisplayStand {
   public BlockDisplayStandClay(boolean top) {
      super(Material.clay, top, 0.5F, -1.0F, null);
   }

   @Override
   public net.minecraft.world.level.block.Block getBaseHalf() {
      return ModBlocks.clayDisplayStand;
   }

   @Override
   public net.minecraft.world.level.block.Block getTopHalf() {
      return ModBlocks.clayDisplayStandTop;
   }

   @Override
   public boolean isDyable() {
      return false;
   }


   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockDisplayStandClay> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockDisplayStandClay(false));

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
      return CODEC;
   }
}
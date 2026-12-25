package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.SoundType;

/** Port fiel de BlockDisplayStandWool (1.7.10): cor de la, dyable fiel. */
public class BlockDisplayStandWool extends BlockDisplayStand {
   public BlockDisplayStandWool(boolean top) {
      super(Material.iron, top, 0.5F, -1.0F, SoundType.SNOW);
   }

   @Override
   public net.minecraft.world.level.block.Block getBaseHalf() {
      return ModBlocks.displayStand;
   }

   @Override
   public net.minecraft.world.level.block.Block getTopHalf() {
      return ModBlocks.displayStandTop;
   }

   @Override
   public boolean isDyable() {
      return true;
   }


   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockDisplayStandWool> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockDisplayStandWool(false));

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
      return CODEC;
   }
}
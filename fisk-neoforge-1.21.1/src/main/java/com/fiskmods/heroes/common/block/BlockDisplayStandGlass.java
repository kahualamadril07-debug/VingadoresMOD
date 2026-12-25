package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.SoundType;

/** Port fiel de BlockDisplayStandGlass (1.7.10): vidro, nao dyable fiel. */
public class BlockDisplayStandGlass extends BlockDisplayStand {
   public BlockDisplayStandGlass(boolean top) {
      super(Material.cloth, top, 0.5F, -1.0F, SoundType.GLASS);
   }

   @Override
   public net.minecraft.world.level.block.Block getBaseHalf() {
      return ModBlocks.glassDisplayStand;
   }

   @Override
   public net.minecraft.world.level.block.Block getTopHalf() {
      return ModBlocks.glassDisplayStandTop;
   }

   @Override
   public boolean isDyable() {
      return false;
   }


   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockDisplayStandGlass> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockDisplayStandGlass(false));

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
      return CODEC;
   }
}
package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.SoundType;

/** Port fiel de BlockLunarSoil (1.7.10). BlockFalling -> FallingBlock 1.21.1. Som gravel fiel. */
public class BlockLunarSoil extends FallingBlock {
   private String harvestToolClass;
   private int harvestLevel;

   public BlockLunarSoil() {
      this(-1.0F);
   }

   public BlockLunarSoil(float hardness) {
      super(Material.props(Material.sand, hardness, -1.0F, -1.0F, SoundType.GRAVEL));
      this.setHarvestLvl("shovel", 0);
   }

   public BlockLunarSoil setHarvestLvl(String toolClass, int level) {
      this.harvestToolClass = toolClass;
      this.harvestLevel = level;
      return this;
   }


   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockLunarSoil> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockLunarSoil());

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.FallingBlock> codec() {
      return CODEC;
   }
}
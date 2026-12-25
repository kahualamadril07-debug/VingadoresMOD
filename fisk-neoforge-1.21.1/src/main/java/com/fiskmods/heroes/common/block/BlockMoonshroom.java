package com.fiskmods.heroes.common.block;

/** Port fiel de BlockMoonshroom (1.7.10): BlockBush -> BushBlock 1.21.1; WorldGenBigMoonshroom na fase 3. */
public class BlockMoonshroom extends net.minecraft.world.level.block.BushBlock {
   private java.util.Random rand = new java.util.Random();

   public BlockMoonshroom() {
      this(-1.0F);
   }

   public BlockMoonshroom(float light) {
      super(Material.props(Material.plants, 0.0F, -1.0F, light, net.minecraft.world.level.block.SoundType.GRASS));
   }


   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockMoonshroom> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockMoonshroom());

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BushBlock> codec() {
      return CODEC;
   }
}
package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;

/** Port fiel de BlockPizza (1.7.10). Caixa original fiel: 1.5/16..14.5/16. */
public class BlockPizza extends BaseEntityBlock {
   private static final VoxelShape SHAPE = Shapes.box(0.0625F * 1.5F, 0.0F, 0.0625F * 1.5F, 0.0625F * 14.5F, 0.0625F, 0.0625F * 14.5F);

   public BlockPizza() {
      this(-1.0F);
   }

   public BlockPizza(float hardness) {
      super(Material.props(Material.cake, hardness, -1.0F, -1.0F, com.fiskmods.heroes.client.sound.SHSounds.BLOCK_PIZZA).noOcclusion());
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityPizza(pos, state);
   }


   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockPizza> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockPizza());

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
      return CODEC;
   }
}
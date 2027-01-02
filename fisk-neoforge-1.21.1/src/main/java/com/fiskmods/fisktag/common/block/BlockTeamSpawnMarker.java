package com.fiskmods.fisktag.common.block;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Port fiel de BlockTeamSpawnMarker (1.7.10): marcador de spawn sem colisao.
 *  NOTA (1.21.1): o clique que alterna o time (SpawnTeam) e a rotacao por yaw do jogador
 *  ficam adiados com o lote de schematics/sessao (SpawnTeam nao portado ainda). */
public class BlockTeamSpawnMarker extends DirectionalBlock implements IMarkerBlock {
   private static final int[] ROTATION_MATRIX = new int[]{2, 5, 3, 4};

   // fiel: codec obrigatorio do 1.21.1 (DirectionalBlock abstrato — molde BlockDensityAnomaly)
   private static final com.mojang.serialization.MapCodec<BlockTeamSpawnMarker> CODEC = Block.simpleCodec(props -> new BlockTeamSpawnMarker());

   @Override
   public com.mojang.serialization.MapCodec<BlockTeamSpawnMarker> codec() {
      return CODEC;
   }

   public BlockTeamSpawnMarker() {
      super(
         Block.Properties.of()
            .mapColor(MapColor.NONE)
            .strength(-1.0F, 6000000.0F)
            .noOcclusion()
            .noLootTable()
      );
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
   }

   // 1.21.1: DirectionalBlock nao registra o FACING — a subclasse define (padrao vanilla)
   @Override
   protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(FACING);
   }

   @Override
   protected VoxelShape getCollisionShape(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }
}

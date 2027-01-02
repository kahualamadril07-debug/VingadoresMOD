package com.fiskmods.fisktag.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Port fiel de BlockObjectiveMarker (1.7.10): marcador de objetivo sem colisao.
 *  NOTA (1.21.1): o clique que cicla o tipo do objetivo (ObjectiveLocation) adiado com o lote de schematics/sessao. */
public class BlockObjectiveMarker extends Block implements IMarkerBlock {
   public BlockObjectiveMarker() {
      super(
         Block.Properties.of()
            .mapColor(MapColor.NONE)
            .strength(-1.0F, 6000000.0F)
            .noOcclusion()
            .noLootTable()
      );
   }

   @Override
   protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }
}

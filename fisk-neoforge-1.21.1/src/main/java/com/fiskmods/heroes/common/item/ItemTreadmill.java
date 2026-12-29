package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.block.BlockTreadmill;
import com.fiskmods.heroes.common.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

// fiel: ItemTreadmill original (1.7.10) integral — coloca a esteira de dois blocos (trás + frente)
// somente no topo de células vazias sobre superfícies sólidas, na direção do olhar do jogador;
// sem som de colocação, como no original.
// NOTA (1.21.1): a metadata vira FACING + FRONT (molde BlockSuitFabricator/ItemSuitFabricator);
// o cliente responde SUCCESS sem colocar (predição moderna, molde ItemSuitFabricator).
public class ItemTreadmill extends BlockItem {
   public ItemTreadmill(Block block) {
      super(block, new Item.Properties());
   }

   // fiel: func_77648_a (onItemUse) — colocação das duas metades
   @Override
   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      if (level.isClientSide()) {
         return InteractionResult.SUCCESS;
      }

      if (context.getClickedFace() != Direction.UP) {
         return InteractionResult.PASS;
      }

      Player player = context.getPlayer();
      if (player == null) {
         return InteractionResult.PASS;
      }

      ItemStack stack = context.getItemInHand();
      Direction side = context.getClickedFace();
      BlockPos pos = context.getClickedPos().above();
      int dir = Mth.floor(player.getYRot() * 4.0F / 360.0F + 0.5F) & 3;
      int b0 = BlockTreadmill.directions[dir][0];
      int b1 = BlockTreadmill.directions[dir][1];
      BlockPos frontPos = pos.offset(b0, 0, b1);
      if (!player.mayUseItemAt(pos, side, stack) || !player.mayUseItemAt(frontPos, side, stack)) {
         return InteractionResult.PASS;
      }

      Direction facing = switch (dir) {
         case 0 -> Direction.SOUTH;
         case 1 -> Direction.WEST;
         case 2 -> Direction.NORTH;
         default -> Direction.EAST;
      };
      if (level.isEmptyBlock(pos)
         && level.isEmptyBlock(frontPos)
         && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)
         && level.getBlockState(frontPos.below()).isFaceSturdy(level, frontPos.below(), Direction.UP)) {
         BlockState back = ModBlocks.treadmill.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing);
         if (level.setBlock(pos, back, 3) && level.getBlockState(pos).getBlock() == ModBlocks.treadmill) {
            level.setBlock(frontPos, back.setValue(BlockTreadmill.FRONT, true), 3);
         }

         stack.shrink(1);
         return InteractionResult.SUCCESS;
      }

      return InteractionResult.PASS;
   }
}

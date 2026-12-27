package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.block.BlockSuitFabricator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

// fiel: ItemSuitFabricator original (1.7.10) integral — posiciona base + bloco frontal (horizontal, ou vertical se o olhar do jogador passar do vão) numa única peça
// NOTA (1.21.1): metadata vira properties do bloco (FACING/VERTICAL/FRONT); neve em camada única força colocar no topo; som de colocação via SoundType.
public class ItemSuitFabricator extends BlockItem {
   public ItemSuitFabricator(Block block) {
      super(block, new Item.Properties());
   }

   // fiel: func_77648_a (onItemUse) original
   @Override
   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      if (level.isClientSide()) {
         return InteractionResult.SUCCESS;
      }

      Player player = context.getPlayer();
      ItemStack stack = context.getItemInHand();
      BlockPos pos = context.getClickedPos();
      Direction side = context.getClickedFace();
      BlockState clicked = level.getBlockState(pos);
      if (clicked.is(Blocks.SNOW) && clicked.getValue(SnowLayerBlock.LAYERS) == 1) {
         side = Direction.UP;
      } else if (!this.canReplaceAt(level, pos)) {
         pos = pos.relative(side);
      }

      int dir = (int)Math.floor(player.getYRot() * 4.0F / 360.0F + 0.5) & 3;
      int x1 = BlockSuitFabricator.DIRECTIONS[dir][0];
      int z1 = BlockSuitFabricator.DIRECTIONS[dir][1];
      int y1 = 0;
      int i = 0;
      if (Math.abs(player.getX() - pos.getX()) < 2.0 && Math.abs(player.getZ() - pos.getZ()) < 2.0) {
         double d0 = player.getY() + 1.82 - player.getEyeHeight();
         if (d0 - pos.getY() > 2.0 || pos.getY() - d0 > 0.0) {
            i = 1;
            z1 = 0;
            x1 = 0;
            y1++;
            if (pos.getY() + y1 >= 255) {
               return InteractionResult.FAIL;
            }
         }
      }

      Direction facing = BlockSuitFabricator.directionByIndex(dir);
      while (i < 2) {
         BlockPos basePos = pos.offset(x1, y1, z1);
         BlockPos frontPos = i == 1 ? basePos.above() : basePos.relative(facing);
         if (player.mayUseItemAt(basePos, side, stack)
            && player.mayUseItemAt(frontPos, side, stack)
            && this.canReplaceAt(level, basePos)
            && this.canReplaceAt(level, frontPos)) {
            BlockState baseState = this.getBlock()
               .defaultBlockState()
               .setValue(HorizontalDirectionalBlock.FACING, facing)
               .setValue(BlockSuitFabricator.VERTICAL, i == 1)
               .setValue(BlockSuitFabricator.FRONT, false);
            level.setBlock(basePos, baseState, 3);
            if (level.getBlockState(basePos).getBlock() == this.getBlock()) {
               level.setBlock(frontPos, baseState.setValue(BlockSuitFabricator.FRONT, true), 3);
            }

            stack.shrink(1);
            net.minecraft.world.level.block.SoundType soundType = baseState.getSoundType(level, basePos, player);
            level.playSound(player, basePos, soundType.getPlaceSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
            return InteractionResult.SUCCESS;
         }

         z1 = 0;
         x1 = 0;
         y1++;
         if (pos.getY() + y1 >= 255) {
            return InteractionResult.FAIL;
         }

         i++;
      }

      return InteractionResult.FAIL;
   }

   // fiel: canReplaceAt original — grama alta/vegetação ou bloco substituível
   private boolean canReplaceAt(Level level, BlockPos pos) {
      BlockState state = level.getBlockState(pos);
      return state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN) || state.is(Blocks.LARGE_FERN) || state.canBeReplaced();
   }
}

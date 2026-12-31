package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.tileentity.TileEntityIceLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

// fiel: ItemIceLayer original (1.7.10) integral — clicar numa camada existente a engrossa
// (+4, até 64, se ninguém estiver dentro da caixa e sem agachar); senão coloca uma camada nova
// (espessura 4) com a lógica de deslocamento do ItemBlock 1.7 (videira/grama/arbusto e blocos
// substituíveis ficam na célula clicada).
// NOTA (1.21.1): o som de colocação toca duas vezes como no original (o placeBlockAt interno do
// ItemBlock + o explícito do ItemIceLayer — bug fiel); a guarda de altura vira
// getMaxBuildHeight()-1 (o y==255 e o material sólido packedIce de 1.7); o canPlaceBlockOnSide
// do cliente (func_150936_a) sem equivalente (a validade moderna mora no BlockPlaceContext);
// a forma/colisão por espessura e direção dependem do BlockIceLayer integral (lote próprio —
// o port usa a forma cheia do stub).
public class ItemIceLayer extends BlockItem {
   public ItemIceLayer(Block block) {
      super(block, new Item.Properties());
   }

   // fiel: func_77648_a (onItemUse) — engrossar ou colocar a camada de gelo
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
      if (stack.isEmpty()) {
         return InteractionResult.PASS;
      }

      if (player == null || !player.mayUseItemAt(pos, side, stack)) {
         return InteractionResult.PASS;
      }

      BlockState clickedState = level.getBlockState(pos);
      Block clickedBlock = clickedState.getBlock();
      if (clickedBlock == ModBlocks.iceLayer && level.getBlockEntity(pos) instanceof TileEntityIceLayer tile) {
         AABB collisionBox = clickedState.getCollisionShape(level, pos).bounds().move(pos.getX(), pos.getY(), pos.getZ());
         // fiel: checkNoEntityCollision (func_72855_b decodificado) + sem agachar
         if (tile.thickness < 64 && level.getEntities(null, collisionBox).isEmpty() && !player.isShiftKeyDown()) {
            SoundType soundType = clickedState.getSoundType(level, pos, player);
            level.playSound(player, pos, soundType.getPlaceSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
            tile.thickness += 4;
            tile.setChanged();
            stack.shrink(1);
            return InteractionResult.SUCCESS;
         }
      }

      if (clickedBlock != Blocks.VINE && clickedBlock != Blocks.SHORT_GRASS && clickedBlock != Blocks.DEAD_BUSH && !clickedState.canBeReplaced()) {
         pos = pos.relative(side);
      }

      if (stack.isEmpty()) {
         return InteractionResult.PASS;
      }

      if (!player.mayUseItemAt(pos, side, stack)) {
         return InteractionResult.PASS;
      }

      if (pos.getY() >= level.getMaxBuildHeight() - 1) {
         return InteractionResult.PASS;
      }

      Block block = this.getBlock();
      BlockHitResult hit = new BlockHitResult(context.getClickLocation(), side, pos, false);
      BlockState placedState = block.getStateForPlacement(new BlockPlaceContext(player, context.getHand(), stack, hit));
      BlockState existing = level.getBlockState(pos);
      // fiel: func_147472_a (canPlace) — célula substituível, mesmo bloco ou suporte válido
      if (placedState == null || !(existing.canBeReplaced() || existing.getBlock() == block || placedState.canSurvive(level, pos))) {
         return InteractionResult.PASS;
      }

      if (level.setBlock(pos, placedState, 3)) {
         if (level.getBlockState(pos).getBlock() == block) {
            block.setPlacedBy(level, pos, placedState, player, stack);
         }

         SoundType soundType = placedState.getSoundType(level, pos, player);
         level.playSound(player, pos, soundType.getPlaceSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
         if (level.getBlockEntity(pos) instanceof TileEntityIceLayer tile) {
            tile.thickness = 4;
            tile.setChanged();
         }

         // fiel: som explícito após o placeBlockAt (bug fiel: toca duas vezes, como no 1.7)
         level.playSound(player, pos, soundType.getPlaceSound(), SoundSource.BLOCKS, (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
         stack.shrink(1);
      }

      return InteractionResult.SUCCESS;
   }
}

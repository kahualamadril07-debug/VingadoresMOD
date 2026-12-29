package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaBox;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: BlockPizzaBox original (1.7.10) integral — caixa de pizza com tampa abrível: aberta e vazia
// (metadata > 7) recebe uma pizza do item segurado; aberta com pizza delega o comer ao BlockPizza;
// demais cliques alternam a tampa; ao quebrar, a caixa cai com a pizza embutida (dano = metadata < 8)
// NOTA (1.21.1): func_149643_k (passes do renderer) e os subitens criativos (dano 0/8) viram modelo/evento
// (assets F6/F7).
public class BlockPizzaBox extends BlockPizza {
   private static final VoxelShape SHAPE = Shapes.box(0.0625, 0.0, 0.0625, 0.9375, 0.125, 0.9375);

   public BlockPizzaBox() {
      super(0.1F);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityPizzaBox(pos, state);
   }

   // fiel: func_149676_a (setBlockBounds) do original — caixa menor que a da pizza simples
   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   // fiel: update da tile 1.7 (func_145845_h da caixa) via ticker do bloco
   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((TileEntityPizzaBox)tile).tick();
   }

   // fiel: func_149689_a (onBlockPlacedBy) — super (pizza/metadata) + rotação da caixa pelo yaw do jogador
   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      super.setPlacedBy(level, pos, state, placer, stack);
      if (level.getBlockEntity(pos) instanceof TileEntityPizzaBox tile) {
         int rot = Mth.floor(placer.getYRot() * 4.0F / 360.0F + 0.5F) & 3;
         tile.rotation = rot == 1 ? 3 : (rot == 3 ? 1 : rot);
         tile.setChanged();
      }
   }

   // fiel: func_149727_a (onBlockActivated) — inserir pizza / comer / alternar a tampa
   @Override
   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (level.getBlockEntity(pos) instanceof TileEntityPizzaBox tile) {
         int metadata = state.getValue(METADATA);
         if (tile.isOpen()) {
            if (metadata > 7) {
               ItemStack held = player.getItemInHand(hand);
               if (!held.isEmpty() && held.getItem() == ModBlocks.pizza.asItem()) {
                  tile.pizza = ItemPizza.get(held);
                  tile.setChanged();
                  level.setBlock(pos, state.setValue(METADATA, held.getDamageValue()), 2);
                  level.playSound(player, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SHSounds.BLOCK_PIZZA_STEP.getEvent(), SoundSource.BLOCKS, 1.0F, 0.5F);
                  if (!player.getAbilities().instabuild) {
                     held.shrink(1);
                     if (held.isEmpty()) {
                        player.setItemInHand(hand, ItemStack.EMPTY);
                     }
                  }

                  return ItemInteractionResult.SUCCESS;
               }
            } else if (!player.isShiftKeyDown()) {
               return super.useItemOn(stack, state, level, pos, player, hand, hit);
            }
         }

         if (!level.isClientSide()) {
            tile.setOpen(!tile.isOpen());
         }

         return ItemInteractionResult.SUCCESS;
      }

      return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
   }

   // fiel: removedByPlayer original — a caixa quebrada cai como item com dano = metadata e a pizza
   // embutida (se houver e metadata < 8), com espalhamento aleatório e delay de pickup padrão
   // NOTA (1.21.1): removedByPlayer(1.7) vira onDestroyedByPlayer; drop padrão substituído (sem loot table)
   @Override
   public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
      if (!level.isClientSide() && !player.getAbilities().instabuild) {
         int metadata = state.getValue(METADATA);
         ItemStack stack = new ItemStack(this);
         stack.setDamageValue(metadata);
         if (level.getBlockEntity(pos) instanceof TileEntityPizza tile && tile.pizza != null && metadata < 8) {
            ItemPizza.set(stack, tile.pizza);
         }

         float f = 0.7F;
         double d0 = level.random.nextFloat() * f + (1.0F - f) * 0.5;
         double d1 = level.random.nextFloat() * f + (1.0F - f) * 0.5;
         double d2 = level.random.nextFloat() * f + (1.0F - f) * 0.5;
         ItemEntity entityItem = new ItemEntity(level, pos.getX() + d0, pos.getY() + d1, pos.getZ() + d2, stack);
         entityItem.setDefaultPickUpDelay();
         level.addFreshEntity(entityItem);
      }
      return true;
   }
}

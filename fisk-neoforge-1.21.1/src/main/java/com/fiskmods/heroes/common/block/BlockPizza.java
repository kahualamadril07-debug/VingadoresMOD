package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: BlockPizza original (1.7.10) integral — pizza colocada no chão (metadata = dano do item colocado,
// avançando a cada mordida); comer aplica os efeitos da pizza e some na última mordida (só neste bloco)
// NOTA (1.21.1): a metadata 1.7 vira a propriedade METADATA (0..15); drops nulos do original ficam sem
// loot table (datapack F7) — nada cai ao quebrar a pizza simples.
public class BlockPizza extends BaseEntityBlock {
   public static final IntegerProperty METADATA = IntegerProperty.create("metadata", 0, 15);
   private static final VoxelShape SHAPE = Shapes.box(0.0625F * 1.5F, 0.0F, 0.0625F * 1.5F, 0.0625F * 14.5F, 0.0625F, 0.0625F * 14.5F);

   public BlockPizza() {
      this(-1.0F);
   }

   public BlockPizza(float hardness) {
      super(Material.props(Material.cake, hardness, -1.0F, -1.0F, SHSounds.BLOCK_PIZZA).noOcclusion());
      this.registerDefaultState(this.stateDefinition.any().setValue(METADATA, 0));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(METADATA);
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
   private static final MapCodec<BlockPizza> CODEC = Block.simpleCodec(props -> new BlockPizza());

   @Override
   public MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   // fiel: func_149689_a (onBlockPlacedBy) — a pizza do item colocado e a metadata = dano do stack
   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (level.getBlockEntity(pos) instanceof TileEntityPizza tile) {
         tile.pizza = ItemPizza.get(stack);
         tile.setChanged();
      }

      level.setBlock(pos, state.setValue(METADATA, Math.min(stack.getDamageValue(), 15)), 2);
   }

   // fiel: func_149727_a (onBlockActivated)
   @Override
   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      this.tryEat(level, pos, state, player);
      return ItemInteractionResult.SUCCESS;
   }

   // fiel: tryEat original — canEat(true) é sempre verdade no original; efeitos + som de passo;
   // na última mordida (metadata 7) o bloco pizza some, a caixa só avança p/ 8 (vazia)
   protected void tryEat(Level level, BlockPos pos, BlockState state, Player player) {
      int metadata = state.getValue(METADATA);
      if (metadata <= 7) {
         if (level.getBlockEntity(pos) instanceof TileEntityPizza tile) {
            Pizza pizza = tile.pizza;
            if (pizza == null) {
               pizza = new Pizza();
            }

            pizza.applyEffects(player);
         }

         level.playSound(player, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SHSounds.BLOCK_PIZZA_STEP.getEvent(), SoundSource.BLOCKS, 1.0F, 1.5F);
         if (metadata >= 7 && this == ModBlocks.pizza) {
            level.destroyBlock(pos, false);
         } else {
            level.setBlock(pos, state.setValue(METADATA, Math.min(metadata + 1, 15)), 2);
         }
      }
   }

   // fiel: func_149742_c (canPlaceBlockAt) + func_149718_j (canBlockStay) — suporte sólido embaixo
   @Override
   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return super.canSurvive(state, level, pos) && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP);
   }

   // fiel: func_149695_a (onNeighborBlockChange) — sem suporte, some
   @Override
   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
      super.neighborChanged(state, level, pos, neighbor, neighborPos, movedByPiston);
      if (!this.canSurvive(state, level, pos)) {
         level.destroyBlock(pos, false);
      }
   }
}

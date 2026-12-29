package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityAlloySmeltery;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;

// fiel: BlockAlloySmeltery original (1.7.10) integral — fornalha dupla (alloy_smeltery/alloy_smeltery_lit),
// facing por vizinhos opacos ao colocar + rotação pelo yaw, partículas no front aceso, comparator pelo
// conteúdo, spill do inventário ao quebrar
// NOTA (1.21.1): GUI id 7 adiada (F7); drops de quebra via loot table F7 (o original dropava o smeltery
// apagado — func_149650_a); ícones/renderer customizado (RenderBlockAlloySmeltery) viram modelo (assets F6);
// a cópia de inventário/campos no setState aguarda o tile integral. CODEC fiel ao stub (constrói apagado).
public class BlockAlloySmeltery extends BaseEntityBlock {
   private final boolean isBurning;
   private static boolean updatingState;

   public BlockAlloySmeltery(boolean burning) {
      this(burning, -1.0F);
   }

   public BlockAlloySmeltery(boolean burning, float light) {
      super(Material.props(Material.rock, 5.0F, 10.0F, light, Material.SOUND_STONE));
      this.isBurning = burning;
      this.registerDefaultState(this.stateDefinition.any().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(HorizontalDirectionalBlock.FACING);
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final MapCodec<BlockAlloySmeltery> CODEC = Block.simpleCodec(props -> new BlockAlloySmeltery(false));

   @Override
   public MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityAlloySmeltery(pos, state);
   }

   // fiel: update da tile 1.7 (func_145845_h) via ticker do bloco
   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((TileEntityAlloySmeltery)tile).tick();
   }

   // fiel: func_149727_a (onBlockActivated) — abre a GUI 7 (adiada) se editável e com a tile presente
   @Override
   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (player.mayUseItemAt(pos, hit.getDirection(), stack) && level.getBlockEntity(pos) instanceof TileEntityAlloySmeltery) {
         // fiel: openGui("fiskheroes", 7) original — GUI do smeltery adiada (F7)
      }

      return ItemInteractionResult.SUCCESS;
   }

   // fiel: func_149726_b (onBlockAdded) + setDefaultFacing — facing longe do bloco opaco vizinho
   @Override
   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
      super.onPlace(state, level, pos, oldState, movedByPiston);
      this.setDefaultFacing(level, pos, state);
   }

   private void setDefaultFacing(Level level, BlockPos pos, BlockState state) {
      if (!level.isClientSide() && !updatingState) {
         Direction direction = Direction.SOUTH;
         if (isFullBlock(level, pos.north(), Direction.SOUTH) && !isFullBlock(level, pos.south(), Direction.NORTH)) {
            direction = Direction.SOUTH;
         }

         if (isFullBlock(level, pos.south(), Direction.NORTH) && !isFullBlock(level, pos.north(), Direction.SOUTH)) {
            direction = Direction.NORTH;
         }

         if (isFullBlock(level, pos.west(), Direction.EAST) && !isFullBlock(level, pos.east(), Direction.WEST)) {
            direction = Direction.EAST;
         }

         if (isFullBlock(level, pos.east(), Direction.WEST) && !isFullBlock(level, pos.west(), Direction.EAST)) {
            direction = Direction.WEST;
         }

         level.setBlock(pos, state.setValue(HorizontalDirectionalBlock.FACING, direction), 2);
      }
   }

   private static boolean isFullBlock(Level level, BlockPos pos, Direction face) {
      return level.getBlockState(pos).isFaceSturdy(level, pos, face);
   }

   // fiel: setState original — troca lit/unlit preservando a rotação (e a tile; cópia manual no tile integral)
   public static void setState(boolean burning, Level level, BlockPos pos) {
      BlockState oldState = level.getBlockState(pos);
      BlockEntity oldTile = level.getBlockEntity(pos);
      updatingState = true;
      level.setBlock(
         pos,
         (burning ? ModBlocks.alloySmelteryLit : ModBlocks.alloySmeltery).defaultBlockState()
            .setValue(HorizontalDirectionalBlock.FACING, oldState.getValue(HorizontalDirectionalBlock.FACING)),
         3
      );
      updatingState = false;
      if (oldTile instanceof TileEntityAlloySmeltery oldSmeltery && level.getBlockEntity(pos) instanceof TileEntityAlloySmeltery newSmeltery && newSmeltery != oldSmeltery) {
         // fiel: validate + re-add do original (cópia manual de inventário/campos, molde PizzaOven)
         newSmeltery.setItemStacks(oldSmeltery.getItemStacks().clone());
         newSmeltery.fuelAmount = oldSmeltery.fuelAmount;
         newSmeltery.burnTime = oldSmeltery.burnTime;
         newSmeltery.setChanged();
      }
   }

   // fiel: func_149689_a (onBlockPlacedBy) — rotação oposta ao olhar do jogador (molde BulletPress)
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return this.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, context.getHorizontalDirection().getOpposite());
   }

   // fiel: func_149734_b (randomDisplayTick) — fumaça e chama saindo do front quando aceso
   @Override
   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (this.isBurning) {
         float f = pos.getX() + 0.5F;
         float f1 = pos.getY() + 0.0F + random.nextFloat() * 6.0F / 16.0F;
         float f2 = pos.getZ() + 0.5F;
         float f3 = 0.52F;
         float f4 = random.nextFloat() * 0.6F - 0.3F;
         Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
         if (facing == Direction.WEST) {
            level.addParticle(ParticleTypes.SMOKE, f - f3, f1, f2 + f4, 0.0, 0.0, 0.0);
            level.addParticle(ParticleTypes.FLAME, f - f3, f1, f2 + f4, 0.0, 0.0, 0.0);
         } else if (facing == Direction.EAST) {
            level.addParticle(ParticleTypes.SMOKE, f + f3, f1, f2 + f4, 0.0, 0.0, 0.0);
            level.addParticle(ParticleTypes.FLAME, f + f3, f1, f2 + f4, 0.0, 0.0, 0.0);
         } else if (facing == Direction.NORTH) {
            level.addParticle(ParticleTypes.SMOKE, f + f4, f1, f2 - f3, 0.0, 0.0, 0.0);
            level.addParticle(ParticleTypes.FLAME, f + f4, f1, f2 - f3, 0.0, 0.0, 0.0);
         } else if (facing == Direction.SOUTH) {
            level.addParticle(ParticleTypes.SMOKE, f + f4, f1, f2 + f3, 0.0, 0.0, 0.0);
            level.addParticle(ParticleTypes.FLAME, f + f4, f1, f2 + f3, 0.0, 0.0, 0.0);
         }
      }
   }

   // fiel: func_149749_a (breakBlock) — conteúdo dropado ao remover (troca lit/unlit não dropa)
   @Override
   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!updatingState && !state.is(newState.getBlock())) {
         FiskServerUtils.dropItems(level, pos.getX(), pos.getY(), pos.getZ());
      }

      super.onRemove(state, level, pos, newState, movedByPiston);
   }

   // fiel: func_149694_d (getPickBlock) original — sempre o smeltery apagado no creative
   @Override
   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      return new ItemStack(ModBlocks.alloySmeltery.asItem());
   }

   // fiel: func_149740_M (hasComparatorInputOverride) original
   @Override
   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   // fiel: func_149736_g (getComparatorInputOverride) original — sinal pelo conteúdo (Container.func_94526_b)
   @Override
   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      if (level.getBlockEntity(pos) instanceof Container container) {
         int filled = 0;
         float f = 0.0F;

         for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
               f += (float)stack.getCount() / (float)Math.min(container.getMaxStackSize(), stack.getMaxStackSize());
               filled++;
            }
         }

         f /= (float)container.getContainerSize();
         return Mth.floor(f * 14.0F) + (filled > 0 ? 1 : 0);
      }

      return 0;
   }
}

package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHTileHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: BlockSuitFabricator original (1.7.10) integral — estrutura de 2 blocos (base com tile + bloco frontal), vertical ou horizontal conforme o olhar do jogador; redstone por progresso de impressão; saída pelo clique
// NOTA (1.21.1): metadata vira properties (FACING/VERTICAL/FRONT) com helpers int mantidos p/ tile/renderer; limites 1.7 (func_149719_a) viram getShape; ícones IIcon omitidos (modelos Fase 6); drops por loot adiados à F7 (a frente não dropa — func_149650_a); o agendamento do breakBlock é substituído pela notificação automática de vizinhos; o som aux 1000 da troca de índice por redstone é omitido (pacote cliente); GUI id 3 adiada (container ausente).
public class BlockSuitFabricator extends BaseEntityBlock {
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   public static final BooleanProperty VERTICAL = BooleanProperty.create("vertical");
   public static final BooleanProperty FRONT = BooleanProperty.create("front");
   public static final int[][] DIRECTIONS = new int[][]{{0, 1}, {-1, 0}, {0, -1}, {1, 0}};
   private static final Direction[] DIRECTION_BY_INDEX = {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST};

   public BlockSuitFabricator() {
      this(-1.0F, -1.0F);
   }

   public BlockSuitFabricator(float hardness, float resistance) {
      super(Material.props(Material.ground, hardness, resistance, -1.0F, Material.SOUND_STONE));
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(VERTICAL, false).setValue(FRONT, false));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(FACING, VERTICAL, FRONT);
   }

   @Override
   public BlockState rotate(BlockState state, Rotation rotation) {
      return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
   }

   @Override
   public BlockState mirror(BlockState state, Mirror mirror) {
      return state.rotate(mirror.getRotation(state.getValue(FACING)));
   }

   // fiel: func_149727_a (onBlockActivated) original — retira a saída ou abre a GUI
   @Override
   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (player.mayUseItemAt(pos, hit.getDirection(), stack)) {
         BlockPos basePos = isFront(state) ? getBasePos(pos, state) : pos;
         if (level.getBlockEntity(basePos) instanceof TileEntitySuitFabricator tile) {
            for (int i = 0; i < 4; i++) {
               ItemStack out = tile.getItemStack(12 + i);
               if (!out.isEmpty()) {
                  if (!player.getInventory().add(out)) {
                     player.drop(out, false);
                  }

                  tile.setItem(12 + i, ItemStack.EMPTY);
                  tile.markBlockForUpdate();
                  BlockState baseState = level.getBlockState(basePos);
                  level.sendBlockUpdated(basePos, baseState, baseState, 3);
                  return ItemInteractionResult.SUCCESS;
               }
            }

            // fiel: openGui("fiskheroes", 3) original — container ausente no port (adiado)
         }
      }

      return ItemInteractionResult.SUCCESS;
   }

   // fiel: func_149645_b (getRenderType -1) original — renderização via TESR
   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.ENTITYBLOCK_ANIMATED;
   }

   // fiel: func_149719_a (setBlockBoundsBasedOnState) original — painel frontal ou laje 14/16
   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      float f1 = 0.875F;
      if (state.getValue(VERTICAL)) {
         return switch (state.getValue(FACING)) {
            case SOUTH -> Shapes.box(0.0, 0.0, 1.0 - f1, 1.0, 1.0, 1.0);
            case WEST -> Shapes.box(0.0, 0.0, 0.0, f1, 1.0, 1.0);
            case NORTH -> Shapes.box(0.0, 0.0, 0.0, 1.0, 1.0, f1);
            default -> Shapes.box(1.0 - f1, 0.0, 0.0, 1.0, 1.0, 1.0);
         };
      }

      return Shapes.box(0.0, 0.0, 0.0, 1.0, f1, 1.0);
   }

   // fiel: func_149695_a (onNeighborBlockChange) original — integridade da estrutura + atualização redstone
   @Override
   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
      if (isFront(state)) {
         if (level.getBlockState(getBasePos(pos, state)).getBlock() != this) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
         }
      } else if (level.getBlockState(getFrontPos(pos, state)).getBlock() != this) {
         level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
         if (!level.isClientSide()) {
            this.dropResources(state, level, pos);
         }
      }

      this.onReceiveUpdate(level, pos);
   }

   // fiel: func_149726_b (onBlockAdded) original
   @Override
   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
      super.onPlace(state, level, pos, oldState, movedByPiston);
      this.onReceiveUpdate(level, pos);
   }

   // fiel: onReceiveUpdate original — pulso redstone na base inicia impressão / cicla o índice
   private void onReceiveUpdate(Level level, BlockPos pos) {
      if (!level.isClientSide()) {
         if (level.getBlockEntity(pos) instanceof TileEntitySuitFabricator tile && SHTileHelper.getTileBase(tile) == tile) {
            int i = level.getBestNeighborSignal(pos);
            if (tile.redstonePower != i) {
               if (i > 1 && tile.redstonePower <= 1) {
                  tile.startPrint();
                  tile.markBlockForUpdate();
               } else if (i == 1) {
                  tile.cycleIndex();
               }

               tile.redstonePower = i;
            }
         }
      }
   }

   // fiel: func_149740_M (canConnectRedstone) original
   @Override
   public boolean isSignalSource(BlockState state) {
      return true;
   }

   // fiel: func_149736_g (getWeakPower) original — frente: progresso; base: comparador do inventário
   @Override
   public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      return this.powerFrom(level, state, pos);
   }

   // fiel: func_149740_M original (sinal analógico p/ comparador)
   @Override
   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   // fiel: func_149736_g original — mesmo valor do sinal fraco (comparador lia getComparatorInputOverride)
   @Override
   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return this.powerFrom(level, state, pos);
   }

   private int powerFrom(BlockGetter level, BlockState state, BlockPos pos) {
      if (isFront(state)) {
         return level.getBlockEntity(getBasePos(pos, state)) instanceof TileEntitySuitFabricator tile
            ? TileEntitySuitFabricator.calcRedstoneFromProgress(tile.printTime)
            : 0;
      }

      return this.inventoryComparator(level, pos);
   }

   // fiel: Container.func_94526_b (calculateComparatorOutput) original
   private int inventoryComparator(BlockGetter level, BlockPos pos) {
      if (level.getBlockEntity(pos) instanceof TileEntitySuitFabricator tile) {
         int filled = 0;
         float f = 0.0F;

         for (int i = 0; i < tile.getContainerSize(); i++) {
            ItemStack stack = tile.getItemStack(i);
            if (!stack.isEmpty()) {
               f += (float)stack.getCount() / (float)Math.min(tile.getMaxStackSize(), stack.getMaxStackSize());
               filled++;
            }
         }

         f /= (float)tile.getContainerSize();
         return Mth.floor(f * 14.0F) + (filled > 0 ? 1 : 0);
      }

      return 0;
   }

   // fiel: func_149681_a (onBlockHarvested) original — criativo: quebrar a frente remove a base
   @Override
   public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack stack) {
      if (!level.isClientSide() && player.isCreative() && isFront(state)) {
         BlockPos basePos = getBasePos(pos, state);
         if (level.getBlockState(basePos).getBlock() == this) {
            level.setBlock(basePos, Blocks.AIR.defaultBlockState(), 3);
         }
      }

      super.playerDestroy(level, player, pos, state, blockEntity, stack);
   }

   // fiel: func_149749_a (breakBlock) original — conteúdo dropado ao remover
   @Override
   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!state.is(newState.getBlock())) {
         FiskServerUtils.dropItems(level, pos.getX(), pos.getY(), pos.getZ());
      }

      super.onRemove(state, level, pos, newState, movedByPiston);
   }

   // fiel: func_149915_a (createTileEntity) original — só a base tem tile
   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return isFront(state) ? null : new TileEntitySuitFabricator(pos, state);
   }

   // fiel: update da tile 1.7 (func_145845_h) via ticker do bloco
   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((TileEntitySuitFabricator)tile).tick();
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockSuitFabricator> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockSuitFabricator());

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
      return CODEC;
   }

   public static BlockPos getFrontPos(BlockPos pos, BlockState state) {
      return state.getValue(VERTICAL) ? pos.above() : pos.relative(state.getValue(FACING));
   }

   public static BlockPos getBasePos(BlockPos pos, BlockState state) {
      return state.getValue(VERTICAL) ? pos.below() : pos.relative(state.getValue(FACING), -1);
   }

   public static int indexOf(Direction direction) {
      return switch (direction) {
         case SOUTH -> 0;
         case WEST -> 1;
         case NORTH -> 2;
         case EAST -> 3;
         default -> 0;
      };
   }

   public static Direction directionByIndex(int index) {
      return DIRECTION_BY_INDEX[index & 3];
   }

   // fiel: (metadata & 4) != 0
   public static boolean isVertical(int metadata) {
      return (metadata & 4) != 0;
   }

   // fiel: (metadata & 8) != 0
   public static boolean isFront(int metadata) {
      return (metadata & 8) != 0;
   }

   public static boolean isVertical(BlockState state) {
      return state.getValue(VERTICAL);
   }

   public static boolean isFront(BlockState state) {
      return state.getValue(FRONT);
   }
}

package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.tileentity.TileEntityTreadmill;
import com.fiskmods.heroes.util.SHTileHelper;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

// fiel: BlockTreadmill original (1.7.10) integral — esteira de dois blocos (trás + frente na direção
// do FACING): cada metade se destrói sem a outra (a de trás derruba o item se a frente sumir) e o
// clique monta o jogador na base se ele pode usar esteiras. Plataforma de 0.32 de altura, render
// via TESR (getRenderType -1 -> ENTITYBLOCK_ANIMATED, molde BlockSuitFabricator).
// NOTA (1.21.1): o bit 8 da metadata vira a propriedade FRONT (molde BlockSuitFabricator); drops de
// quebra pelo jogador via loot table F7 (a frente não dropa nada, como o getItemDropped original);
// o ícone iron_block vira modelo (assets F6). getMobilityFlag 1 (func_149656_h) vira pushReaction
// DESTROY; material IRON fiel (o stub usava ground).
public class BlockTreadmill extends BaseEntityBlock {
   public static final int[][] directions = new int[][]{{0, 1}, {-1, 0}, {0, -1}, {1, 0}};
   public static final BooleanProperty FRONT = BooleanProperty.create("front");
   private static final VoxelShape SHAPE = Shapes.box(0.0, 0.0, 0.0, 1.0, 0.32, 1.0);

   public BlockTreadmill() {
      this(-1.0F);
   }

   public BlockTreadmill(float hardness) {
      super(Material.props(Material.iron, hardness, -1.0F, -1.0F, Material.SOUND_STONE).noOcclusion().pushReaction(PushReaction.DESTROY));
      this.registerDefaultState(this.stateDefinition.any().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH).setValue(FRONT, false));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(HorizontalDirectionalBlock.FACING, FRONT);
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final MapCodec<BlockTreadmill> CODEC = Block.simpleCodec(props -> new BlockTreadmill());

   @Override
   public MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   // fiel: func_149645_b (getRenderType -1) original — renderização via TESR (molde BlockSuitFabricator)
   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.ENTITYBLOCK_ANIMATED;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityTreadmill(pos, state);
   }

   // fiel: update da tile 1.7 (func_145845_h) via ticker do bloco
   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((TileEntityTreadmill)tile).tick();
   }

   // fiel: func_149719_a (setBlockBoundsBasedOnState) — plataforma cheia de 0.32 de altura
   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   public static boolean isBlockFrontOfTreadmill(BlockState state) {
      return state.getValue(FRONT);
   }

   // fiel: func_149695_a (onNeighborBlockChange) — metade sem a outra se destrói; a de trás derruba o item
   @Override
   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
      Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
      int dx = facing.getStepX();
      int dz = facing.getStepZ();
      if (isBlockFrontOfTreadmill(state)) {
         if (level.getBlockState(pos.offset(-dx, 0, -dz)).getBlock() != this) {
            level.destroyBlock(pos, false);
         }
      } else if (level.getBlockState(pos.offset(dx, 0, dz)).getBlock() != this) {
         level.destroyBlock(pos, false);
         if (!level.isClientSide()) {
            Block.popResource(level, pos, new ItemStack(this));
         }
      }
   }

   // fiel: func_149727_a (onBlockActivated) — monta o jogador na base via sendToServer (rede F7)
   @Override
   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (level.getBlockEntity(pos) instanceof TileEntityTreadmill tileEntity) {
         TileEntityTreadmill tile = SHTileHelper.getTileBase(tileEntity);
         if (tile != null && tile.playerId == -1 && SHPredicates.CAN_USE_TREADMILL.test(player)) {
            tile.sendToServer(buf -> {});
            if (level.isClientSide()) {
               this.sendDismountMessageTo(player);
            }

            return ItemInteractionResult.SUCCESS;
         }
      }

      return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
   }

   // fiel: sendDismountMessageTo original (cliente) — aviso "mount.onboard" com a tecla de usar
   @OnlyIn(Dist.CLIENT)
   private void sendDismountMessageTo(Player player) {
      net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
      if (mc.player == player) {
         player.displayClientMessage(Component.translatable("mount.onboard", mc.options.keyUse.getTranslatedKeyMessage()), false);
      }
   }

   // fiel: func_149681_a (onBlockHarvested) — criativo quebrando a frente remove a de trás (molde BlockBulletPress)
   @Override
   public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack stack) {
      super.playerDestroy(level, player, pos, state, blockEntity, stack);
      if (player.getAbilities().instabuild && isBlockFrontOfTreadmill(state)) {
         Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
         BlockPos back = pos.offset(-facing.getStepX(), 0, -facing.getStepZ());
         if (level.getBlockState(back).getBlock() == this) {
            level.destroyBlock(back, false);
         }
      }
   }
}

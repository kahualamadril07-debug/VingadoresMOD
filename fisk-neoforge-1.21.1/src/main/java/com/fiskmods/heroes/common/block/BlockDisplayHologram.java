package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: BlockDisplayHologram original (1.7.10) integral — placa holográfica: GUI 12 ao usar (agachado =
// swapArmor), clique agachado troca o item da mão com o slot 5 (dono), dono/rotação ao colocar, spill ao
// quebrar, marcadores/redstone atualizados por vizinho/place
// NOTA (1.21.1): GUI 12 adiada (F7); o clone criativo-agachado->null do original não tem equivalente (a
// assinatura moderna de getCloneItemStack não recebe o player); ícones bottom/powered viram modelo (assets F6).
public class BlockDisplayHologram extends BaseEntityBlock {
   private static final VoxelShape SHAPE = Shapes.box(0.125, 0.0, 0.125, 0.875, 0.0625, 0.875);

   public BlockDisplayHologram() {
      super(Material.props(Material.iron, -1.0F, -1.0F, -1.0F, Material.SOUND_METAL).noOcclusion());
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final MapCodec<BlockDisplayHologram> CODEC = Block.simpleCodec(props -> new BlockDisplayHologram());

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
      return new TileEntityDisplayHologram(pos, state);
   }

   // fiel: update da tile 1.7 (func_145845_h) via ticker 1.21.1
   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(net.minecraft.world.level.Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((TileEntityDisplayHologram)tile).tick();
   }

   // fiel: func_149683_g (setBlockBounds plate) original
   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPE;
   }

   // fiel: func_149727_a (onBlockActivated) — GUI 12 (adiada); agachado troca a armadura com o holograma
   @Override
   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (!player.mayUseItemAt(pos, hit.getDirection(), stack)) {
         return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
      }

      if (level.getBlockEntity(pos) instanceof TileEntityDisplayHologram tile) {
         if (!player.isShiftKeyDown()) {
            // fiel: openGui("fiskheroes", 12) original — GUI do holograma adiada (F7)
         } else {
            tile.swapArmor(player);
         }
      }

      return ItemInteractionResult.SUCCESS;
   }

   // fiel: func_149699_a (onBlockClicked) — clique agachado do dono troca o item (slot 5 <-> mão)
   @Override
   public void attack(BlockState state, Level level, BlockPos pos, Player player) {
      super.attack(state, level, pos, player);
      if (!level.isClientSide() && player.isShiftKeyDown()) {
         if (level.getBlockEntity(pos) instanceof TileEntityDisplayHologram tile) {
            if (player.mayUseItemAt(pos, Direction.DOWN, player.getItemInHand(InteractionHand.MAIN_HAND))) {
               if (!tile.isOwner(player)) {
                  player.sendSystemMessage(Component.translatable("message.displayStand.notOwner").withStyle(ChatFormatting.RED));
                  return;
               }

               tile.swapItem(player, 5, 4);
            }
         }
      }
   }

   // fiel: func_149749_a (breakBlock) — conteúdo dropado ao remover o bloco
   @Override
   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      FiskServerUtils.dropItems(level, pos.getX(), pos.getY(), pos.getZ());
      super.onRemove(state, level, pos, newState, movedByPiston);
   }

   // fiel: func_149695_a (onNeighborBlockChange) original
   @Override
   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
      super.neighborChanged(state, level, pos, neighbor, neighborPos, movedByPiston);
      this.onReceiveUpdate(level, pos);
   }

   // fiel: func_149726_b (onBlockAdded) original
   @Override
   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
      super.onPlace(state, level, pos, oldState, movedByPiston);
      this.onReceiveUpdate(level, pos);
   }

   // fiel: onReceiveUpdate original — marca atualização de marcadores e recalcula a redstone
   public void onReceiveUpdate(Level level, BlockPos pos) {
      if (level.getBlockEntity(pos) instanceof TileEntityDisplayHologram hologram) {
         hologram.updateMarkers |= 1;
         hologram.updateRedstonePower();
      }
   }

   // fiel: func_149689_a (onBlockPlacedBy) — dono + rotação (yaw exato agachado, senão octante)
   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (level.getBlockEntity(pos) instanceof TileEntityDisplayHologram hologram) {
         hologram.setOwner(placer);
         if (placer.isShiftKeyDown()) {
            hologram.setRotation(180.0F + placer.getYRot());
         } else {
            int rot = Mth.floor(placer.getYRot() * 4.0F / 360.0F + 0.5F) & 3;
            hologram.setRotation(180 + rot * 90);
         }
      }
   }

   // fiel: getPickBlock original — NOTA: o null criativo-agachado não tem equivalente (sem player na assinatura)
   @Override
   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      return new ItemStack(this);
   }
}

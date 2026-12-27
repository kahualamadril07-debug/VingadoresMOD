package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.tileentity.TileEntityDensityAnomaly;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: BlockDensityAnomaly original (1.7.10) integral — núcleo por tipo (CORE), colisão por tipo, troca de bateria nas faces, buraco negro mata/itens, positivo joga pro Quantum Realm, quebra dropa a tile
// NOTA (1.21.1): metadata 0-3 vira a propriedade CORE (CoreType); func_149677_c (luz empacotada por renderPass), func_149741_i/func_149720_d (cor por passe) e ícones não têm equivalente — modelo/TESR cobrem (renderPass mantido p/ o renderer).
// NOTA (1.21.1): update do agente (func_145845_f) via ticker; tipos de núcleo colocados por item/worldgen chegam no lote de itens/F7 (bloco sem item, como no original).
public class BlockDensityAnomaly extends BaseEntityBlock {
   public static final EnumProperty<CoreType> CORE = EnumProperty.create("core", CoreType.class);

   // fiel: passe do renderizador TESR (RenderDensityAnomaly alterna 1/0)
   public static int renderPass;

   public BlockDensityAnomaly() {
      this(-1.0F, 6000000.0F);
   }

   public BlockDensityAnomaly(float hardness, float resistance) {
      super(Material.props(Material.rock, hardness, resistance, -1.0F, Material.SOUND_METAL).noOcclusion());
      this.registerDefaultState(this.stateDefinition.any().setValue(CORE, CoreType.POSITIVE));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(CORE);
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final MapCodec<BlockDensityAnomaly> CODEC = Block.simpleCodec(props -> new BlockDensityAnomaly());

   @Override
   public MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   // fiel: func_149668_a (collision bônus) original — só NEGATIVE/WHITE são colidíveis
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return state.getValue(CORE).isCollidable ? Shapes.block() : Shapes.empty();
   }

   // fiel: func_149727_a (onBlockActivated) original — troca bateria mão<->face (só com draining estável, servidor)
   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (level.getBlockEntity(pos) instanceof TileEntityDensityAnomaly tile) {
         ItemStack heldItem = player.getItemInHand(hand);
         if (player.mayUseItemAt(pos, hit.getDirection(), heldItem) && tile.draining == tile.prevDraining && !level.isClientSide()) {
            Direction dir = hit.getDirection();
            ItemStack inSlot = tile.getItemStack(dir.ordinal());
            if ((heldItem.isEmpty() && !inSlot.isEmpty()) || (!heldItem.isEmpty() && tile.canPlaceItemThroughFace(dir.ordinal(), heldItem, dir))) {
               player.setItemInHand(hand, inSlot);
               tile.setItem(dir.ordinal(), heldItem);
               if (!heldItem.isEmpty()) {
                  tile.lastInteraction = player.getName().getString();
               }

               tile.markBlockForUpdate();
               level.playSound(
                  null,
                  pos,
                  (heldItem.isEmpty() ? SHSounds.ITEM_BATTERY_DETACH : SHSounds.ITEM_BATTERY_ATTACH).getEvent(),
                  SoundSource.BLOCKS,
                  1.0F,
                  1.0F
               );
               return ItemInteractionResult.SUCCESS;
            }
         }
      }

      return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
   }

   // fiel: func_149670_a (onEntityCollidedWithBlock) original — BLACK mata; POSITIVE manda o jogador pro Quantum Realm (e some)
   protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      CoreType type = state.getValue(CORE);
      if (type == CoreType.BLACK) {
         if (entity instanceof net.minecraft.world.entity.LivingEntity living) {
            living.hurt(ModDamageSources.BLACK_HOLE, Float.MAX_VALUE);
         } else {
            entity.discard();
         }
      } else if (type == CoreType.POSITIVE && entity instanceof ServerPlayer player) {
         if (player.level().dimension() != ModDimensions.QUANTUM_REALM) {
            level.destroyBlock(pos, false);
         }

         SHHelper.setInQuantumRealm(player);
      }
   }

   // fiel: func_149749_a (breakBlock) original — conteúdo da tile dropado ao remover o bloco (mudança de CORE não dropa)
   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!state.is(newState.getBlock())) {
         FiskServerUtils.dropItems(level, pos.getX(), pos.getY(), pos.getZ());
      }

      super.onRemove(state, level, pos, newState, movedByPiston);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityDensityAnomaly(pos, state);
   }

   // fiel: update da tile 1.7 (func_145845_h) via ticker 1.21.1
   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((TileEntityDensityAnomaly)tile).tick();
   }

   // fiel: tipo do núcleo por metadata (get() com fallback POSITIVE) — metadata vira CORE no 1.21.1
   public enum CoreType implements StringRepresentable {
      POSITIVE(false),
      NEGATIVE(true),
      BLACK(false),
      WHITE(true);

      public final boolean isCollidable;

      CoreType(boolean collidable) {
         this.isCollidable = collidable;
      }

      @Override
      public String getSerializedName() {
         return this.name().toLowerCase(java.util.Locale.ROOT);
      }

      public static CoreType get(int metadata) {
         return metadata >= 0 && metadata < values().length ? values()[metadata] : POSITIVE;
      }
   }
}

package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.BlockStack;
import com.fiskmods.heroes.common.item.ItemDisplayCase;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHTileHelper;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.NameTagItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: BlockDisplayStand original (1.7.10) integral — luz/cor por renderingBlock+casing, colisão (corpo+casing), useItemOn (casing/dye/nametag/GUI/swap), ataque sneak (swap item), quebra do par, redstone/comparador, colocação das 2 metades, drop/pick com cor+username, stepping/fall nos blocos do casing
// NOTA (1.21.1): a rotação por metadata (0-7) não existe no modelo atual do port (blocos base/top separados por subclasse); as leituras de metadata viram 0 (metade base) ou 8 (metade topo) — corpo da vitrine usa a variante de rotação 0 e DisplayCase.getBounds(0|8).
// NOTA (1.21.1): migração de mundo pré-1.1 (migrate) adiada, como no tile; o flag migrating é mantido porque a colocação das 2 metades depende dele.
// NOTA (1.21.1): GUI do stand (openGui "fiskheroes", id 2) adiada para o lote de GUI; GameProfile composto (NBTUtil/GameProfileSerializer) removido no 1.21.1 — username persiste como string nos dados do item.
// NOTA (1.21.1): ícones por face, ambient occlusion/render color/pass (func_149635_D/func_149741_i/func_149720_d/func_149701_w/func_149662_c) e quantityDropped não têm equivalente — modelo JSON/TESR e ausência de loot table cobrem; func_149453_f (scheduleBlockUpdate) sem efeito (sem updateTick no original).
public abstract class BlockDisplayStand extends BaseEntityBlock {
   private final boolean topHalf;
   public static BlockStack renderingBlock;
   private static boolean migrating;

   public BlockDisplayStand(Material material, boolean top) {
      this(material, top, -1.0F, -1.0F, null);
   }

   public BlockDisplayStand(Material material, boolean top, float hardness, float resistance, SoundType sound) {
      super(Material.props(material, hardness, resistance, -1.0F, sound).noOcclusion());
      this.topHalf = top;
   }

   public abstract Block getBaseHalf();

   public abstract Block getTopHalf();

   public abstract boolean isDyable();

   // fiel: getLightValue original -> getLightEmission (renderingBlock ou máximo das camadas do casing)
   public int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
      if (renderingBlock != null && renderingBlock.block != null && !(renderingBlock.block instanceof BlockDisplayStand)) {
         return renderingBlock.block.getLightEmission(renderingBlock.block.defaultBlockState(), level, pos);
      }

      int light = 0;

      for (Map.Entry<List<AABB>, BlockStack> e : getExtraBounds(level, pos).entrySet()) {
         if (e.getValue() != null && e.getValue().block != null) {
            light = Math.max(light, e.getValue().block.getLightEmission(e.getValue().block.defaultBlockState(), level, pos));
         }
      }

      return light;
   }

   // fiel: func_149677_c (getMapColor) original
   public MapColor getMapColor(BlockState state, BlockGetter level, BlockPos pos, MapColor defaultColor) {
      return renderingBlock != null && renderingBlock.block != null && !(renderingBlock.block instanceof BlockDisplayStand)
         ? renderingBlock.block.getMapColor(renderingBlock.block.defaultBlockState(), level, pos, defaultColor)
         : super.getMapColor(state, level, pos, defaultColor);
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   // fiel: setBounds + func_149633_g/func_149719_a originais — seleção/outline: base ocupa 2 de altura, topo desce 1
   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return this.topHalf ? Shapes.box(0.0, -1.0, 0.0, 1.0, 1.0, 1.0) : Shapes.box(0.0, 0.0, 0.0, 1.0, 2.0, 1.0);
   }

   // fiel: func_149743_a (addCollisionBoxesToList) original — caixas do corpo (rotação 0, metade base) + bounds do casing; NOTA: variantes de rotação 2/4/6 aguardam a propriedade de rotação
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      VoxelShape shape = Shapes.empty();
      TileEntityDisplayStand tile = getTile(level, pos);
      float f = 0.0625F;
      float f1 = 0.0F;
      if (tile != null && !tile.getCasing().hasBaseplate()) {
         f1 = f;
      }

      if (!this.topHalf) {
         shape = Shapes.or(shape, Shapes.box(f * 4.0F, 0.0, f * 6.0F, 1.0F - f * 4.0F, f * 12.0F - f1, 1.0F - f * 6.0F));
         shape = Shapes.or(shape, Shapes.box(f * 0.5F, f * 12.0F - f1, f * 6.0F, 1.0F - f * 0.5F, f * 23.625F - f1, 1.0F - f * 6.0F));
         shape = Shapes.or(shape, Shapes.box(f * 4.0F, f * 23.625F - f1, f * 4.0F, 1.0F - f * 4.0F, f * 31.125F - f1, 1.0F - f * 4.0F));
      }

      for (Map.Entry<List<AABB>, BlockStack> e : getExtraBounds(level, pos).entrySet()) {
         BlockStack stack = e.getValue();
         if (stack != null && stack.block != Blocks.AIR && !stack.block.defaultBlockState().getCollisionShape(level, pos).isEmpty()) {
            for (AABB aabb : e.getKey()) {
               AABB grown = aabb.inflate(0.001, 0.001, 0.001);
               shape = Shapes.or(shape, Shapes.box(grown.minX, grown.minY, grown.minZ, grown.maxX, grown.maxY, grown.maxZ));
            }
         }
      }

      return shape;
   }

   // fiel: getTile original — tile da metade base (topo desce 1)
   public static TileEntityDisplayStand getTile(BlockGetter level, BlockPos pos) {
      BlockEntity tile = level.getBlockEntity(isTopHalf(level, pos) ? pos.below() : pos);
      return tile instanceof TileEntityDisplayStand ? (TileEntityDisplayStand)tile : null;
   }

   // fiel: getExtraBounds original — bounds do casing do tile (metadata 0 base / 8 topo no port)
   public static Map<List<AABB>, BlockStack> getExtraBounds(BlockGetter level, BlockPos pos) {
      TileEntityDisplayStand tile = getTile(level, pos);
      return tile != null ? tile.getCasing().getBounds(isTopHalf(level, pos) ? 8 : 0) : Map.of();
   }

   private static boolean isTopHalf(BlockGetter level, BlockPos pos) {
      return level.getBlockState(pos).getBlock() instanceof BlockDisplayStand stand && stand.topHalf;
   }

   // fiel: func_149727_a (onBlockActivated) original -> useItemOn
   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      BlockEntity base = SHTileHelper.getTileBase(level.getBlockEntity(pos));
      if (!(base instanceof TileEntityDisplayStand tile)) {
         return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
      }

      ItemStack heldItem = player.getItemInHand(hand);
      BlockPos tilePos = tile.getBlockPos();
      if (!player.mayUseItemAt(tilePos, hit.getDirection(), heldItem)) {
         return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
      }

      boolean server = !level.isClientSide;
      if (heldItem.getItem() == ModItems.displayCase) {
         if (server) {
            ItemStack displayCase = tile.getItemStack(5);
            if (ItemStack.isSameItemSameComponents(heldItem, displayCase)) {
               tile.setItem(5, ItemStack.EMPTY);
               if (!player.getAbilities().instabuild && !displayCase.isEmpty() && !player.getInventory().add(displayCase.copy())) {
                  player.drop(displayCase.copy(), false);
               }
            } else {
               ItemStack newCase = heldItem.copy();
               newCase.setCount(1);
               tile.setItem(5, newCase);
               if (!player.getAbilities().instabuild) {
                  heldItem.shrink(1);
                  if (heldItem.isEmpty()) {
                     player.setItemInHand(hand, displayCase);
                  } else if (!displayCase.isEmpty() && !player.getInventory().add(displayCase.copy())) {
                     player.drop(displayCase.copy(), false);
                  }
               }
            }

            this.neighborChanged(level.getBlockState(tilePos), level, tilePos, this, tilePos);
            tile.setChanged();
         }
      } else if (this.isDyable() && heldItem.getItem() instanceof DyeItem dyeItem) {
         if (server && (tile.setColor(15 - dyeItem.getDyeColor().getId()) || tile.getUsername() != null)) {
            tile.setUsername((GameProfile)null);
            tile.setChanged();
            if (!player.getAbilities().instabuild) {
               heldItem.shrink(1);
               if (heldItem.isEmpty()) {
                  player.setItemInHand(hand, ItemStack.EMPTY);
               }
            }
         }
      } else if (heldItem.getItem() instanceof NameTagItem && heldItem.has(DataComponents.CUSTOM_NAME)) {
         if (server && tile.setUsername(heldItem.getHoverName().getString()) && !player.getAbilities().instabuild) {
            heldItem.shrink(1);
            if (heldItem.isEmpty()) {
               player.setItemInHand(hand, ItemStack.EMPTY);
            }
         }
      } else if (!player.isShiftKeyDown()) {
         // NOTA (1.21.1): abertura da GUI do display stand (openGui "fiskheroes" id 2) adiada para o lote de GUI (Fase 6)
      } else {
         tile.swapArmor(player);
      }

      return ItemInteractionResult.SUCCESS;
   }

   // fiel: func_149699_a (onBlockHitByPlayer) original -> attack (sneak troca mão/back; não-dono recebe aviso)
   public void attack(BlockState state, Level level, BlockPos pos, Player player) {
      super.attack(state, level, pos, player);
      if (!level.isClientSide && player.isShiftKeyDown()) {
         BlockEntity base = SHTileHelper.getTileBase(level.getBlockEntity(pos));
         if (base instanceof TileEntityDisplayStand tile) {
            if (player.mayUseItemAt(tile.getBlockPos(), Direction.DOWN, player.getItemInHand(InteractionHand.MAIN_HAND))) {
               if (!tile.isOwner(player)) {
                  player.sendSystemMessage(Component.translatable("message.displaystand.notowner").withStyle(ChatFormatting.RED));
                  return;
               }

               tile.swapItem(player, 4, 6);
            }
         }
      }
   }

   // fiel: func_149749_a (breakBlock) original — conteúdo do tile dropado ao remover o bloco
   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!migrating) {
         FiskServerUtils.dropItems(level, pos.getX(), pos.getY(), pos.getZ());
      }

      super.onRemove(state, level, pos, newState, movedByPiston);
   }

   // fiel: func_149695_a (onNeighborBlockChange) original — valida o par base/topo e atualiza a redstone
   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos) {
      if (!migrating) {
         if (this.topHalf) {
            if (level.getBlockState(pos.below()).getBlock() != this.getBaseHalf()) {
               level.destroyBlock(pos, false);
               return;
            }
         } else if (!(level.getBlockState(pos.above()).getBlock() instanceof BlockDisplayStand)) {
            level.destroyBlock(pos, false);
            return;
         }

         this.onReceiveUpdate(level, pos);
      }
   }

   // fiel: onReceiveUpdate original — atualiza redstone quando o tile é a base
   public void onReceiveUpdate(Level level, BlockPos pos) {
      BlockEntity tile = level.getBlockEntity(pos);
      if (tile instanceof TileEntityDisplayStand && SHTileHelper.getTileBase(tile) == tile) {
         ((TileEntityDisplayStand)tile).updateRedstonePower();
      }
   }

   // fiel: func_149742_c (canPlaceBlockAt) original — as 2 metades precisam caber
   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return pos.getY() < level.getMaxBuildHeight() - 1
         && level.getBlockState(pos).canBeReplaced()
         && level.getBlockState(pos.above()).canBeReplaced();
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      BlockPos pos = ctx.getClickedPos();
      return ctx.getLevel().getBlockState(pos.above()).canBeReplaced() ? this.defaultBlockState() : null;
   }

   // fiel: func_149689_a (onBlockPlacedBy) original — coloca as 2 metades (rotação por yaw: NOTA no cabeçalho)
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, Player placer, ItemStack stack) {
      migrating = true;
      this.placeAt(level, pos, this.getBaseHalf(), placer, stack);
      this.placeAt(level, pos.above(), this.getTopHalf(), placer, stack);
      migrating = false;
   }

   // fiel: placeAt original — cor (damage -> CUSTOM_DATA "Color"), username e dono no tile
   private void placeAt(Level level, BlockPos pos, Block block, Player player, ItemStack stack) {
      if (level.setBlock(pos, block.defaultBlockState(), 3)) {
         TileEntityDisplayStand tile = getTile(level, pos);
         if (tile != null) {
            CompoundTag nbt = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            tile.setColor(nbt.contains("Color") ? nbt.getInt("Color") : stack.getDamageValue());
            GameProfile profile = null;
            if (nbt.contains("Username", 8) && !nbt.getString("Username").isEmpty()) {
               profile = new GameProfile(null, nbt.getString("Username"));
            }

            tile.setUsername(profile);
            tile.setOwner(player);
            tile.setChanged();
         }
      }
   }

   // fiel: func_149694_d (getPickBlock) + getPickBlock originais — item da metade base, com cor/username quando há tile
   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      ItemStack stack = new ItemStack(this.getBaseHalf());
      TileEntityDisplayStand tile = getTile(level, pos);
      if (tile != null) {
         this.writeToItemStack(tile, stack);
      }

      return stack;
   }

   // fiel: func_149643_k (getComparatorInputOverride) original — saída do comparador é a cor do stand
   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      TileEntityDisplayStand tile = getTile(level, pos);
      return tile != null ? tile.getColor() : 0;
   }

   // fiel: writeToItemStack original — cor + username do tile nos dados do item (NOTA: username como string, ver cabeçalho)
   public void writeToItemStack(TileEntityDisplayStand tile, ItemStack stack) {
      CompoundTag compound = new CompoundTag();
      compound.putInt("Color", tile.getColor());
      if (tile.hasUsername() && tile.getUsername() != null && tile.getUsername().getName() != null) {
         compound.putString("Username", tile.getUsername().getName());
      }

      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(compound));
   }

   // fiel: removedByPlayer original (removido no 1.21.1) -> playerDestroy — o stand quebrado vira item (com cor/username), delay de coleta 10
   // NOTA (1.21.1): playerDestroy só dispara no servidor quando a quebra é harvestable (ferramenta correta); o original disparava em qualquer quebra não-creative. O tile vem do parâmetro (já removido do nível).
   @Override
   public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack toolStack) {
      if (!player.getAbilities().instabuild) {
         ItemStack stack = new ItemStack(this.getBaseHalf(), 1);
         if (blockEntity instanceof TileEntityDisplayStand tile) {
            this.writeToItemStack(tile, stack);
         }

         RandomSource rand = level.getRandom();
         float f = 0.7F;
         double d0 = rand.nextFloat() * f + (1.0F - f) * 0.5;
         double d1 = rand.nextFloat() * f + (1.0F - f) * 0.5;
         double d2 = rand.nextFloat() * f + (1.0F - f) * 0.5;
         ItemEntity entityitem = new ItemEntity(level, pos.getX() + d0, pos.getY() + d1, pos.getZ() + d2, stack);
         entityitem.setPickUpDelay(10);
         level.addFreshEntity(entityitem);
      }

      super.playerDestroy(level, player, pos, state, blockEntity, toolStack);
   }

   // fiel: func_149724_b (onLandedUpon) original — repassa a queda aos blocos do casing tocados (caixa achatada)
   // fiel: func_149670_a (onEntityWalking) original — delega ao bloco do casing sob a entidade
   @Override
   public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
      for (Map.Entry<List<AABB>, BlockStack> e : getExtraBounds(level, pos).entrySet()) {
         if (e.getValue() != null) {
            BlockStack stack = e.getValue();
            AABB entityBox = entity.getBoundingBox().move(-pos.getX(), -pos.getY(), -pos.getZ());

            for (AABB aabb : e.getKey()) {
               if (aabb.intersects(entityBox) && !(stack.block instanceof BlockDisplayStand)) {
                  stack.block.stepOn(level, pos, stack.block.defaultBlockState(), entity);
                  break;
               }
            }
         }
      }
   }

   public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
      for (Map.Entry<List<AABB>, BlockStack> e : getExtraBounds(level, pos).entrySet()) {
         if (e.getValue() != null && e.getValue().block != null && !(e.getValue().block instanceof BlockDisplayStand)) {
            BlockStack stack = e.getValue();
            AABB raw = entity.getBoundingBox().move(-pos.getX(), -pos.getY(), -pos.getZ());
            AABB entityBox = new AABB(raw.minX, raw.minY, raw.minZ, raw.maxX, raw.minY, raw.maxZ).inflate(0.0, 0.001, 0.0);

            for (AABB aabb : e.getKey()) {
               if (aabb.intersects(entityBox)) {
                  stack.block.fallOn(level, stack.block.defaultBlockState(), pos, entity, fallDistance);
                  break;
               }
            }
         }
      }

      super.fallOn(level, state, pos, entity, fallDistance);
   }

   public boolean isTopHalf() {
      return this.topHalf;
   }

   // fiel: isTop/getRotation originais (metadata & 8 / & 7)
   public static boolean isTop(int metadata) {
      return (metadata & 8) == 8;
   }

   public static int getRotation(int metadata) {
      return metadata & 7;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityDisplayStand(pos, state);
   }

   // fiel: update da tile 1.7 (func_145845_h) via ticker 1.21.1
   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((TileEntityDisplayStandBase)tile).tick();
   }
}

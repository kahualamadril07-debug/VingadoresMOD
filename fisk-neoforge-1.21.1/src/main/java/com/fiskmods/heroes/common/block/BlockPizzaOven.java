package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.recipe.pizza.PizzaRecipes;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaOven;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: BlockPizzaOven original (1.7.10) integral — forno de alvenaria: colisão por rotação+prato, retirada com pá/queimadura, inserção de carvão/massa/ingredientes, facing padrão por vizinhos, troca lit/unlit preservando a tile, partículas de chaminé, sinal de comparador
// NOTA (1.21.1): metadata (rotação 0-3 + conteúdo 0-2) vira FACING (HorizontalDirectionalBlock — mesma property lida pelo RenderPizzaOven) + CONTENTS; renderer ISBR (RenderBlockPizzaOven) sem equivalente — modelo cobre (assets no lote Fase 6).
// NOTA (1.21.1): func_149730_j (isFullBlock) -> isFaceSturdy na face do vizinho; func_149662_c (isOpaqueCube) -> isCollisionShapeFullBlock; drops do bloco via loot datapack (F7, como os demais blocos do port).
public class BlockPizzaOven extends BaseEntityBlock {
   private static final int[] ROTATION_MATRIX = new int[]{2, 5, 3, 4};
   private static boolean updatingState;
   private final boolean isBurning;

   // fiel: metadata & 3 (rotação) e bits 2-3 (conteúdo: 0 vazio, 1 massa, 2 pizza)
   public static final IntegerProperty CONTENTS = IntegerProperty.create("contents", 0, 2);

   protected BlockPizzaOven(boolean burning) {
      this(burning, burning ? 0.875F : 0.0F);
   }

   public BlockPizzaOven(boolean burning, float light) {
      super(Material.props(Material.rock, 3.5F, 10.0F, light < 0.0F ? 0.0F : light, Material.SOUND_STONE));
      this.isBurning = burning;
      this.registerDefaultState(
         this.stateDefinition.any().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH).setValue(CONTENTS, 0)
      );
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(HorizontalDirectionalBlock.FACING, CONTENTS);
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final MapCodec<BlockPizzaOven> CODEC = Block.simpleCodec(props -> new BlockPizzaOven(false));

   @Override
   public MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

   // fiel: func_149743_a (addCollisionBoxesToList) original — laje base + teto + paredes laterais/traseira por rotação + laje do prato
   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      int rotation = rotationOf(state);
      float f = 0.0625F;
      float f0 = f * 5.0F;
      float f1 = f * 10.0F;
      VoxelShape shape = Shapes.empty();
      shape = Shapes.or(shape, Shapes.box(0.0, 0.0, 0.0, 1.0, f0, 1.0));
      shape = Shapes.or(shape, Shapes.box(0.0, f1, 0.0, 1.0, 1.0, 1.0));
      if (rotation != 0 && rotation != 2) {
         shape = Shapes.or(shape, Shapes.box(0.0, f0, 0.0, 1.0, f1, f * 2.0F));
         shape = Shapes.or(shape, Shapes.box(0.0, f0, 1.0 - f * 2.0F, 1.0, f1, 1.0));
         if (rotation == 3) {
            shape = Shapes.or(shape, Shapes.box(1.0 - f * 2.0F, f0, f * 2.0F, 1.0, f1, 1.0 - f * 2.0F));
         } else {
            shape = Shapes.or(shape, Shapes.box(0.0, f0, f * 2.0F, f * 2.0F, f1, 1.0 - f * 2.0F));
         }
      } else {
         shape = Shapes.or(shape, Shapes.box(0.0, f0, 0.0, f * 2.0F, f1, 1.0));
         shape = Shapes.or(shape, Shapes.box(1.0 - f * 2.0F, f0, 0.0, 1.0, f1, 1.0));
         if (rotation == 0) {
            shape = Shapes.or(shape, Shapes.box(f * 2.0F, f0, 1.0 - f * 2.0F, 1.0 - f * 2.0F, f1, 1.0));
         } else {
            shape = Shapes.or(shape, Shapes.box(f * 2.0F, f0, 0.0, 1.0 - f * 2.0F, f1, f * 2.0F));
         }
      }

      if (state.getValue(CONTENTS) > 0) {
         shape = Shapes.or(shape, Shapes.box(f * 3.0F, f0, f * 3.0F, 1.0F - f * 3.0F, f0 + f * 1.0F, 1.0F - f * 3.0F));
      }

      return shape;
   }

   // fiel: rotationOf = metadata & 3 (índice cuja frente é o FACING, via ROTATION_MATRIX)
   private static int rotationOf(BlockState state) {
      int value = state.getValue(HorizontalDirectionalBlock.FACING).get3DDataValue();
      for (int i = 0; i < ROTATION_MATRIX.length; i++) {
         if (ROTATION_MATRIX[i] == value) {
            return i;
         }
      }

      return 0;
   }

   // fiel: func_149727_a (onBlockActivated) original — retirar (último ingrediente ou resultado; pá de madeira ou mão queimando) / inserir (carvão, massa, ingrediente)
   @Override
   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      ItemStack held = player.getItemInHand(hand);
      if (player.mayUseItemAt(pos, hit.getDirection(), held) && level.getBlockEntity(pos) instanceof TileEntityPizzaOven tile) {
         ItemStack result = ItemStack.EMPTY;
         int slot = 0;

         for (int i = TileEntityPizzaOven.INGREDIENTS.length - 1; i >= 0; i--) {
            ItemStack stack1 = tile.getItemStack(TileEntityPizzaOven.INGREDIENTS[i]);
            if (!stack1.isEmpty()) {
               result = stack1;
               slot = TileEntityPizzaOven.INGREDIENTS[i];
               break;
            }
         }

         if (result.isEmpty() || tile.hasResult()) {
            slot = 0;
            result = tile.getItemStack(0);
         }

         if (!result.isEmpty() && (held.isEmpty() || held.is(Items.WOODEN_SHOVEL))) {
            ItemStack give = result.copy();
            if (!player.getInventory().add(give)) {
               player.drop(give, false);
            }

            if (!level.isClientSide()) {
               if (give.is(ModBlocks.pizza.asItem())) {
                  Pizza pizza = ItemPizza.get(give);
                  if (pizza != null && (pizza.flavor & 198104) > 0) {
                     SHAchievements.BAD_PIZZA.award(player);
                  }
               }

               if (!held.isEmpty()) {
                  held.shrink(1);
               } else if (tile.isBurning()) {
                  player.hurt(ModDamageSources.HOT_OVEN, 2.0F);
               }

               tile.setItem(slot, ItemStack.EMPTY);
               tile.setChanged();
            }

            return ItemInteractionResult.SUCCESS;
         }

         if (!held.isEmpty()) {
            boolean changed = false;
            if (held.is(Items.COAL)) {
               changed = tile.addFuel(held);
            } else if (held.is(ModItems.pizzaBottom)) {
               changed = tile.addBottom(held);
            } else if (PizzaRecipes.INSTANCE.get(held) != null) {
               changed = tile.addIngredient(held);
            }

            if (changed) {
               if (!level.isClientSide() && !player.getAbilities().instabuild) {
                  held.shrink(1);
                  if (held.isEmpty()) {
                     player.setItemInHand(hand, ItemStack.EMPTY);
                  }
               }

               return ItemInteractionResult.SUCCESS;
            }
         }
      }

      return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
   }

   // fiel: func_149726_b (onBlockPlacedBy... na verdade onBlockAdded) + setDefaultFacing originais — frente oposta ao bloco cheio vizinho
   @Override
   public void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
      this.setDefaultFacing(level, pos, state);
   }

   private void setDefaultFacing(Level level, BlockPos pos, BlockState state) {
      if (!level.isClientSide()) {
         BlockPos north = pos.north();
         BlockPos south = pos.south();
         BlockPos west = pos.west();
         BlockPos east = pos.east();
         boolean northFull = isFullBlock(level, north, Direction.SOUTH);
         boolean southFull = isFullBlock(level, south, Direction.NORTH);
         boolean westFull = isFullBlock(level, west, Direction.EAST);
         boolean eastFull = isFullBlock(level, east, Direction.WEST);
         Direction facing = Direction.NORTH;
         if (northFull && !southFull) {
            facing = Direction.SOUTH;
         }

         if (southFull && !northFull) {
            facing = Direction.NORTH;
         }

         if (westFull && !eastFull) {
            facing = Direction.EAST;
         }

         if (eastFull && !westFull) {
            facing = Direction.WEST;
         }

         level.setBlock(pos, state.setValue(HorizontalDirectionalBlock.FACING, facing), 3);
      }
   }

   // fiel: func_149730_j (isFullBlock) original sobre o vizinho — face voltada ao forno estável (1.21.1)
   private static boolean isFullBlock(Level level, BlockPos pos, Direction face) {
      return level.getBlockState(pos).isFaceSturdy(level, pos, face);
   }

   // fiel: setState original — troca lit/unlit preservando rotação/conteúdo e a tile (validate+re-add vira cópia manual de inventário/campos)
   public static void setState(boolean lit, Level level, BlockPos pos) {
      BlockState oldState = level.getBlockState(pos);
      BlockEntity oldTile = level.getBlockEntity(pos);
      Block target = lit ? ModBlocks.pizzaOvenLit : ModBlocks.pizzaOven;
      updatingState = true;
      level.setBlock(
         pos,
         target.defaultBlockState()
            .setValue(HorizontalDirectionalBlock.FACING, oldState.getValue(HorizontalDirectionalBlock.FACING))
            .setValue(CONTENTS, oldState.getValue(CONTENTS)),
         3
      );
      updatingState = false;
      if (oldTile instanceof TileEntityPizzaOven oldOven && level.getBlockEntity(pos) instanceof TileEntityPizzaOven newOven && newOven != oldOven) {
         newOven.setItemStacks(oldOven.getItemStacks().clone());
         newOven.fuelAmount = oldOven.fuelAmount;
         newOven.burnTime = oldOven.burnTime;
         newOven.cookTime = oldOven.cookTime;
         newOven.setChanged();
      }
   }

   // fiel: func_149689_a (onBlockPlacedBy) original — rotação pela direção do jogador
   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      int rot = Mth.floor(placer.getYRot() * 4.0F / 360.0F + 0.5F) & 3;
      Direction facing = switch (rot) {
         case 1 -> Direction.EAST;
         case 2 -> Direction.SOUTH;
         case 3 -> Direction.WEST;
         default -> Direction.NORTH;
      };
      level.setBlock(pos, state.setValue(HorizontalDirectionalBlock.FACING, facing), 3);
   }

   // fiel: func_149734_b (randomDisplayTick) original — fumaça/chama no forno aceso e largesmoke no topo da chaminé de tijolos/paredes
   @Override
   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (this.isBurning) {
         int y = pos.getY();
         float f = pos.getX() + 0.5F;
         float f1 = y + (5.0F + random.nextFloat() * 2.0F) / 16.0F;
         float f2 = pos.getZ() + 0.5F;
         float f3 = random.nextFloat() * 0.6F - 0.3F;
         float f4 = random.nextFloat() * 0.6F - 0.3F;
         level.addParticle(ParticleTypes.SMOKE, f + f3, f1, f2 + f4, 0.0, 0.0, 0.0);
         level.addParticle(ParticleTypes.FLAME, f + f3, f1, f2 + f4, 0.0, 0.0, 0.0);
         BlockState aboveState;
         while ((aboveState = level.getBlockState(new BlockPos(pos.getX(), y + 1, pos.getZ()))).getBlock() == Blocks.BRICKS
            || aboveState.getBlock() instanceof WallBlock) {
            y++;
         }

         BlockPos topPos = new BlockPos(pos.getX(), y + 1, pos.getZ());
         if (!level.getBlockState(topPos).isCollisionShapeFullBlock(level, topPos)
            && level.getBlockState(new BlockPos(pos.getX(), y, pos.getZ())).getBlock() != Blocks.BRICKS) {
            float f5 = (random.nextFloat() - 0.5F) * 0.4F;
            float f6 = (random.nextFloat() - 0.5F) * 0.4F;
            level.addParticle(ParticleTypes.LARGE_SMOKE, f + f5, y + 1, f2 + f6, 0.0, 0.0, 0.0);
         }
      }
   }

   // fiel: método morto do original (ifs vazios, retorna null) — preservado por fidelidade
   private BlockPos getSmokeOutput(Level level, BlockPos pos) {
      if (level.getBlockState(pos.above()).getBlock() instanceof WallBlock) {
      }

      if (!level.getBlockState(pos.above()).isCollisionShapeFullBlock(level, pos.above())) {
      }

      return null;
   }

   // fiel: func_149694_d (getPickBlock) original — sempre o forno apagado no creative
   @Override
   public ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader level, BlockPos pos, BlockState state) {
      return new ItemStack(ModBlocks.pizzaOven.asItem());
   }

   // fiel: func_149749_a (breakBlock) original — conteúdo dropado ao remover (troca lit/unlit não dropa)
   @Override
   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if (!updatingState && !state.is(newState.getBlock())) {
         FiskServerUtils.dropItems(level, pos.getX(), pos.getY(), pos.getZ());
      }

      super.onRemove(state, level, pos, newState, movedByPiston);
   }

   // fiel: func_149740_M (hasComparatorInputOverride) original
   @Override
   public boolean hasAnalogOutputSignal(BlockState state) {
      return true;
   }

   // fiel: func_149736_g (getComparatorInputOverride) original — sinal pelo conteúdo (Container.func_94526_b, helper embutido)
   @Override
   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      if (level.getBlockEntity(pos) instanceof TileEntityPizzaOven tile) {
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

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityPizzaOven(pos, state);
   }

   // fiel: update da tile 1.7 (func_145845_h) via ticker do bloco
   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((TileEntityPizzaOven)tile).tick();
   }
}

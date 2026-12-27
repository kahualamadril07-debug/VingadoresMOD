package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import com.mojang.serialization.MapCodec;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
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
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: BlockBulletPress original (1.7.10) integral — prensa de balas em 2 blocos (base+topo), 17 caixas de colisão rotacionadas que acompanham a animação da prensa, abre a GUI id 11 ao clicar, quebra criativa do topo remove a base
// NOTA (1.21.1): metadata (rotação 2 bits + bottom bit 4) vira properties FACING/VERTICAL; direção 1.7 (func_149895_l) mapeia dir2D 1=EAST,2=NORTH,3=WEST,0=SOUTH; ícone titaniumBlock delegado (sem equivalente) omitido; GUI id 11 (ContainerBulletPress/GuiBulletPress) e o systick de eventos de cliente (func_149696_a) via ticker + triggerEvent adiados para F7; forma de render invisível (tooltip renderer 1.7).
public class BlockBulletPress extends BaseEntityBlock {
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
   // fiel: isBottom(metadata) — (metadata & 4) == 0
   public static final BooleanProperty VERTICAL = BooleanProperty.create("vertical");

   public static boolean isBottom(int metadata) {
      return (metadata & 4) == 0;
   }

   public BlockBulletPress() {
      super(
         Block.Properties.of()
            .mapColor(MapColor.METAL)
            .strength(10.0F, 100.0F)
            .requiresCorrectToolForDrops()
            .noOcclusion()
            .pushReaction(PushReaction.BLOCK)
      );
      this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(VERTICAL, true));
   }

   // NOTA: RenderShape.INVISIBLE (como o original sem modelo) — a colisão é customizada abaixo
   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.INVISIBLE;
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(FACING, VERTICAL);
   }

   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      // fiel: func_149689_a (onBlockPlacedBy) original — rotação pelo yaw do jogador
      Direction dir = context.getHorizontalDirection().getOpposite();
      return this.defaultBlockState().setValue(FACING, dir).setValue(VERTICAL, true);
   }

   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      // fiel: func_149689_a — metade de cima na mesma rotação (rotation|4)
      if (level.getBlockState(pos.above()).canBeReplaced()) {
         level.setBlock(pos.above(), this.defaultBlockState().setValue(FACING, state.getValue(FACING)).setValue(VERTICAL, false), 2);
      }
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      // fiel: func_149915_a — tile só na base (isBottom)
      return state.getValue(VERTICAL) ? new TileEntityBulletPress(pos, state) : null;
   }

   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((TileEntityBulletPress)tile).tick();
   }

   // fiel: func_149742_c (canPlaceBlockAt) — espaço para 2 blocos
   @Override
   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return pos.getY() < level.getMaxBuildHeight() - 1 && level.isEmptyBlock(pos) && level.isEmptyBlock(pos.above());
   }

   // fiel: func_149695_a (neighborChanged) — metade órfã se remove
   @Override
   public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
      if (!state.getValue(VERTICAL)) {
         if (level.getBlockState(pos.below()).getBlock() != this) {
            level.destroyBlock(pos, false);
         }
      } else if (level.getBlockState(pos.above()).getBlock() != this) {
         level.destroyBlock(pos, false);
      }
   }

   @Override
   public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity, ItemStack stack) {
      super.playerDestroy(level, player, pos, state, blockEntity, stack);
      // fiel: func_149681_a (onBlockHarvested) — criativo quebrando o topo remove a base
      if (player.getAbilities().instabuild && !state.getValue(VERTICAL) && level.getBlockState(pos.below()).getBlock() == this) {
         level.destroyBlock(pos.below(), false);
      }
   }

   // fiel: func_149727_a (onBlockActivated) — abre a GUI id 11 (ContainerBulletPress/GuiBulletPress adiada à F7)
   @Override
   public net.minecraft.world.ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (!level.isClientSide) {
         BlockPos base = state.getValue(VERTICAL) ? pos : pos.below();
         if (level.getBlockEntity(base) instanceof TileEntityBulletPress) {
            // NOTA: sem a GUI id 11 o clique não tem efeito (o press() é disparado pela GUI, como no original)
         }
      }

      return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
   }

   // fiel: func_149691_a delegava ao titaniumBlock — o clone moderno é o item do próprio bloco
   @Override
   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      return new ItemStack(this);
   }

   // fiel: func_149743_a (addCollisionBoxesToList) — 17 caixas rotacionadas, acompanhando pressAmount
   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      Direction dir = state.getValue(FACING);
      // fiel: func_149895_l (metadata direcional 1.7) — WEST=1, NORTH=2, EAST=3, SOUTH=0 (get2DDataValue)
      int dirMeta = switch (dir) {
         case WEST -> 1;
         case NORTH -> 2;
         case EAST -> 3;
         default -> 0;
      };
      boolean bottom = state.getValue(VERTICAL);
      TileEntityBulletPress tile = null;
      if (bottom) {
         tile = level.getBlockEntity(pos) instanceof TileEntityBulletPress t ? t : null;
      } else if (level.getBlockEntity(pos.below()) instanceof TileEntityBulletPress t) {
         tile = t;
      }

      float f1 = tile != null ? tile.pressAmount * 4.5F : 0.0F;
      float f = 0.0625F;
      List<VoxelShape> boxes = new java.util.ArrayList<>();
      this.addBox(0.0, 0.0, 0.0, 1.0, f * 12.0F, 1.0, dirMeta, bottom, boxes);
      this.addBox(f / 2.0F, f * 12.0F, f * 2.0F, 1.0F - f / 2.0F, f * 13.0F, 1.0F - f * 6.0F, dirMeta, bottom, boxes);
      this.addBox(f * 2.25F, f * 13.0F, f * 2.5F, f * 4.25F, f * 17.0F, f * 9.5F, dirMeta, bottom, boxes);
      this.addBox(1.0F - f * 4.25F, f * 13.0F, f * 2.5F, 1.0F - f * 2.25F, f * 17.0F, f * 9.5F, dirMeta, bottom, boxes);
      this.addBox(f * 5.5F, f * 13.0F, f * 2.5F, 1.0F - f * 5.5F, f * 17.0F, f * 9.5F, dirMeta, bottom, boxes);
      this.addBox(f * 2.0F, f * 17.0F, f * 2.0F, 1.0F - f * 2.0F, f * 18.0F, f * 10.0F, dirMeta, bottom, boxes);
      this.addBox(f * 5.0F, f * 18.0F, f * 5.0F, 1.0F - f * 5.0F, f * 19.0F, f * 7.0F, dirMeta, bottom, boxes);
      this.addBox(f * 6.5F, f * 18.0F, f * 3.5F, 1.0F - f * 6.5F, f * 20.0F, f * 8.5F, dirMeta, bottom, boxes);
      this.addBox(f * 1.5F, f * 12.0F, 1.0F - f * 4.5F, f * 5.5F, f * 19.0F, 1.0F - f / 2.0F, dirMeta, bottom, boxes);
      this.addBox(1.0F - f * 5.5F, f * 12.0F, 1.0F - f * 4.5F, 1.0F - f * 1.5F, f * 19.0F, 1.0F - f / 2.0F, dirMeta, bottom, boxes);
      this.addBox(f * 2.0F, f * 19.0F - f1, 1.0F - f * 4.0F, f * 5.0F, f * 25.0F - f1, 1.0F - f, dirMeta, bottom, boxes);
      this.addBox(1.0F - f * 5.0F, f * 19.0F - f1, 1.0F - f * 4.0F, 1.0F - f * 2.0F, f * 25.0F - f1, 1.0F - f, dirMeta, bottom, boxes);
      this.addBox(f * 1.5F, f * 25.0F - f1, 1.0F - f * 4.5F, f * 5.5F, f * 27.0F - f1, 1.0F - f / 2.0F, dirMeta, bottom, boxes);
      this.addBox(1.0F - f * 5.5F, f * 25.0F - f1, 1.0F - f * 4.5F, 1.0F - f * 1.5F, f * 27.0F - f1, 1.0F - f / 2.0F, dirMeta, bottom, boxes);
      this.addBox(f, 2.0F - f * 5.0F - f1, f, 1.0F - f, 2.0, 1.0, dirMeta, bottom, boxes);
      this.addBox(f * 1.5F, 2.0F - f * 6.0F - f1, f * 2.0F, 1.0F - f * 1.5F, 2.0F - f * 5.0F - f1, f * 10.0F, dirMeta, bottom, boxes);
      this.addBox(f * 3.0F, 2.0F - f * 8.0F - f1, f * 2.5F, 1.0F - f * 3.0F, 2.0F - f * 6.0F - f1, f * 9.5F, dirMeta, bottom, boxes);
      VoxelShape merged = Shapes.empty();
      for (VoxelShape box : boxes) {
         merged = Shapes.or(merged, box);
      }

      return merged;
   }

   // fiel: addBox original — recorta pela metade (bottom/top) e rotaciona pela direção
   public void addBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, int dir, boolean bottom, List<VoxelShape> boxes) {
      if (!bottom) {
         minY--;
         if (--maxY <= 0.0) {
            return;
         }

         if (minY < 0.0) {
            minY = 0.0;
         }
      } else {
         if (minY >= 1.0) {
            return;
         }

         if (maxY > 1.0) {
            maxY = 1.0;
         }
      }

      double bMinX;
      double bMinY;
      double bMinZ;
      double bMaxX;
      double bMaxY;
      double bMaxZ;
      switch (dir) {
         case 1:
            bMinX = 1.0 - maxZ;
            bMinY = minY;
            bMinZ = minX;
            bMaxX = 1.0 - minZ;
            bMaxY = maxY;
            bMaxZ = maxX;
            break;
         case 2:
            bMinX = 1.0 - maxX;
            bMinY = minY;
            bMinZ = 1.0 - maxZ;
            bMaxX = 1.0 - minX;
            bMaxY = maxY;
            bMaxZ = 1.0 - minZ;
            break;
         case 3:
            bMinX = minZ;
            bMinY = minY;
            bMinZ = 1.0 - maxX;
            bMaxX = maxZ;
            bMaxY = maxY;
            bMaxZ = 1.0 - minX;
            break;
         default:
            bMinX = minX;
            bMinY = minY;
            bMinZ = minZ;
            bMaxX = maxX;
            bMaxY = maxY;
            bMaxZ = maxZ;
            break;
      }

      // guarda: caixa degenerada/NaN apos clamp/rotacao nao colide — AABB/Shapes do 1.21.1 rejeitam min>max (crash no initCache do registro)
      if (Double.isNaN(bMinX) || Double.isNaN(bMinY) || Double.isNaN(bMinZ) || Double.isNaN(bMaxX) || Double.isNaN(bMaxY) || Double.isNaN(bMaxZ)
         || bMaxX <= bMinX || bMaxY <= bMinY || bMaxZ <= bMinZ) {
         return;
      }

      boxes.add(Shapes.create(new net.minecraft.world.phys.AABB(bMinX, bMinY, bMinZ, bMaxX, bMaxY, bMaxZ)));
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final MapCodec<BlockBulletPress> CODEC = Block.simpleCodec(props -> new BlockBulletPress());

   @Override
   public MapCodec<? extends BaseEntityBlock> codec() {
      return CODEC;
   }

}

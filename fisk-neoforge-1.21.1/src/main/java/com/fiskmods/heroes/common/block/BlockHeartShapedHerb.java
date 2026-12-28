package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: BlockHeartShapedHerb original (1.7.10) integral — erva de crescimento lento (growthDelay 60) em 5
// estágios; a chance de impotência (bit 8 da metadata) trava o amadurecimento no estágio 5, e o estágio 6
// (variante netherrack/soul sand) tem poucos drops
// NOTA (1.21.1): metadata (estágio 3 bits + impotente bit 8) vira AGE (herdado do CropBlock) + IMPOTENT; o
// crescimento roda no randomTick customizado (func_149674_a da base) sobre canGrow/grow fiéis, e o bonemeal
// roteia p/ grow com impotência 0.4F (func_149853_b). Drops de quebra via loot table (datapack F7) — o decay
// e o helper getHerbDrops carregam a lógica fiel. O renderer customizado por renderPass (ícones
// leaf/roots/foliage, cor por passe e luz empacotada por estágio via func_149720_d/func_149677_c) não tem
// equivalente — renderPass mantido para compatibilidade, visual fica nos assets F6.
public class BlockHeartShapedHerb extends BlockCropsSH {
   // fiel: bit 8 da metadata (impotente)
   public static final BooleanProperty IMPOTENT = BooleanProperty.create("impotent");
   public static int renderPass;
   private static final VoxelShape[] SHAPES = new VoxelShape[8];

   static {
      // fiel: func_149756_a do BlockCrops (1.7) — caixas por estágio
      float f = 0.0625F;
      for (int stage = 0; stage < 8; stage++) {
         float f2 = (stage == 0 ? 4 : (stage == 1 ? 3 : 1)) * f;
         float h = (stage == 0 ? 4 : (stage == 1 ? 8 : 16)) * f;
         SHAPES[stage] = Shapes.box(f2, 0.0F, f2, 1.0F - f2, h, 1.0F - f2);
      }
   }

   public BlockHeartShapedHerb() {
      this.growthDelay = 60.0F;
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(IMPOTENT, false));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(IMPOTENT);
   }

   @Override
   public int getStage(int metadata) {
      return metadata & 7;
   }

   public static boolean isImpotent(int metadata) {
      return (metadata & 8) == 8;
   }

   public static boolean isImpotent(BlockState state) {
      return state.getValue(IMPOTENT);
   }

   private int stageOf(BlockState state) {
      return state.getValue(AGE);
   }

   private int metadataOf(BlockState state) {
      return this.stageOf(state) | (isImpotent(state) ? 8 : 0);
   }

   // fiel: canGrow original — estágio < 4 com luz >= 9 acima
   @Override
   public boolean canGrow(Level world, BlockPos pos, int metadata, RandomSource rand) {
      return this.getStage(metadata) < 4 && world.getRawBrightness(pos.above(), 0) >= 9;
   }

   // fiel: grow original (updateTick) — impotência 0.1F
   @Override
   public void grow(Level world, BlockPos pos, int metadata, RandomSource rand) {
      this.grow(world, pos, metadata, rand, 0.1F);
   }

   // fiel: grow original com impotência — sobe o estágio (teto 4); impotente maduro vira estágio 5;
   // não-impotente pode se tornar impotente (mesmo estágio) com chance impotency
   protected void grow(Level world, BlockPos pos, int metadata, RandomSource rand, float impotency) {
      int impotent = metadata & 8;
      int stage = Math.min(this.getStage(metadata) + 1, 4);
      if (stage == 4 && impotent == 8) {
         stage = 5;
      } else if (impotent == 0 && impotency > 0.0F && rand.nextFloat() < impotency) {
         impotent = 8;
      }

      world.setBlock(pos, this.defaultBlockState().setValue(AGE, stage).setValue(IMPOTENT, impotent == 8), 2);
   }

   // fiel: func_149853_b (bonemeal) — grow com impotência 0.4F
   public void bonemealGrow(ServerLevel level, BlockPos pos, BlockState state, RandomSource rand) {
      this.grow(level, pos, this.metadataOf(state), rand, 0.4F);
   }

   @Override
   public boolean isRandomlyTicking(BlockState state) {
      return true;
   }

   // fiel: func_149674_a (updateTick da base BlockCropsSH) sobre a erva
   @Override
   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {
      this.checkBlockDecay(level, pos, state);
      int metadata = this.metadataOf(state);
      if (this.canGrow(level, pos, metadata, rand)) {
         float f = this.getFertility(level, pos);
         if (rand.nextInt((int)(this.growthDelay / f) + 1) == 0) {
            this.grow(level, pos, metadata, rand);
         }
      }
   }

   // fiel: performBonemeal do CropBlock roteado para a lógica original (func_149853_b)
   @Override
   public void performBonemeal(ServerLevel level, RandomSource rand, BlockPos pos, BlockState state) {
      this.bonemealGrow(level, pos, state, rand);
   }

   // fiel: func_149851_a (IGrowable.isGrowable) — estágio < 4
   @Override
   public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
      return this.stageOf(state) < 4;
   }

   // fiel: func_149855_e (checkBlockDecay do BlockCrops) — sem suporte: derruba os drops fiéis e some
   protected void checkBlockDecay(Level level, BlockPos pos, BlockState state) {
      if (!this.canSurvive(state, level, pos)) {
         for (ItemStack drop : this.getHerbDrops(state, 0, level.random)) {
            Block.popResource(level, pos, drop);
         }

         level.destroyBlock(pos, false);
      }
   }

   // fiel: func_149718_j (canBlockStay) — estágio 6 só vive sobre netherrack/soul sand; senão o suporte padrão
   // (func_149854_a do original: só farmland — já é o mayPlaceOn do CropBlock)
   @Override
   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      if (this.stageOf(state) == 6) {
         BlockState below = level.getBlockState(pos.below());
         return below.is(Blocks.NETHERRACK) || below.is(Blocks.SOUL_SAND);
      }

      return super.canSurvive(state, level, pos);
   }

   // fiel: func_149756_a (setBlockBoundsBasedOnState do BlockCrops)
   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPES[this.stageOf(state)];
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }

   // fiel: quantityDropped original — estágio 6 quase nunca dropa (1/8)
   public int quantityDropped(int metadata, RandomSource rand) {
      return this.getStage(metadata) == 6 && rand.nextInt(8) != 0 ? 0 : 1;
   }

   // fiel: func_149650_a — madura (estágio 4) dropa a erva; demais, a raiz
   protected Item getDroppedItem(int metadata) {
      return this.getStage(metadata) == 4 ? this.getBaseCropItem() : this.getBaseSeedItem();
   }

   // fiel: getDrops original — count do quantityDropped + bônus de raízes na erva madura (3+fortune rolagens,
   // nextInt(15) <= 4). NOTA: o dano func_149692_a (metadata) não tem variantes no port — drops sem dano.
   public ArrayList<ItemStack> getHerbDrops(BlockState state, int fortune, RandomSource rand) {
      ArrayList<ItemStack> ret = new ArrayList<>();
      int metadata = this.metadataOf(state);
      int count = this.quantityDropped(metadata, rand);

      for (int i = 0; i < count; i++) {
         Item item = this.getDroppedItem(metadata);
         if (item != null) {
            ret.add(new ItemStack(item));
         }
      }

      int stage = this.getStage(metadata);
      if (stage == 4) {
         for (int i = 0; i < 3 + fortune; i++) {
            if (rand.nextInt(15) <= stage) {
               ret.add(new ItemStack(this.getBaseSeedItem()));
            }
         }
      }

      return ret;
   }

   protected Item getBaseSeedItem() {
      return ModItems.heartShapedHerbRoot;
   }

   public Item getBaseCropItem() {
      return ModItems.heartShapedHerb;
   }
}

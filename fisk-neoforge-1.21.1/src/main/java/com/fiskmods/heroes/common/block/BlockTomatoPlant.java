package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: BlockTomatoPlant original (1.7.10) integral — plantacao de tomate de 2 blocos (base + topo a partir do estagio 3), crescimento lento (growthDelay 50) com fertilidade, bone meal 1-3 estagios, colheita ao clicar na base madura (1-3 tomates, 5% podre)
// NOTA (1.21.1): metadata (estagio 3 bits + topo bit 8) vira AGE (herdado do CropBlock) + TOP; o crescimento roda no randomTick customizado (func_149674_a original) sobre canGrow/getFertility da base; drops de quebra via loot table (datapack F7) — a colheita manual spawna os itens fieis; icones bottom/top por estagio pendentes nos assets F6.
public class BlockTomatoPlant extends BlockCropsSH {
   // fiel: isBottom(metadata) — (metadata & 8) == 0
   public static final BooleanProperty TOP = BooleanProperty.create("top");
   private static final VoxelShape[] SHAPES = new VoxelShape[16];

   static {
      float f = 0.0625F;
      for (int stage = 0; stage < 8; stage++) {
         float f2 = (stage == 0 ? 4 : (stage == 1 ? 3 : 1)) * f;
         float hBottom = (stage == 0 ? 4 : (stage == 1 ? 8 : 16)) * f;
         SHAPES[stage] = Shapes.box(f2, 0.0F, f2, 1.0F - f2, hBottom, 1.0F - f2);
         SHAPES[stage | 8] = Shapes.box(f2, 0.0F, f2, 1.0F - f2, 12 * f, 1.0F - f2);
      }
   }

   public BlockTomatoPlant() {
      this.growthDelay = 50.0F;
      this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0).setValue(TOP, false));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(TOP);
   }

   @Override
   public int getStage(int metadata) {
      return metadata & 7;
   }

   public static boolean isBottom(int metadata) {
      return (metadata & 8) == 0;
   }

   public static boolean isBottom(BlockState state) {
      return !state.getValue(TOP);
   }

   private int stageOf(BlockState state) {
      return state.getValue(AGE);
   }

   private BlockState withStage(BlockState state, int stage) {
      return state.setValue(AGE, Math.min(stage, 7));
   }

   // fiel: func_149727_a (onBlockActivated) — colher a base madura; clique no topo delega a base
   @Override
   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      if (!isBottom(state) && level.getBlockState(pos.below()).is(this)) {
         return this.useItemOn(stack, level.getBlockState(pos.below()), level, pos.below(), player, hand, hit);
      }

      if (this.stageOf(state) >= 7) {
         if (!level.isClientSide()) {
            // fiel: dropBlockAsItem + base=3, topo=3|8
            for (ItemStack drop : this.getHarvestDrops(level)) {
               Block.popResource(level, pos, drop);
            }

            level.setBlock(pos, this.withStage(state, 3), 2);
            if (level.getBlockState(pos.above()).is(this)) {
               BlockState top = level.getBlockState(pos.above());
               level.setBlock(pos.above(), this.withStage(top.setValue(TOP, true), 3), 2);
            }
         }

         return ItemInteractionResult.sidedSuccess(level.isClientSide());
      }

      return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
   }

   // fiel: getDrops original (colheita) — 1-3 tomates, 1/20 podre
   private List<ItemStack> getHarvestDrops(Level level) {
      java.util.ArrayList<ItemStack> ret = new java.util.ArrayList<>();
      int count = 1 + level.random.nextInt(3);

      for (int i = 0; i < count; i++) {
         ret.add(new ItemStack(level.random.nextInt(20) == 0 ? ModItems.rottenTomato : ModItems.tomato));
      }

      return ret;
   }

   @Override
   public boolean canGrow(Level world, BlockPos pos, int metadata, RandomSource rand) {
      return isBottom(metadata) && super.canGrow(world, pos, metadata, rand);
   }

   @Override
   public void grow(Level world, BlockPos pos, int metadata, RandomSource rand) {
      this.growTo(world, pos, this.getStage(metadata) + 1, rand);
   }

   // fiel: growTo original — sobe pro topo a partir do estagio 3 (planta o bloco de cima se houver espaco)
   protected void growTo(Level level, BlockPos pos, int stage, RandomSource rand) {
      int clamped = Math.min(stage, 7);
      BlockState state = level.getBlockState(pos);
      if (clamped > 2) {
         if (level.getBlockState(pos.above()).is(this)) {
            level.setBlock(pos.above(), this.withStage(level.getBlockState(pos.above()).setValue(TOP, true), clamped), 2);
         } else if (level.isEmptyBlock(pos.above())) {
            level.setBlock(pos.above(), this.withStage(this.defaultBlockState().setValue(TOP, true), clamped), 2);
         } else {
            clamped = 2;
         }
      }

      level.setBlock(pos, this.withStage(state.setValue(TOP, false), clamped), 2);
   }

   // fiel: func_149853_b (bonemeal) — <2→2, senao +1..3 clamp 7; no topo delega a base
   public void bonemealGrow(ServerLevel level, BlockPos pos, BlockState state, RandomSource rand) {
      if (isBottom(state)) {
         int stage = this.stageOf(state);
         if (stage < 2) {
            stage = 2;
         } else {
            stage = Math.min(stage + rand.nextIntBetweenInclusive(1, 3), 7);
         }

         this.growTo(level, pos, stage, rand);
      } else if (level.getBlockState(pos.below()).is(this)) {
         this.bonemealGrow(level, pos.below(), level.getBlockState(pos.below()), rand);
      }
   }

   @Override
   public boolean isRandomlyTicking(BlockState state) {
      return true;
   }

   // fiel: func_149674_a (updateTick original da base BlockCropsSH) sobre o tomate
   @Override
   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource rand) {
      this.checkBlockDecay(level, pos, state);
      int metadata = this.stageOf(state) | (isBottom(state) ? 0 : 8);
      if (this.canGrow(level, pos, metadata, rand)) {
         float f = this.getFertility(level, pos);
         if (rand.nextInt((int)(this.growthDelay / f) + 1) == 0) {
            this.grow(level, pos, metadata, rand);
         }
      }
   }

   // fiel: performBonemeal do CropBlock roteado para a logica original (func_149853_b)
   @Override
   public void performBonemeal(ServerLevel level, RandomSource rand, BlockPos pos, BlockState state) {
      this.bonemealGrow(level, pos, state, rand);
   }

   @Override
   public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
      return isBottom(state) ? this.stageOf(state) < 7 : level.getBlockState(pos.below()).is(this);
   }

   // fiel: func_149719_a (setBlockBoundsBasedOnState) — caixas por estagio pre-calculadas
   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPES[this.stageOf(state) | (isBottom(state) ? 0 : 8)];
   }

   @Override
   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }

   // fiel: func_149855_e (checkBlockDecay) — sem suporte: a base derruba o topo (se houver) e cai
   protected void checkBlockDecay(Level level, BlockPos pos, BlockState state) {
      if (!this.canStay(level, pos, state)) {
         if (isBottom(state) && level.getBlockState(pos.above()).is(this)) {
            level.destroyBlock(pos.above(), false);
         }

         level.destroyBlock(pos, false);
      }
   }

   // fiel: func_149718_j (canBlockStay)
   public boolean canStay(Level level, BlockPos pos, BlockState state) {
      if (!level.getBlockState(pos).is(this)) {
         return super.canSurvive(state, level, pos);
      }

      return isBottom(state)
         ? (level.getBlockState(pos.above()).is(this) || this.stageOf(state) < 3) && super.canSurvive(state, level, pos)
         : level.getBlockState(pos.below()).is(this);
   }

   @Override
   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return level instanceof Level l ? this.canStay(l, pos, state) : super.canSurvive(state, level, pos);
   }

   // fiel: func_149681_a (onBlockHarvested) — quebrar um bloco remove o outro (criativo no topo remove a base)
   @Override
   public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, net.minecraft.world.level.block.entity.BlockEntity blockEntity, ItemStack tool) {
      super.playerDestroy(level, player, pos, state, blockEntity, tool);
      if (isBottom(state)) {
         if (level.getBlockState(pos.above()).is(this)) {
            level.destroyBlock(pos.above(), false);
         }
      } else if (player.getAbilities().instabuild && level.getBlockState(pos.below()).is(this)) {
         level.destroyBlock(pos.below(), false);
      }
   }

   // fiel: getDrops originais — <7 sementes; madura 1-3 (tomate/podre)
   public java.util.ArrayList<ItemStack> getTomatoDrops(int metadata, RandomSource rand) {
      java.util.ArrayList<ItemStack> ret = new java.util.ArrayList<>();
      if (this.getStage(metadata) < 7) {
         ret.add(new ItemStack(this.getBaseSeedItem()));
      } else {
         int count = 1 + rand.nextInt(3);

         for (int i = 0; i < count; i++) {
            ret.add(new ItemStack(rand.nextInt(20) == 0 ? ModItems.rottenTomato : this.getBaseCropItem()));
         }
      }

      return ret;
   }

   protected Item getBaseSeedItem() {
      return ModItems.tomatoSeeds;
   }

   // NOTA: getBaseCropItem() nao existe mais no CropBlock 1.21.1 (drops por loot table) — metodo interno fiel ao original
   public Item getBaseCropItem() {
      return ModItems.tomato;
   }
}

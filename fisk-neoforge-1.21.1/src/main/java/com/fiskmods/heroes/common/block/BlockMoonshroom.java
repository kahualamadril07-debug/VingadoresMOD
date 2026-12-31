package com.fiskmods.heroes.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

// fiel: BlockMoonshroom original (1.7.10) integral — cogumelo lunar de 5 variantes que se espalha
// em ticks aleatórios (grupos de até 5 num raio de 4) somente sobre solos lunares e cresce no
// cogumelo gigante com bonemeal (40% de sucesso).
// NOTA (1.21.1): a metadata 0..4 vira a propriedade VARIANT (a altura por variante do
// func_149719_a vira a caixa por variante; o func_149854_a/isFullBlock 1.7 fica absorvido pelo
// canSurvive da base + a checagem de solos lunares); WorldGenBigMoonshroom ainda não existe no
// port (lote de worldgen) — o grow destrói e restaura com false, como a falha de geração do
// original; ícones por face/variante viram modelo (assets F6).
public class BlockMoonshroom extends BushBlock implements BonemealableBlock {
   public static final IntegerProperty VARIANT = IntegerProperty.create("variant", 0, 4);
   private static final VoxelShape[] SHAPES = new VoxelShape[5];

   static {
      for (int i = 0; i < 5; i++) {
         float f1 = 0.0625F * 4.0F;
         SHAPES[i] = Shapes.box(f1, 0.0, f1, 1.0F - f1, (5 + i) * 0.0625F, 1.0F - f1);
      }
   }

   public BlockMoonshroom() {
      this(-1.0F);
   }

   public BlockMoonshroom(float light) {
      super(Material.props(Material.plants, 0.0F, -1.0F, light, net.minecraft.world.level.block.SoundType.GRASS).randomTicks());
      this.registerDefaultState(this.stateDefinition.any().setValue(VARIANT, 0));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(VARIANT);
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final MapCodec<BlockMoonshroom> CODEC = Block.simpleCodec(props -> new BlockMoonshroom());

   @Override
   public MapCodec<? extends BushBlock> codec() {
      return CODEC;
   }

   // fiel: func_149719_a (setBlockBoundsBasedOnState) — caixa por variante (colisão vazia, BushBlock)
   @Override
   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return SHAPES[state.getValue(VARIANT)];
   }

   // fiel: func_149660_a — variante aleatória ao colocar
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return this.defaultBlockState().setValue(VARIANT, context.getLevel().random.nextInt(5));
   }

   // fiel: func_149742_c (canPlaceBlockAt) — base (BushBlock) + solos lunares abaixo
   @Override
   public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
      return super.canSurvive(state, level, pos) && this.canSurviveBelow(level, pos.getX(), pos.getY(), pos.getZ());
   }

   // fiel: func_149718_j (canBlockStay) — só sobre solo/rocha lunares, dentro da altura do mundo
   protected boolean canSurviveBelow(LevelReader level, int x, int y, int z) {
      if (y >= 0 && y < 256) {
         Block block = level.getBlockState(new BlockPos(x, y - 1, z)).getBlock();
         return block == ModBlocks.lunarSoil || block == ModBlocks.compactedLunarSoil || block == ModBlocks.lunarRock;
      }

      return false;
   }

   // fiel: func_149851_a (canGrow) — sempre cresce com bonemeal
   @Override
   public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
      return true;
   }

   // fiel: func_149852_a (canUseBonemeal) — 40% de chance de sucesso
   @Override
   public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
      return random.nextFloat() < 0.4F;
   }

   // fiel: func_149853_b (onBonemeal) — tenta crescer a variante atual
   @Override
   public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
      this.grow(level, pos, state.getValue(VARIANT));
   }

   // fiel: grow original — destrói, tenta gerar o gigante e restaura se falhar
   // NOTA: WorldGenBigMoonshroom entra no lote de worldgen (a geração falha sempre até lá)
   public boolean grow(Level level, BlockPos pos, int variant) {
      level.destroyBlock(pos, false);
      level.setBlock(pos, this.defaultBlockState().setValue(VARIANT, variant), 3);
      return false;
   }

   // fiel: func_149674_a (updateTick) — espalha em grupos de até 5 num raio de 4
   @Override
   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (random.nextInt(15) == 0) {
         int r = 4;
         int maxGroupSize = 5;

         for (int x1 = pos.getX() - r; x1 <= pos.getX() + r; x1++) {
            for (int z1 = pos.getZ() - r; z1 <= pos.getZ() + r; z1++) {
               for (int y1 = pos.getY() - 1; y1 <= pos.getY() + 1; y1++) {
                  if (level.getBlockState(new BlockPos(x1, y1, z1)).getBlock() == this) {
                     if (--maxGroupSize <= 0) {
                        return;
                     }
                  }
               }
            }
         }

         int x = pos.getX() + random.nextInt(3) - 1;
         int y = pos.getY() + random.nextInt(2) - random.nextInt(2);
         int z = pos.getZ() + random.nextInt(3) - 1;

         for (int i = 0; i < 4; i++) {
            if (level.isEmptyBlock(new BlockPos(x, y, z)) && this.canSurviveBelow(level, x, y, z)) {
               pos = new BlockPos(x, y, z);
            }

            x = pos.getX() + random.nextInt(3) - 1;
            y = pos.getY() + random.nextInt(2) - random.nextInt(2);
            z = pos.getZ() + random.nextInt(3) - 1;
         }

         if (level.isEmptyBlock(new BlockPos(x, y, z)) && this.canSurviveBelow(level, x, y, z)) {
            level.setBlock(new BlockPos(x, y, z), this.defaultBlockState().setValue(VARIANT, random.nextInt(5)), 2);
         }
      }
   }
}

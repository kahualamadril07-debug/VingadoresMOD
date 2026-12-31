package com.fiskmods.heroes.common.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

// fiel: BlockLunarRedstoneOre original (1.7.10) integral — minério lunar de redstone: acende (a
// variante lit) ao atacar, pisar ou ativar, com partículas de poeira vermelha; a variante acesa
// volta ao normal no random tick. Dropa redstone com bônus de fortuna (loot table F7, como no
// getItemDropped/quantityDropped originais); a XP de quebra (1..5) segue abaixo.
// NOTA (1.21.1): o tickRate 30 (func_149738_a decodificado) sem equivalente — a decadência é o
// randomTick como no redstone ore vanilla moderno (só a variante lit recebe randomTicks); o
// setHarvestLevel("pickaxe", 1) 1.7 não tem correspondente (ferramenta correta via loot F7);
// ícones viram modelo (assets F6). As partículas "reddust" usam DustParticleOptions (molde
// EntityTrickArrow); isOpaqueCube (func_149662_c) vira canOcclude.
public class BlockLunarRedstoneOre extends Block {
   private static final DustParticleOptions REDDUST = new DustParticleOptions(new Vector3f(1.0F, 0.0F, 0.0F), 1.0F);

   private final boolean isLit;

   public BlockLunarRedstoneOre(boolean lit) {
      this(lit, -1.0F, -1.0F, -1.0F);
   }

   public BlockLunarRedstoneOre(boolean lit, float hardness, float resistance, float light) {
      super(oreProps(lit, hardness, resistance, light));
      this.isLit = lit;
   }

   private static BlockBehaviour.Properties oreProps(boolean lit, float hardness, float resistance, float light) {
      BlockBehaviour.Properties props = Material.props(Material.rock, hardness, resistance, light, null);
      // fiel: setTickRandomly(true) só na variante acesa (func_149675_a do ctor 1.7)
      return lit ? props.randomTicks() : props;
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final MapCodec<BlockLunarRedstoneOre> CODEC = Block.simpleCodec(props -> new BlockLunarRedstoneOre(false));

   @Override
   public MapCodec<? extends Block> codec() {
      return CODEC;
   }

   // fiel: func_149699_a (onBlockClicked) — acende ao atacar/clicar
   @Override
   public void attack(BlockState state, Level level, BlockPos pos, Player player) {
      this.lightUp(level, pos);
      super.attack(state, level, pos, player);
   }

   // fiel: func_149724_b (onEntityWalking) — acende ao pisar
   @Override
   public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
      this.lightUp(level, pos);
      super.stepOn(level, pos, state, entity);
   }

   // fiel: func_149727_a (onBlockActivated) — acende ao ativar (sem item)
   @Override
   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      this.lightUp(level, pos);
      return super.useWithoutItem(state, level, pos, player, hit);
   }

   // fiel: lightUp original — partículas + troca p/ a variante acesa
   private void lightUp(Level level, BlockPos pos) {
      this.spawnParticles(level, pos);
      if (this == ModBlocks.lunarRedstoneOre) {
         level.setBlock(pos, ModBlocks.litLunarRedstoneOre.defaultBlockState(), 3);
      }
   }

   // fiel: func_149674_a (updateTick) — a variante acesa volta ao normal
   @Override
   public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (this == ModBlocks.litLunarRedstoneOre) {
         level.setBlock(pos, ModBlocks.lunarRedstoneOre.defaultBlockState(), 3);
      }
   }

   // fiel: func_149734_b (randomDisplayTick) — partículas da variante acesa
   @Override
   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
      if (this.isLit) {
         this.spawnParticles(level, pos);
      }
   }

   // fiel: spawnParticles original — 6 poeiras vermelhas nas faces expostas
   private void spawnParticles(Level level, BlockPos pos) {
      double d = 0.0625;

      for (int l = 0; l < 6; l++) {
         double x1 = pos.getX() + level.random.nextFloat();
         double y1 = pos.getY() + level.random.nextFloat();
         double z1 = pos.getZ() + level.random.nextFloat();
         if (l == 0 && !level.getBlockState(pos.above()).canOcclude()) {
            y1 = pos.getY() + 1 + d;
         }

         if (l == 1 && !level.getBlockState(pos.below()).canOcclude()) {
            y1 = pos.getY() + 0 - d;
         }

         if (l == 2 && !level.getBlockState(pos.south()).canOcclude()) {
            z1 = pos.getZ() + 1 + d;
         }

         if (l == 3 && !level.getBlockState(pos.north()).canOcclude()) {
            z1 = pos.getZ() + 0 - d;
         }

         if (l == 4 && !level.getBlockState(pos.east()).canOcclude()) {
            x1 = pos.getX() + 1 + d;
         }

         if (l == 5 && !level.getBlockState(pos.west()).canOcclude()) {
            x1 = pos.getX() + 0 - d;
         }

         if (x1 < pos.getX() || x1 > pos.getX() + 1 || y1 < 0.0 || y1 > pos.getY() + 1 || z1 < pos.getZ() || z1 > pos.getZ() + 1) {
            level.addParticle(REDDUST, x1, y1, z1, 0.0, 0.0, 0.0);
         }
      }
   }

   // fiel: func_149694_d (getPickBlock) — sempre o minério apagado (como o createStackedBlock)
   @Override
   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return new ItemStack(ModBlocks.lunarRedstoneOre);
   }

   // fiel: getExpDrop original — 1..5 de XP (o drop é redstone, nunca o próprio minério;
   // o gancho moderno é o spawnAfterBreak/tryDropExperience, molde BlockOreBase)
   @Override
   public void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack, boolean dropExperience) {
      if (dropExperience && Items.REDSTONE != this.asItem()) {
         this.tryDropExperience(level, pos, stack, UniformInt.of(1, 5));
      }
   }
}

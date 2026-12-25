package com.fiskmods.heroes.common.block;

import java.util.Random;
import java.util.function.Function;
import java.util.function.IntFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de BlockOreBase (1.7.10) para 1.21.1.
 * BlockOre do 1.7.10 -> DropExperienceBlock (minerio com xp) do 1.21.1.
 * Mesmos campos e metodos originais preservados (canSilkHarvest, canFortuneHarvest,
 * itemToDrop, quantityDropped, xpDropMin/Max).
 */
public class BlockOreBase extends DropExperienceBlock {
   private final boolean canSilkHarvest;
   private final boolean canFortuneHarvest;
   private Random rand = new Random();
   private IntFunction<Item> itemToDrop;
   private Function<Random, Integer> quantityDropped;
   private int xpDropMin;
   private int xpDropMax;
   private String harvestToolClass;
   private int harvestLevel;

   public BlockOreBase(boolean silk, boolean fortune) {
      this(silk, fortune, Material.rock, -1.0F, -1.0F, -1.0F, null);
   }

   public BlockOreBase(boolean silk, boolean fortune, Material material, float hardness, float resistance, float light, net.minecraft.world.level.block.SoundType sound) {
      super(UniformInt.of(0, 0), Material.props(material, hardness, resistance, light, sound));
      this.canSilkHarvest = silk;
      this.canFortuneHarvest = fortune;
   }

   /** fiel ao original setHarvestLvl(String, int). */
   public BlockOreBase setHarvestLvl(String toolClass, int level) {
      this.harvestToolClass = toolClass;
      this.harvestLevel = level;
      return this;
   }

   public BlockOreBase setItemDrop(IntFunction<Item> f) {
      this.itemToDrop = f;
      return this;
   }

   public BlockOreBase setQuantityDropped(Function<Random, Integer> f) {
      this.quantityDropped = f;
      return this;
   }

   public BlockOreBase setXpDrop(int min, int max) {
      this.xpDropMin = min;
      this.xpDropMax = max;
      return this;
   }

   // fiel a func_149700_E (canSilkHarvest)
   protected boolean func_149700_E() {
      return this.canSilkHarvest;
   }

   // fiel a func_149650_a (getItemDropped)
   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return this.itemToDrop != null ? this.itemToDrop.apply(metadata) : this.asItem();
   }

   // fiel a func_149745_a (quantityDropped)
   public int func_149745_a(Random random) {
      return this.quantityDropped != null ? this.quantityDropped.apply(random) : 1;
   }

   // fiel a func_149679_a (quantityDroppedWithBonus)
   public int func_149679_a(int fortune, Random rand) {
      if (fortune > 0 && this.canFortuneHarvest && this.func_149650_a(0, rand, fortune) != this.asItem()) {
         int i = rand.nextInt(fortune + 2) - 1;
         if (i < 0) {
            i = 0;
         }
         return this.func_149745_a(rand) * (i + 1);
      } else {
         return this.func_149745_a(rand);
      }
   }

   // fiel a getExpDrop
   public int getExpDrop(int fortune) {
      return this.xpDropMax > 0 ? this.xpDropMin + this.rand.nextInt(this.xpDropMax - this.xpDropMin + 1) : 0;
   }

   // gancho 1.21.1: xp drop fiel ao original (xpDropMin..xpDropMax)
   @Override
   public void spawnAfterBreak(BlockState state, ServerLevel level, BlockPos pos, ItemStack stack, boolean dropExperience) {
      if (dropExperience && this.xpDropMax > 0) {
         int xp = this.xpDropMin + this.rand.nextInt(this.xpDropMax - this.xpDropMin + 1);
         if (xp > 0) {
            this.tryDropExperience(level, pos, stack, UniformInt.of(this.xpDropMin, this.xpDropMax));
         }
      }
      super.spawnAfterBreak(state, level, pos, stack, dropExperience);
   }
}

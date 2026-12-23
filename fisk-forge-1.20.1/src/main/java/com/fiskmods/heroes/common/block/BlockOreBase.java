package com.fiskmods.heroes.common.block;

import java.util.Random;
import java.util.function.Function;
import java.util.function.IntFunction;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.item.Item;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;

public class BlockOreBase extends DropExperienceBlock {
   private final boolean canSilkHarvest;
   private final boolean canFortuneHarvest;
   private Random random = new Random();
   private IntFunction<Item> itemToDrop;
   private Function<Random, Integer> quantityDropped;
   private int xpDropMin;
   private int xpDropMax;

   public BlockOreBase(boolean silk, boolean fortune) {
      this.canSilkHarvest = silk;
      this.canFortuneHarvest = fortune;
   }

   public BlockOreBase setHarvestLvl(String toolClass, int level) {
      this.setHarvestLevel(toolClass, level);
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

   protected boolean canSilkHarvest() {
      return this.canSilkHarvest;
   }

   public Item getCloneItemStack(int metadata, Random random, int fortune) {
      return this.itemToDrop != null ? this.itemToDrop.apply(metadata) : Item.getItemFromBlock(this);
   }

   public int damageDropped(int metadata) {
      return 0;
   }

   public int quantityDropped(Random random) {
      return this.quantityDropped != null ? this.quantityDropped.apply(random) : 1;
   }

   public int quantityDroppedWithBonus(int fortune, Random random) {
      if (fortune > 0 && this.canFortuneHarvest && this.getCloneItemStack(0, random, fortune) != Item.getItemFromBlock(this)) {
         int i = random.nextInt(fortune + 2) - 1;
         if (i < 0) {
            i = 0;
         }

         return this.quantityDropped(random) * (i + 1);
      } else {
         return this.quantityDropped(random);
      }
   }

   public int getExpDrop(BlockGetter world, int metadata, int fortune) {
      return this.xpDropMax > 0 ? Mth.getRandomIntegerInRange(this.random, this.xpDropMin, this.xpDropMax) : 0;
   }
}

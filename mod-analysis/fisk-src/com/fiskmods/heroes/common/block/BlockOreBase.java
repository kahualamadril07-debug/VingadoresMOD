package com.fiskmods.heroes.common.block;

import java.util.Random;
import java.util.function.Function;
import java.util.function.IntFunction;
import net.minecraft.block.BlockOre;
import net.minecraft.item.Item;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

public class BlockOreBase extends BlockOre {
   private final boolean canSilkHarvest;
   private final boolean canFortuneHarvest;
   private Random rand = new Random();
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

   protected boolean func_149700_E() {
      return this.canSilkHarvest;
   }

   public Item func_149650_a(int metadata, Random rand, int fortune) {
      return this.itemToDrop != null ? this.itemToDrop.apply(metadata) : Item.func_150898_a(this);
   }

   public int func_149692_a(int metadata) {
      return 0;
   }

   public int func_149745_a(Random random) {
      return this.quantityDropped != null ? this.quantityDropped.apply(random) : 1;
   }

   public int func_149679_a(int fortune, Random rand) {
      if (fortune > 0 && this.canFortuneHarvest && this.func_149650_a(0, rand, fortune) != Item.func_150898_a(this)) {
         int i = rand.nextInt(fortune + 2) - 1;
         if (i < 0) {
            i = 0;
         }

         return this.func_149745_a(rand) * (i + 1);
      } else {
         return this.func_149745_a(rand);
      }
   }

   public int getExpDrop(IBlockAccess world, int metadata, int fortune) {
      return this.xpDropMax > 0 ? MathHelper.func_76136_a(this.rand, this.xpDropMin, this.xpDropMax) : 0;
   }
}

package com.fiskmods.heroes.common.villager;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.recipe.pizza.Pizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBoundingBox;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureVillagePieces.Start;
import net.minecraft.world.gen.structure.StructureVillagePieces.Village;
import net.minecraftforge.common.ChestGenHooks;

public class StructurePizzeria extends Village {
   private boolean hasMadeChest;
   private boolean hasMadePizza;

   public StructurePizzeria() {
   }

   public StructurePizzeria(Start start, int type, Random rand, StructureBoundingBox bb, int dir) {
      super(start, type);
      this.field_74885_f = dir;
      this.field_74887_e = bb;
   }

   public static StructurePizzeria func_74915_a(Start start, List pieces, Random rand, int minX, int minY, int minZ, int dir, int type) {
      StructureBoundingBox bb = StructureBoundingBox.func_78889_a(minX, minY, minZ, 0, 0, 0, 11, 7, 12, dir);
      return func_74895_a(bb) && StructureComponent.func_74883_a(pieces, bb) == null ? new StructurePizzeria(start, type, rand, bb, dir) : null;
   }

   protected void func_143012_a(NBTTagCompound nbt) {
      super.func_143012_a(nbt);
      nbt.func_74757_a("Chest", this.hasMadeChest);
      nbt.func_74757_a("Pizza", this.hasMadePizza);
   }

   protected void func_143011_b(NBTTagCompound nbt) {
      super.func_143011_b(nbt);
      this.hasMadeChest = nbt.func_74767_n("Chest");
      this.hasMadePizza = nbt.func_74767_n("Pizza");
   }

   public boolean func_74875_a(World world, Random rand, StructureBoundingBox bb) {
      if (this.field_143015_k < 0) {
         this.field_143015_k = this.func_74889_b(world, bb);
         if (this.field_143015_k < 0) {
            return true;
         }

         this.field_74887_e.func_78886_a(0, this.field_143015_k - this.field_74887_e.field_78894_e + 7 - 1, 0);
      }

      this.func_151549_a(world, bb, 0, 1, 0, 10, 5, 11, Blocks.field_150350_a, Blocks.field_150350_a, false);
      this.func_151549_a(world, bb, 0, 0, 4, 10, 0, 11, Blocks.field_150347_e, Blocks.field_150347_e, false);
      this.func_151549_a(world, bb, 1, 0, 0, 6, 0, 4, Blocks.field_150347_e, Blocks.field_150347_e, false);
      this.func_151549_a(world, bb, 7, -1, 0, 9, -1, 2, Blocks.field_150351_n, Blocks.field_150351_n, false);
      this.func_151549_a(world, bb, 7, 0, 0, 9, 0, 2, Blocks.field_150350_a, Blocks.field_150350_a, false);
      int i = this.func_151555_a(Blocks.field_150446_ar, 3);
      this.func_151556_a(world, bb, 8, 0, 3, 9, 0, 3, Blocks.field_150446_ar, i, Blocks.field_150446_ar, i, false);
      i = this.func_151555_a(Blocks.field_150446_ar, 1);
      this.func_151556_a(world, bb, 6, 0, 1, 6, 0, 2, Blocks.field_150446_ar, i, Blocks.field_150446_ar, i, false);
      this.func_151550_a(world, Blocks.field_150347_e, 0, 7, 0, 3, bb);
      this.func_151549_a(world, bb, 0, 6, 3, 10, 6, 11, Blocks.field_150333_U, Blocks.field_150333_U, false);
      this.func_151549_a(world, bb, 1, 6, 4, 9, 6, 10, Blocks.field_150350_a, Blocks.field_150350_a, false);
      this.func_151549_a(world, bb, 0, 5, 4, 10, 5, 11, Blocks.field_150364_r, Blocks.field_150364_r, false);
      this.func_151549_a(world, bb, 1, 5, 4, 9, 5, 10, Blocks.field_150334_T, Blocks.field_150334_T, false);
      this.func_151549_a(world, bb, 0, 4, 4, 10, 4, 11, Blocks.field_150347_e, Blocks.field_150347_e, false);
      this.func_151549_a(world, bb, 1, 4, 6, 9, 4, 10, Blocks.field_150350_a, Blocks.field_150350_a, false);
      i = this.func_151555_a(Blocks.field_150476_ad, 7);
      this.func_151556_a(world, bb, 0, 5, 3, 10, 5, 3, Blocks.field_150476_ad, i, Blocks.field_150476_ad, i, false);
      this.func_151549_a(world, bb, 0, 1, 4, 0, 4, 4, Blocks.field_150364_r, Blocks.field_150364_r, false);
      this.func_151549_a(world, bb, 0, 1, 11, 0, 4, 11, Blocks.field_150364_r, Blocks.field_150364_r, false);
      this.func_151549_a(world, bb, 10, 1, 4, 10, 4, 4, Blocks.field_150364_r, Blocks.field_150364_r, false);
      this.func_151549_a(world, bb, 10, 1, 11, 10, 4, 11, Blocks.field_150364_r, Blocks.field_150364_r, false);
      this.func_151549_a(world, bb, 7, 1, 4, 7, 3, 5, Blocks.field_150347_e, Blocks.field_150347_e, false);
      this.func_151549_a(world, bb, 1, 1, 5, 6, 3, 5, Blocks.field_150364_r, Blocks.field_150364_r, false);
      this.func_151549_a(world, bb, 1, 2, 5, 6, 3, 5, Blocks.field_150410_aZ, Blocks.field_150410_aZ, false);
      this.func_151549_a(world, bb, 2, 2, 5, 2, 3, 5, Blocks.field_150344_f, Blocks.field_150344_f, false);
      this.func_151549_a(world, bb, 5, 2, 5, 5, 3, 5, Blocks.field_150344_f, Blocks.field_150344_f, false);
      this.func_151549_a(world, bb, 8, 3, 4, 9, 3, 4, Blocks.field_150344_f, Blocks.field_150344_f, false);
      this.func_151549_a(world, bb, 1, 1, 11, 9, 4, 11, Blocks.field_150347_e, Blocks.field_150347_e, false);
      this.func_151549_a(world, bb, 6, 1, 11, 9, 3, 11, Blocks.field_150344_f, Blocks.field_150344_f, false);
      this.func_151550_a(world, Blocks.field_150410_aZ, 0, 8, 2, 11, bb);
      this.func_151549_a(world, bb, 0, 1, 5, 0, 3, 10, Blocks.field_150344_f, Blocks.field_150344_f, false);
      this.func_151550_a(world, Blocks.field_150410_aZ, 0, 0, 2, 7, bb);
      this.func_151549_a(world, bb, 10, 1, 5, 10, 3, 10, Blocks.field_150344_f, Blocks.field_150344_f, false);
      this.func_151550_a(world, Blocks.field_150410_aZ, 0, 10, 2, 9, bb);
      this.func_151550_a(world, Blocks.field_150410_aZ, 0, 10, 2, 6, bb);
      if (!this.hasMadeChest) {
         i = this.func_74862_a(1);
         int j = this.func_74865_a(1, 6);
         int k = this.func_74873_b(1, 6);
         if (bb.func_78890_b(j, i, k)) {
            this.hasMadeChest = true;
            this.func_74879_a(
               world, bb, rand, 1, 1, 6, ChestGenHooks.getItems("fiskheroes.pizzeriaChest", rand), ChestGenHooks.getCount("fiskheroes.pizzeriaChest", rand)
            );
         }
      }

      if (!this.hasMadePizza) {
         i = this.func_74862_a(2);
         int j = this.func_74865_a(1, 8);
         int k = this.func_74873_b(1, 8);
         if (bb.func_78890_b(j, i, k)) {
            if (world.func_147439_a(j, i, k) != ModBlocks.pizza) {
               world.func_147465_d(j, i, k, ModBlocks.pizza, 0, 2);
               TileEntityPizza tile = (TileEntityPizza)world.func_147438_o(j, i, k);
               if (tile != null) {
                  tile.pizza = Pizza.generate(rand, 1 + rand.nextInt(3));
               }
            }

            this.hasMadePizza = true;
         }
      }

      this.func_151549_a(world, bb, 1, 1, 9, 3, 4, 10, Blocks.field_150336_V, Blocks.field_150336_V, false);
      this.func_151549_a(world, bb, 2, 5, 9, 2, 6, 9, Blocks.field_150336_V, Blocks.field_150336_V, false);
      this.func_151550_a(world, Blocks.field_150463_bK, 0, 2, 7, 9, bb);
      this.func_151550_a(world, Blocks.field_150389_bf, this.func_151555_a(Blocks.field_150389_bf, 5), 4, 4, 9, bb);
      this.func_151550_a(world, Blocks.field_150389_bf, this.func_151555_a(Blocks.field_150389_bf, 5), 4, 4, 10, bb);
      i = this.func_151555_a(Blocks.field_150389_bf, 7);
      this.func_151556_a(world, bb, 1, 4, 8, 4, 4, 8, Blocks.field_150389_bf, i, Blocks.field_150389_bf, i, false);
      this.func_151550_a(world, ModBlocks.pizzaOven, this.func_151555_a(ModBlocks.pizzaOven, 0), 2, 2, 9, bb);
      this.func_151556_a(world, bb, 1, 1, 8, 3, 1, 8, Blocks.field_150333_U, 8, Blocks.field_150333_U, 8, false);
      this.func_151549_a(world, bb, 5, 1, 7, 5, 1, 10, Blocks.field_150334_T, Blocks.field_150334_T, false);
      this.func_151550_a(world, Blocks.field_150344_f, 0, 9, 1, 10, bb);
      this.func_151550_a(world, Blocks.field_150476_ad, this.func_151555_a(Blocks.field_150476_ad, 3), 8, 1, 10, bb);
      this.func_151550_a(world, Blocks.field_150476_ad, this.func_151555_a(Blocks.field_150476_ad, 0), 9, 1, 9, bb);
      this.func_151550_a(world, Blocks.field_150422_aJ, 0, 8, 1, 9, bb);
      this.func_151550_a(world, Blocks.field_150452_aw, 0, 8, 2, 9, bb);
      this.func_151549_a(world, bb, 1, 1, 0, 1, 2, 0, Blocks.field_150422_aJ, Blocks.field_150422_aJ, false);
      this.func_151549_a(world, bb, 6, 1, 0, 6, 2, 0, Blocks.field_150422_aJ, Blocks.field_150422_aJ, false);
      this.func_151556_a(world, bb, 1, 3, 0, 6, 3, 1, Blocks.field_150325_L, 13, Blocks.field_150325_L, 13, false);
      this.func_151556_a(world, bb, 1, 4, 2, 6, 4, 3, Blocks.field_150325_L, 13, Blocks.field_150325_L, 13, false);
      this.func_74881_a(world, bb, rand, 9, 1, 4, this.func_151555_a(Blocks.field_150466_ao, 3));
      this.func_74881_a(world, bb, rand, 8, 1, 4, this.func_151555_a(Blocks.field_150466_ao, 3));

      for (int var13 = 0; var13 < 2; var13++) {
         int j = var13 * 2;
         this.func_151550_a(world, Blocks.field_150422_aJ, 0, 2 + j, 1, 2 + j, bb);
         this.func_151550_a(world, Blocks.field_150452_aw, 0, 2 + j, 2, 2 + j, bb);
         this.func_151550_a(world, Blocks.field_150476_ad, this.func_151555_a(Blocks.field_150476_ad, 1), 1 + j, 1, 2 + j, bb);
         this.func_151550_a(world, Blocks.field_150476_ad, this.func_151555_a(Blocks.field_150476_ad, 0), 3 + j, 1, 2 + j, bb);
      }

      this.func_151549_a(world, bb, 8, 3, 5, 9, 3, 5, Blocks.field_150478_aa, Blocks.field_150478_aa, false);
      this.func_151550_a(world, Blocks.field_150478_aa, 0, 5, 3, 10, bb);
      this.func_151550_a(world, Blocks.field_150478_aa, 0, 1, 3, 7, bb);

      for (int var14 = 0; var14 <= 11; var14++) {
         for (int j = 0; j <= 12; j++) {
            if (j == 2 && var14 == 9) {
               this.func_74871_b(world, j, 8, var14, bb);
            } else {
               this.func_74871_b(world, j, 7, var14, bb);
            }

            if (var14 > 3 || j > 0 && j < 11) {
               this.func_151554_b(world, Blocks.field_150347_e, 0, j, -1, var14, bb);
            }
         }
      }

      this.func_74893_a(world, bb, 2, 1, 7, 1);
      return true;
   }

   protected int func_74888_b(int num) {
      return SHVillagers.PIZZA_CHEF_ID;
   }

   protected int func_151555_a(Block block, int metadata) {
      if (BlockStairs.func_150148_a(block)) {
         int[][] m = new int[][]{{0, 1, 3, 2}, {2, 3, 0, 1}, {0, 1, 2, 3}, {2, 3, 1, 0}};
         return m[this.field_74885_f & 3][metadata & 3] | metadata & 4;
      } else {
         return super.func_151555_a(block, metadata);
      }
   }
}

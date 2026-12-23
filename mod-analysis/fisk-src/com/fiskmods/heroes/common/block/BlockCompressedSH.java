package com.fiskmods.heroes.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.IBlockAccess;

public abstract class BlockCompressedSH extends Block {
   public BlockCompressedSH() {
      super(Material.field_151573_f);
      this.func_149672_a(Block.field_149777_j);
   }

   public boolean isBeaconBase(IBlockAccess world, int x, int y, int z, int beaconX, int beaconY, int beaconZ) {
      return true;
   }

   public static class Eternium extends BlockCompressedSH {
      public Eternium() {
         this.setHarvestLevel("pickaxe", 3);
         this.func_149711_c(7.5F);
         this.func_149752_b(6000.0F);
      }
   }

   public static class GoldTitanium extends BlockCompressedSH {
      public GoldTitanium() {
         this.setHarvestLevel("pickaxe", 2);
         this.func_149711_c(8.0F);
         this.func_149752_b(200.0F);
      }
   }

   public static class IridescentGold extends BlockCompressedSH {
      public IridescentGold() {
         this.setHarvestLevel("pickaxe", 2);
         this.func_149711_c(4.0F);
         this.func_149752_b(10.0F);
      }
   }

   public static class Titanium extends BlockCompressedSH {
      public Titanium() {
         this.setHarvestLevel("pickaxe", 2);
         this.func_149711_c(10.0F);
         this.func_149752_b(100.0F);
      }
   }

   public static class Tutridium extends BlockCompressedSH {
      public Tutridium() {
         this.setHarvestLevel("pickaxe", 2);
         this.func_149711_c(5.0F);
         this.func_149752_b(10.0F);
      }
   }

   public static class Tutrite extends BlockCompressedSH {
      public Tutrite() {
         this.setHarvestLevel("pickaxe", 2);
         this.func_149711_c(5.0F);
         this.func_149752_b(10.0F);
      }
   }

   public static class Vibranium extends BlockCompressedSH {
      public Vibranium() {
         this.setHarvestLevel("pickaxe", 2);
         this.func_149711_c(5.0F);
         this.func_149752_b(4000.0F);
      }
   }
}

package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.world.level.BlockGetter;

public abstract class BlockCompressedSH extends Block {
   public BlockCompressedSH() {
      super(com.fiskmods.heroes.common.compat.Material.props(com.fiskmods.heroes.common.compat.Material.iron));
      this.setStepSound(Block.soundTypeMetal);
   }

   public boolean isBeaconBase(BlockGetter world, int x, int y, int z, int beaconX, int beaconY, int beaconZ) {
      return true;
   }

   public static class Eternium extends BlockCompressedSH {
      public Eternium() {
         this.setHarvestLevel("pickaxe", 3);
         this.setHardness(7.5F);
         this.setResistance(6000.0F);
      }
   }

   public static class GoldTitanium extends BlockCompressedSH {
      public GoldTitanium() {
         this.setHarvestLevel("pickaxe", 2);
         this.setHardness(8.0F);
         this.setResistance(200.0F);
      }
   }

   public static class IridescentGold extends BlockCompressedSH {
      public IridescentGold() {
         this.setHarvestLevel("pickaxe", 2);
         this.setHardness(4.0F);
         this.setResistance(10.0F);
      }
   }

   public static class Titanium extends BlockCompressedSH {
      public Titanium() {
         this.setHarvestLevel("pickaxe", 2);
         this.setHardness(10.0F);
         this.setResistance(100.0F);
      }
   }

   public static class Tutridium extends BlockCompressedSH {
      public Tutridium() {
         this.setHarvestLevel("pickaxe", 2);
         this.setHardness(5.0F);
         this.setResistance(10.0F);
      }
   }

   public static class Tutrite extends BlockCompressedSH {
      public Tutrite() {
         this.setHarvestLevel("pickaxe", 2);
         this.setHardness(5.0F);
         this.setResistance(10.0F);
      }
   }

   public static class Vibranium extends BlockCompressedSH {
      public Vibranium() {
         this.setHarvestLevel("pickaxe", 2);
         this.setHardness(5.0F);
         this.setResistance(4000.0F);
      }
   }
}

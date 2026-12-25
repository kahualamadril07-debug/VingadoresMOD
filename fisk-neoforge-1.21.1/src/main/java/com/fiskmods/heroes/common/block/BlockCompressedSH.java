package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.SoundType;

/**
 * Port fiel de BlockCompressedSH (1.7.10). Blocos comprimidos (base de beacon fiel).
 * Valores originais de hardness/resistance preservados.
 */
public abstract class BlockCompressedSH extends net.minecraft.world.level.block.Block {
   private String harvestToolClass;
   private int harvestLevel;

   public BlockCompressedSH(float hardness, float resistance) {
      super(Material.props(Material.ground, hardness, resistance, -1.0F, SoundType.STONE));
   }

   public BlockCompressedSH setHarvestLvl(String toolClass, int level) {
      this.harvestToolClass = toolClass;
      this.harvestLevel = level;
      return this;
   }

   // fiel a isBeaconBase -> base de beacon no 1.21.1 (tag minecraft:beacon_base gera na fase de data)
   public boolean isBeaconBase() {
      return true;
   }

   public static class Eternium extends BlockCompressedSH {
      public Eternium() {
         super(7.5F, 6000.0F);
         this.setHarvestLvl("pickaxe", 3);
      }
   }

   public static class GoldTitanium extends BlockCompressedSH {
      public GoldTitanium() {
         super(8.0F, 200.0F);
         this.setHarvestLvl("pickaxe", 2);
      }
   }

   public static class IridescentGold extends BlockCompressedSH {
      public IridescentGold() {
         super(4.0F, 10.0F);
         this.setHarvestLvl("pickaxe", 2);
      }
   }

   public static class Titanium extends BlockCompressedSH {
      public Titanium() {
         super(10.0F, 100.0F);
         this.setHarvestLvl("pickaxe", 2);
      }
   }

   public static class Tutridium extends BlockCompressedSH {
      public Tutridium() {
         super(5.0F, 10.0F);
         this.setHarvestLvl("pickaxe", 2);
      }
   }

   public static class Tutrite extends BlockCompressedSH {
      public Tutrite() {
         super(5.0F, 10.0F);
         this.setHarvestLvl("pickaxe", 2);
      }
   }

   public static class Vibranium extends BlockCompressedSH {
      public Vibranium() {
         super(5.0F, 4000.0F);
         this.setHarvestLvl("pickaxe", 2);
      }
   }
}

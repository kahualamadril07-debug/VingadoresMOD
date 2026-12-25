package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;

/**
 * Port fiel de BlockOreSH (1.7.10). Classes internas identicas.
 * Valores de hardness/resistance originais preservados nos construtores 1.21.1.
 */
public abstract class BlockOreSH {
   public BlockOreSH() {
   }

   public static class DwarfStar extends BlockOreBase {
      public DwarfStar() {
         super(true, true, Material.rock, 15.0F, 3000.0F, -1.0F, null);
         this.setItemDrop(t -> ModItems.rawDwarfStar);
         this.setHarvestLvl("pickaxe", 3);
         this.setQuantityDropped(r -> r.nextInt(3) == 0 ? 2 : 1);
         this.setXpDrop(3, 7);
      }
   }

   public static class Eternium extends BlockOreBase {
      public Eternium() {
         super(true, false, Material.rock, 5.0F, 3000.0F, -1.0F, null);
         this.setHarvestLvl("pickaxe", 3);
      }
   }

   public static class Iron extends BlockOreBase {
      public Iron() {
         super(true, false, Material.rock, 3.0F, 5.0F, -1.0F, null);
         this.setHarvestLvl("pickaxe", 1);
      }
   }

   public static class Olivine extends BlockOreBase {
      public Olivine() {
         super(true, true, Material.rock, 2.0F, 5.0F, -1.0F, null);
         this.setItemDrop(t -> ModItems.olivineDust);
         this.setHarvestLvl("pickaxe", 1);
         this.setQuantityDropped(r -> 2 + r.nextInt(2));
         this.setXpDrop(0, 2);
      }
   }

   public static class Titanium extends BlockOreBase {
      public Titanium() {
         super(true, false, Material.rock, 4.0F, 100.0F, -1.0F, null);
         this.setHarvestLvl("pickaxe", 2);
      }
   }

   public static class Tutridium extends BlockOreBase {
      public Tutridium() {
         super(true, false, Material.rock, 3.0F, 5.0F, -1.0F, null);
         this.setItemDrop(t -> ModItems.tutridiumGem);
         this.setHarvestLvl("pickaxe", 2);
         this.setXpDrop(3, 7);
      }
   }

   public static class Tutrite extends BlockOreBase {
      public Tutrite() {
         super(true, false, Material.rock, 5.0F, 20.0F, -1.0F, null);
         this.setItemDrop(t -> ModItems.rawTutrite);
         this.setHarvestLvl("pickaxe", 3);
         this.setXpDrop(1, 3);
      }
   }
}

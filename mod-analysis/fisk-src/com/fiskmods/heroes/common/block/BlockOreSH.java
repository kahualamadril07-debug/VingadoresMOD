package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.item.ModItems;

public abstract class BlockOreSH {
   public BlockOreSH() {
   }

   public static class DwarfStar extends BlockOreBase {
      public DwarfStar() {
         super(true, true);
         this.setItemDrop(t -> ModItems.rawDwarfStar);
         this.setHarvestLvl("pickaxe", 3);
         this.func_149711_c(15.0F);
         this.func_149752_b(3000.0F);
         this.setQuantityDropped(r -> r.nextInt(3) == 0 ? 2 : 1);
         this.setXpDrop(3, 7);
      }
   }

   public static class Eternium extends BlockOreBase {
      public Eternium() {
         super(true, false);
         this.setHarvestLvl("pickaxe", 3);
         this.func_149711_c(5.0F);
         this.func_149752_b(3000.0F);
      }
   }

   public static class Iron extends BlockOreBase {
      public Iron() {
         super(true, false);
         this.setHarvestLvl("pickaxe", 1);
         this.func_149711_c(3.0F);
         this.func_149752_b(5.0F);
      }
   }

   public static class Olivine extends BlockOreBase {
      public Olivine() {
         super(true, true);
         this.setItemDrop(t -> ModItems.olivineDust);
         this.setHarvestLvl("pickaxe", 1);
         this.func_149711_c(2.0F);
         this.func_149752_b(5.0F);
         this.setQuantityDropped(r -> 2 + r.nextInt(2));
         this.setXpDrop(0, 2);
      }
   }

   public static class Titanium extends BlockOreBase {
      public Titanium() {
         super(true, false);
         this.setHarvestLvl("pickaxe", 2);
         this.func_149711_c(4.0F);
         this.func_149752_b(100.0F);
      }
   }

   public static class Tutridium extends BlockOreBase {
      public Tutridium() {
         super(true, false);
         this.setItemDrop(t -> ModItems.tutridiumGem);
         this.setHarvestLvl("pickaxe", 2);
         this.func_149711_c(3.0F);
         this.func_149752_b(5.0F);
         this.setXpDrop(3, 7);
      }
   }

   public static class Tutrite extends BlockOreBase {
      public Tutrite() {
         super(true, false);
         this.setItemDrop(t -> ModItems.rawTutrite);
         this.setHarvestLvl("pickaxe", 3);
         this.func_149711_c(5.0F);
         this.func_149752_b(20.0F);
         this.setXpDrop(1, 3);
      }
   }
}

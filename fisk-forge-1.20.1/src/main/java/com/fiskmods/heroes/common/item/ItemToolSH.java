package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;

public abstract class ItemToolSH {
   public ItemToolSH() {
   }

   public static class Pickaxe extends PickaxeItem {
      public Pickaxe(Tier material) {
         super(material);
      }
   }

   public static class Shovel extends ShovelItem {
      public Shovel(Tier material) {
         super(material);
      }
   }
}

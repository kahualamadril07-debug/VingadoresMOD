package com.fiskmods.heroes.common.item;

import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.Item.ToolMaterial;

public abstract class ItemToolSH {
   public ItemToolSH() {
   }

   public static class Pickaxe extends ItemPickaxe {
      public Pickaxe(ToolMaterial material) {
         super(material);
      }
   }

   public static class Shovel extends ItemSpade {
      public Shovel(ToolMaterial material) {
         super(material);
      }
   }
}

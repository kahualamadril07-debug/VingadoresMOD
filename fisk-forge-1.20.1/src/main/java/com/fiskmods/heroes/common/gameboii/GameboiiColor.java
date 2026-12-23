package com.fiskmods.heroes.common.gameboii;

import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;

public enum GameboiiColor {
   BLACK,
   BLUE,
   GREEN,
   ORANGE,
   PURPLE,
   RED,
   WHITE,
   YELLOW;

   GameboiiColor() {
   }

   public static GameboiiColor get(int damage) {
      return values()[Mth.clamp_int(damage, 0, values().length - 1)];
   }

   public static GameboiiColor get(ItemStack stack) {
      return get(stack.getMetadata());
   }
}

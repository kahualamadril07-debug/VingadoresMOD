package com.fiskmods.heroes.common.gameboii;

import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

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
      return values()[MathHelper.func_76125_a(damage, 0, values().length - 1)];
   }

   public static GameboiiColor get(ItemStack stack) {
      return get(stack.func_77960_j());
   }
}

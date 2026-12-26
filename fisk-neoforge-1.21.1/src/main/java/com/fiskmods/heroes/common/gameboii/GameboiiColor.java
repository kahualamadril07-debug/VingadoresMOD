// Port fiel do original 1.7.10 (Fase 5f) - cores do gameboii.
package com.fiskmods.heroes.common.gameboii;

import com.fiskmods.heroes.util.SaveHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de GameboiiColor (1.7.10).
 *
 * <p>NOTA (1.21.1): sem metadata de item — o dano original (0-7) vira o
 * inteiro "GameboiiColor" na tag do stack via SaveHelper (persistencia
 * real do SaveHelper na Fase 7; ate la a cor padrao e BLACK).
 */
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
      return values()[Mth.clamp(damage, 0, values().length - 1)];
   }

   public static GameboiiColor get(ItemStack stack) {
      if (stack == null) {
         return BLACK;
      }

      net.minecraft.nbt.CompoundTag tag = SaveHelper.getTagCopy(stack);
      return tag != null && tag.contains("GameboiiColor") ? get(tag.getInt("GameboiiColor")) : BLACK;
   }

   public static void set(ItemStack stack, GameboiiColor color) {
      SaveHelper.getOrCreateTag(stack).putInt("GameboiiColor", color.ordinal());
   }
}

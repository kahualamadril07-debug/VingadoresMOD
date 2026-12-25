package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de IDualItem (1.7.10): itens de mão dupla (arma + offhand).
 * Adaptacao: onEntitySwingOffHand/onSwingEnd viram defaults (assinaturas originais;
 * as implementacoes vivem nas armas duel — sistema de armas na fase 5).
 */
public interface IDualItem {
   default boolean isDual(ItemStack stack) {
      return true;
   }

   default boolean canSwingOffHand(Player player, ItemStack stack) {
      return true;
   }

   default boolean onEntitySwingOffHand(Player player, ItemStack stack) {
      return false;
   }

   default boolean onSwingEnd(Player player, ItemStack stack, boolean mainHand) {
      return false;
   }

   static boolean test(ItemStack stack) {
      return stack != null && stack.getItem() instanceof IDualItem dual && dual.isDual(stack);
   }
}

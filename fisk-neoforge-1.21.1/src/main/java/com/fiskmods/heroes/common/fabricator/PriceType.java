package com.fiskmods.heroes.common.fabricator;

import com.fiskmods.heroes.common.item.ModItems;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Port fiel de PriceType (1.7.10): preços dos nós do fabricador — lógica original integral. */
public enum PriceType {
   IRID_GOLD(t -> getItems(t, ModItems.iridescentGold), (t, u) -> consumeItems(t, u, ModItems.iridescentGold)),
   TUTRIDIUM(t -> getItems(t, ModItems.tutridiumGem), (t, u) -> consumeItems(t, u, ModItems.tutridiumGem)),
   XP_LEVELS(t -> t.getAbilities().instabuild ? Integer.MAX_VALUE : t.experienceLevel, PriceType::consumeLevels);

   private final Function<Player, Integer> getter;
   private final BiConsumer<Player, Integer> consumer;

   PriceType(Function<Player, Integer> getter, BiConsumer<Player, Integer> consumer) {
      this.getter = getter;
      this.consumer = consumer;
   }

   public int get(Player player) {
      return this.getter.apply(player);
   }

   public void consume(Player player, int amount) {
      this.consumer.accept(player, amount);
   }

   private static int getItems(Player player, Item item) {
      return player.getInventory().items.stream().filter(t -> t != null && !t.isEmpty() && t.getItem() == item).mapToInt(ItemStack::getCount).sum();
   }

   private static void consumeItems(Player player, int amount, Item item) {
      if (!player.level().isClientSide()) {
         for (int i = 0; i < player.getInventory().items.size() && amount > 0; i++) {
            ItemStack stack = player.getInventory().items.get(i);
            if (stack != null && !stack.isEmpty() && stack.getItem() == item) {
               int j = Math.min(amount, stack.getCount());
               amount -= j;
               stack.shrink(j);
               if (stack.isEmpty()) {
                  player.getInventory().items.set(i, ItemStack.EMPTY);
               }
            }
         }

         player.getInventory().setChanged();
      }
   }

   private static void consumeLevels(Player player, int amount) {
      if (!player.getAbilities().instabuild && !player.level().isClientSide()) {
         player.giveExperienceLevels(-amount);
      }
   }
}

package com.fiskmods.heroes.common.fabricator;

import com.fiskmods.heroes.common.item.ModItems;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public enum PriceType {
   IRID_GOLD(t -> getItems(t, ModItems.iridescentGold), (t, u) -> consumeItems(t, u, ModItems.iridescentGold)),
   TUTRIDIUM(t -> getItems(t, ModItems.tutridiumGem), (t, u) -> consumeItems(t, u, ModItems.tutridiumGem)),
   XP_LEVELS(t -> t.getAbilities.instabuild ? Integer.MAX_VALUE : t.experienceLevel, PriceType::consumeLevels);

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
      return Stream.of(player.getInventory().mainInventory).filter(t -> t != null && t.getItem() == item).mapToInt(t -> t.stackSize).sum();
   }

   private static void consumeItems(Player player, int amount, Item item) {
      if (!player.level.isClientSide) {
         for (int i = 0; i < player.getInventory().mainInventory.length && amount > 0; i++) {
            ItemStack stack = player.getInventory().mainInventory[i];
            if (stack != null && stack.getItem() == item) {
               int j = Math.min(amount, stack.stackSize);
               amount -= j;
               if ((stack.stackSize -= j) <= 0) {
                  player.getInventory().mainInventory[i] = null;
               }
            }
         }

         player.getInventory().markDirty();
      }
   }

   private static void consumeLevels(Player player, int amount) {
      if (!player.getAbilities.instabuild && !player.level.isClientSide) {
         player.addExperienceLevel(-amount);
      }
   }
}

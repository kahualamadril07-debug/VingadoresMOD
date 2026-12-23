package com.fiskmods.heroes.common.fabricator;

import com.fiskmods.heroes.common.item.ModItems;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public enum PriceType {
   IRID_GOLD(t -> getItems(t, ModItems.iridescentGold), (t, u) -> consumeItems(t, u, ModItems.iridescentGold)),
   TUTRIDIUM(t -> getItems(t, ModItems.tutridiumGem), (t, u) -> consumeItems(t, u, ModItems.tutridiumGem)),
   XP_LEVELS(t -> t.field_71075_bZ.field_75098_d ? Integer.MAX_VALUE : t.field_71068_ca, PriceType::consumeLevels);

   private final Function<EntityPlayer, Integer> getter;
   private final BiConsumer<EntityPlayer, Integer> consumer;

   PriceType(Function<EntityPlayer, Integer> getter, BiConsumer<EntityPlayer, Integer> consumer) {
      this.getter = getter;
      this.consumer = consumer;
   }

   public int get(EntityPlayer player) {
      return this.getter.apply(player);
   }

   public void consume(EntityPlayer player, int amount) {
      this.consumer.accept(player, amount);
   }

   private static int getItems(EntityPlayer player, Item item) {
      return Stream.of(player.field_71071_by.field_70462_a).filter(t -> t != null && t.func_77973_b() == item).mapToInt(t -> t.field_77994_a).sum();
   }

   private static void consumeItems(EntityPlayer player, int amount, Item item) {
      if (!player.field_70170_p.field_72995_K) {
         for (int i = 0; i < player.field_71071_by.field_70462_a.length && amount > 0; i++) {
            ItemStack stack = player.field_71071_by.field_70462_a[i];
            if (stack != null && stack.func_77973_b() == item) {
               int j = Math.min(amount, stack.field_77994_a);
               amount -= j;
               if ((stack.field_77994_a -= j) <= 0) {
                  player.field_71071_by.field_70462_a[i] = null;
               }
            }
         }

         player.field_71071_by.func_70296_d();
      }
   }

   private static void consumeLevels(EntityPlayer player, int amount) {
      if (!player.field_71075_bZ.field_75098_d && !player.field_70170_p.field_72995_K) {
         player.func_82242_a(-amount);
      }
   }
}

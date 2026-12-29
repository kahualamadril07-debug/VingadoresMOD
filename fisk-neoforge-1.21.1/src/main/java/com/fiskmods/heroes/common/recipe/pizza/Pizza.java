package com.fiskmods.heroes.common.recipe.pizza;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel de Pizza (1.7.10): pizza (ingredientes/sabores/efeitos) — lógica original integral; NBT fiel. */
public class Pizza {
   public final Set<PizzaIngredient> ingredients = new LinkedHashSet<>();
   public final ItemStack[] stacks;
   public final int flavor;
   public final int amplifiers;

   public Pizza(ItemStack... stacks) {
      this.stacks = stacks;
      int flavor = 0;
      int amplifiers = 0;

      for (ItemStack stack : stacks) {
         PizzaIngredient ingredient;
         if (stack != null && !stack.isEmpty() && (ingredient = PizzaRecipes.INSTANCE.get(stack)) != null) {
            flavor &= ~ingredient.mask;
            flavor |= ingredient.flavor;
            amplifiers |= ingredient.amplifier;
            this.ingredients.add(ingredient);
         }
      }

      this.flavor = flavor;
      this.amplifiers = amplifiers;
   }

   public void applyEffects(Player player) {
      Nutrition nutrition = new Nutrition(3, 0.4F);

      for (PizzaIngredient ingredient : this.ingredients) {
         ingredient.applyEffects(player, nutrition, this.flavor, this.amplifiers);
      }

      nutrition.apply(player);
   }

   public void addInformation(List<Component> list) {
      List[] lists = new List[]{new ArrayList<>(), new ArrayList<>()};

      for (PizzaIngredient ingred : this.ingredients) {
         for (Entry<PizzaEffect, Integer> e : ingred.effects.entrySet()) {
            if ((this.flavor & e.getValue()) == e.getValue()) {
               int amplified = (this.amplifiers & e.getValue()) > 0 ? 1 : 0;
               String s = e.getKey().getDescription(amplified);
               if (s != null && !s.isEmpty()) {
                  lists[e.getKey().isNegative() ? 1 : 0].add(s);
               }
            }
         }
      }
      for (int i = 0; i < lists.length; i++) {
         lists[i].sort(Comparator.naturalOrder());

         for (Object line : lists[i]) {
            list.add(Component.literal((String)line));
         }
      }
   }

   // fiel: NBT da pizza (ingredientes por nome de item — estrutura original;SaveHelper.saveItemStack p/ stacks)
   public void writeToNBT(CompoundTag nbt) {
      ListTag list = new ListTag();

      for (ItemStack stack : this.stacks) {
         if (stack != null && !stack.isEmpty()) {
            list.add(com.fiskmods.heroes.util.SaveHelper.saveItemStack(stack));
         }
      }

      nbt.put("Ingredients", list);
   }

   public static Pizza readFromNBT(CompoundTag nbt) {
      ListTag list = nbt.getList("Ingredients", 10);
      ItemStack[] stacks = new ItemStack[list.size()];

      for (int i = 0; i < list.size(); i++) {
         stacks[i] = com.fiskmods.heroes.util.SaveHelper.loadItemStack(list.getCompound(i));
      }

      return new Pizza(stacks);
   }
}

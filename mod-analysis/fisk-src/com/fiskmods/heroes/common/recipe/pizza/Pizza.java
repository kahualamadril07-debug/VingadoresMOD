package com.fiskmods.heroes.common.recipe.pizza;

import com.google.common.collect.Iterables;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.StringUtils;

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
         if (stack != null && (ingredient = PizzaRecipes.INSTANCE.get(stack)) != null) {
            flavor &= ~ingredient.mask;
            flavor |= ingredient.flavor;
            amplifiers |= ingredient.amplifier;
            this.ingredients.add(ingredient);
         }
      }

      this.flavor = flavor;
      this.amplifiers = amplifiers;
   }

   public void applyEffects(EntityPlayer player) {
      Nutrition nutrition = new Nutrition(3, 0.4F);

      for (PizzaIngredient ingredient : this.ingredients) {
         ingredient.applyEffects(player, nutrition, this.flavor, this.amplifiers);
      }

      nutrition.apply(player);
   }

   public void addInformation(List<String> list) {
      List[] lists = new List[]{new ArrayList(), new ArrayList()};

      for (PizzaIngredient ingred : this.ingredients) {
         for (Entry<PizzaEffect, Integer> e : ingred.effects.entrySet()) {
            if ((this.flavor & e.getValue()) == e.getValue()) {
               int amplified = (this.amplifiers & e.getValue()) > 0 ? 1 : 0;
               String s = e.getKey().getDescription(amplified);
               if (!StringUtils.func_151246_b(s)) {
                  lists[e.getKey().isNegative() ? 1 : 0].add(s);
               }
            }
         }
      }

      for (int i = 0; i < lists.length; i++) {
         lists[i].sort(Comparator.naturalOrder());
         list.addAll(lists[i]);
      }
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      NBTTagList list = nbt.func_150295_c("Ingredients", 10);

      for (int i = 0; i < this.stacks.length; i++) {
         list.func_74742_a(this.stacks[i].func_77955_b(new NBTTagCompound()));
      }

      nbt.func_74782_a("Ingredients", list);
      return nbt;
   }

   public static Pizza readFromNBT(NBTTagCompound nbt) {
      if (nbt.func_150297_b("Ingredients", 9)) {
         NBTTagList list = nbt.func_150295_c("Ingredients", 10);
         List<ItemStack> stacks = new ArrayList<>();

         for (int i = 0; i < list.func_74745_c(); i++) {
            ItemStack stack = ItemStack.func_77949_a(list.func_150305_b(i));
            if (stack != null) {
               stacks.add(stack);
            }
         }

         return new Pizza(stacks.toArray(new ItemStack[0]));
      } else {
         return null;
      }
   }

   public static Pizza generate(Random rand, int toppings) {
      List<ItemStack> ingredients = new ArrayList<>();
      Set<ItemStack> set = PizzaRecipes.INSTANCE.getIngredients().keySet();

      for (int i = 0; i <= toppings; i++) {
         ItemStack stack = (ItemStack)Iterables.get(set, rand.nextInt(set.size()));
         if (stack.func_77960_j() == 32767) {
            stack = new ItemStack(stack.func_77973_b());
         }

         ingredients.add(stack);
      }

      return new Pizza(ingredients.toArray(new ItemStack[0]));
   }
}

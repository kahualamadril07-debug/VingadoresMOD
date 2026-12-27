package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/** Port fiel de RecipesChokutoKatana (1.7.10): converter katana <-> chokuto preservando contagem e NBT — lógica original integral. */
public class RecipesChokutoKatana extends SHRecipe {
   public RecipesChokutoKatana() {
   }

   @Override
   public boolean matches(CraftingContainer inventory, Level world) {
      Item type = null;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (type != null || stack.getItem() != ModItems.katana && stack.getItem() != ModItems.chokuto) {
               return false;
            }

            type = stack.getItem();
         }
      }

      return type != null;
   }

   @Override
   public ItemStack craft(CraftingContainer inventory) {
      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            ItemStack result = new ItemStack(stack.getItem() == ModItems.katana ? ModItems.chokuto : ModItems.katana, stack.getCount());
            if (stack.has(DataComponents.CUSTOM_DATA)) {
               result.set(DataComponents.CUSTOM_DATA, CustomData.of(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()));
            }

            return result;
         }
      }

      return null;
   }

   @Override
   public int getSize() {
      return 10;
   }

   @Override
   public ItemStack getResult() {
      return new ItemStack(ModItems.chokuto);
   }
}

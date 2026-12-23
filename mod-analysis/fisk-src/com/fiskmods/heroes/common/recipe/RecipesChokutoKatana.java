package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class RecipesChokutoKatana implements IRecipe {
   public RecipesChokutoKatana() {
   }

   public boolean func_77569_a(InventoryCrafting inventory, World world) {
      Item type = null;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (type != null || stack.func_77973_b() != ModItems.katana && stack.func_77973_b() != ModItems.chokuto) {
               return false;
            }

            type = stack.func_77973_b();
         }
      }

      return type != null;
   }

   public ItemStack func_77572_b(InventoryCrafting inventory) {
      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            ItemStack result = new ItemStack(
               stack.func_77973_b() == ModItems.katana ? ModItems.chokuto : ModItems.katana, stack.field_77994_a, stack.func_77960_j()
            );
            if (stack.func_77942_o()) {
               result.func_77982_d((NBTTagCompound)stack.func_77978_p().func_74737_b());
            }

            return result;
         }
      }

      return null;
   }

   public int func_77570_a() {
      return 10;
   }

   public ItemStack func_77571_b() {
      return new ItemStack(ModItems.chokuto);
   }
}

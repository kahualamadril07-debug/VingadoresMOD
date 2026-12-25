package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ItemTachyonDevice;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Port fiel de RecipesTachyonRecharge (1.7.10): recarga do dispositivo táquyon — lógica original integral. */
public class RecipesTachyonRecharge extends SHRecipe {
   public RecipesTachyonRecharge() {
   }

   @Override
   public boolean matches(CraftingContainer inventory, Level world) {
      int battery = 0;
      int tachyon = 0;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (stack.getItem() == ModBlocks.unstableQuantumMatter.asItem()) {
               tachyon++;
            } else {
               if (!ItemTachyonDevice.isBattery(stack)) {
                  return false;
               }

               battery++;
            }
         }
      }

      return battery == 1 && tachyon > 0;
   }

   @Override
   public ItemStack craft(CraftingContainer inventory) {
      ItemStack battery = null;
      int tachyon = 0;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (ItemTachyonDevice.isBattery(stack)) {
               battery = stack.copy();
               battery.setCount(1);
            } else if (stack.getItem() == ModBlocks.unstableQuantumMatter.asItem()) {
               tachyon++;
            }
         }
      }

      if (battery != null) {
         ItemTachyonDevice.setCharge(battery, ItemTachyonDevice.getCharge(battery) + tachyon * 20);
         return battery;
      } else {
         return null;
      }
   }

   @Override
   public int getSize() {
      return 10;
   }

   @Override
   public ItemStack getResult() {
      return new ItemStack(ModItems.tachyonDevice);
   }
}

package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ItemCactusJournal;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public class RecipesCactusJournal implements IRecipe {
   public RecipesCactusJournal() {
   }

   public boolean func_77569_a(InventoryCrafting inventory, World world) {
      ItemStack journal = null;
      ItemStack entry = null;
      int slots = 0;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (stack.func_77973_b() == ModItems.cactusJournal) {
               journal = stack;
            } else if (stack.func_77973_b() == ModItems.journalEntry) {
               entry = stack;
            }

            slots++;
         }
      }

      return slots == 2 && journal != null && entry != null && !ItemCactusJournal.hasEntry(journal, entry.func_77960_j());
   }

   public ItemStack func_77572_b(InventoryCrafting inventory) {
      ItemStack journal = null;
      ItemStack entry = null;

      for (int i = 0; i < inventory.func_70302_i_(); i++) {
         ItemStack stack = inventory.func_70301_a(i);
         if (stack != null) {
            if (stack.func_77973_b() == ModItems.cactusJournal) {
               journal = stack;
            } else {
               entry = stack;
            }
         }
      }

      if (journal != null && entry != null) {
         byte[] entries = ItemCactusJournal.getEntries(journal);
         byte[] data = new byte[entries.length + 1];
         System.arraycopy(entries, 0, data, 0, entries.length);
         data[entries.length] = (byte)entry.func_77960_j();
         return ItemCactusJournal.setEntries(journal.func_77946_l(), data);
      } else {
         return null;
      }
   }

   public int func_77570_a() {
      return 10;
   }

   public ItemStack func_77571_b() {
      return new ItemStack(ModItems.cactusJournal);
   }
}

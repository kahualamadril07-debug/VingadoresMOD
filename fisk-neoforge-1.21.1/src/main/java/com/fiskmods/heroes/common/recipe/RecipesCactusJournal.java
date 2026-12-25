package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.common.item.ItemCactusJournal;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Port fiel de RecipesCactusJournal (1.7.10): entrada no diário de cacto — lógica original integral. */
public class RecipesCactusJournal extends SHRecipe {
   public RecipesCactusJournal() {
   }

   @Override
   public boolean matches(CraftingContainer inventory, Level world) {
      ItemStack journal = null;
      ItemStack entry = null;
      int slots = 0;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (stack.getItem() == ModItems.cactusJournal) {
               journal = stack;
            } else if (stack.getItem() == ModItems.journalEntry) {
               entry = stack;
            }

            slots++;
         }
      }

      return slots == 2 && journal != null && entry != null && !ItemCactusJournal.hasEntry(journal, entry.getDamageValue());
   }

   @Override
   public ItemStack craft(CraftingContainer inventory) {
      ItemStack journal = null;
      ItemStack entry = null;

      for (int i = 0; i < slots(inventory); i++) {
         ItemStack stack = get(inventory, i);
         if (stack != null) {
            if (stack.getItem() == ModItems.cactusJournal) {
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
         data[entries.length] = (byte)entry.getDamageValue();
         return ItemCactusJournal.setEntries(journal.copy(), data);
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
      return new ItemStack(ModItems.cactusJournal);
   }
}

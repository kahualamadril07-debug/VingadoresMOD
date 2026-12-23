package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.client.gui.book.CactusParser;
import com.fiskmods.heroes.common.book.Book;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemCactusJournal extends ItemMetahumanLog {
   public static final String TAG_ENTRIES = "Entries";

   public ItemCactusJournal() {
   }

   @Override
   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      player.openGui("fiskheroes", 4, world, 2, 0, 0);
      return stack;
   }

   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean flag) {
      byte[] entries = getEntries(stack);
      if (entries.length > 0) {
         List<Byte> list1 = new ArrayList<>();

         for (byte entrie : entries) {
            list1.add(entrie);
         }

         list1.sort(Comparator.naturalOrder());
         if (list1.size() > 5) {
            StringBuilder s = new StringBuilder();

            for (Byte b : list1) {
               s.append(b).append(", ");
            }

            list.add(s.substring(0, s.length() - 2));
         } else {
            for (Byte b : list1) {
               list.add(StatCollector.func_74837_a(ModItems.journalEntry.func_77658_a() + ".desc", new Object[]{b & 255}));
            }
         }
      }
   }

   public static Book getBook(ItemStack stack) {
      return new Book("fiskheroes", "cactus_journal", new CactusParser(stack));
   }

   public static ItemStack setEntries(ItemStack stack, byte[] entries) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      stack.func_77978_p().func_74773_a("Entries", entries);
      return stack;
   }

   public static byte[] getEntries(ItemStack stack) {
      return stack.func_77942_o() ? stack.func_77978_p().func_74770_j("Entries") : new byte[0];
   }

   public static boolean hasEntry(ItemStack stack, int entry) {
      byte[] entries = getEntries(stack);

      for (byte entrie : entries) {
         if ((entrie & 255) == entry) {
            return true;
         }
      }

      return false;
   }
}

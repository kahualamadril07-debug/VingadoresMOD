package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.client.gui.book.CactusParser;
import com.fiskmods.heroes.common.book.Book;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.level.Level;

public class ItemCactusJournal extends ItemMetahumanLog {
   public static final String TAG_ENTRIES = "Entries";

   public ItemCactusJournal() {
   }

   @Override
   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      player.openGui("fiskheroes", 4, world, 2, 0, 0);
      return stack;
   }

   public void addInformation(ItemStack stack, Player player, List list, boolean flag) {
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
               list.add(Language.translateToLocalFormatted(ModItems.journalEntry.getUnlocalizedName() + ".desc", new Object[]{b & 255}));
            }
         }
      }
   }

   public static Book getBook(ItemStack stack) {
      return new Book("fiskheroes", "cactus_journal", new CactusParser(stack));
   }

   public static ItemStack setEntries(ItemStack stack, byte[] entries) {
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      stack.getTagCompound().setByteArray("Entries", entries);
      return stack;
   }

   public static byte[] getEntries(ItemStack stack) {
      return stack.hasTagCompound() ? stack.getTagCompound().getByteArray("Entries") : new byte[0];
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

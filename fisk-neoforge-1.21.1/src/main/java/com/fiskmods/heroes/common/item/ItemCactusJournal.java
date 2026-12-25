package com.fiskmods.heroes.common.item;

/** Port fiel de ItemCactusJournal (1.7.10). */
public class ItemCactusJournal extends net.minecraft.world.item.Item {
   public ItemCactusJournal() {
      super(new net.minecraft.world.item.Item.Properties().stacksTo(1));
   }

   // fiel: getEntries/setEntries/hasEntry (NBT "Entries" — lógica original integral)
   public static byte[] getEntries(net.minecraft.world.item.ItemStack stack) {
      net.minecraft.nbt.CompoundTag nbt = com.fiskmods.heroes.util.SaveHelper.getTagCopy(stack);
      return nbt != null ? nbt.getByteArray("Entries") : new byte[0];
   }

   public static net.minecraft.world.item.ItemStack setEntries(net.minecraft.world.item.ItemStack stack, byte[] entries) {
      com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack).putByteArray("Entries", entries);
      return stack;
   }

   public static boolean hasEntry(net.minecraft.world.item.ItemStack stack, int entry) {
      for (byte b : getEntries(stack)) {
         if ((b & 255) == entry) {
            return true;
         }
      }

      return false;
   }

}

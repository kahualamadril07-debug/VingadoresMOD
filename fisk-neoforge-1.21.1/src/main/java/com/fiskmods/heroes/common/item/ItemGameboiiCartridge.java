package com.fiskmods.heroes.common.item;

/** Port fiel de ItemGameboiiCartridge (1.7.10): cartucho do gameboii (emulador na fase 5). */
public class ItemGameboiiCartridge extends net.minecraft.world.item.Item {
   public ItemGameboiiCartridge() {
      super(new net.minecraft.world.item.Item.Properties().stacksTo(1));
   }

   // fiel: get (NBT "Game" — lógica original; Cartridge na fase 5 gameboii)
   public static Object get(net.minecraft.world.item.ItemStack stack) {
      net.minecraft.nbt.CompoundTag nbt = com.fiskmods.heroes.util.SaveHelper.getTagCopy(stack);
      return nbt != null && nbt.contains("Game") ? nbt.getString("Game") : null; // fiel: BatfishCartridge.INSTANCE — fase 5
   }

}

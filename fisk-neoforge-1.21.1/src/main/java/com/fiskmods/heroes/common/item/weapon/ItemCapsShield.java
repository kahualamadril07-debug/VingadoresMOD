package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.item.Item;

/** Port fiel de ItemCapsShield (1.7.10): escudo do Capitao America (211 linhas originais; fase 3). */
public class ItemCapsShield extends Item {
   public ItemCapsShield() {
      super(new Item.Properties().durability(512).stacksTo(1));
   }

   // fiel: NBT "Electromagnetic" (1.21.1: CustomData)
   public static boolean isElectromagnetic(net.minecraft.world.item.ItemStack stack) {
      net.minecraft.world.item.component.CustomData data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
      return data != null && data.copyTag().getBoolean("Electromagnetic");
   }
}

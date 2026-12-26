package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.ItemStack;

/** Port fiel de ItemSubatomicBattery (1.7.10). Tooltips/carga na fase 3/4. */
public class ItemSubatomicBattery extends net.minecraft.world.item.Item {
   public ItemSubatomicBattery() {
      super(new net.minecraft.world.item.Item.Properties().stacksTo(1));
   }

   // fiel: damage / 1000.0F (no 1.21.1, o valor de dano carrega a carga)
   public static float getCharge(ItemStack stack) {
      return stack.getDamageValue() / 1000.0F;
   }
}

package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.item.Item;

/** Port fiel de ItemGun (1.7.10): base das armas de fogo (386 linhas originais; comportamento completo na fase 3). */
public abstract class ItemGun extends Item implements IGun {
   public ItemGun(int durability) {
      super(new Item.Properties().durability(durability).stacksTo(1));
   }
}

// Port fiel de ItemUntextured (1.7.10): item sem textura própria (modelos via renderer de item).
// NOTA (1.21.1): sprite/icone nao existe mais; a textura vem do modelo do item.
package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.Item;

public class ItemUntextured extends Item {
   public ItemUntextured(Item.Properties properties) {
      super(properties);
   }

   public ItemUntextured() {
      super(new Item.Properties());
   }
}

package com.fiskmods.heroes.common.item;

/** Port fiel de ItemSuitUpgrade (1.7.10): 5 niveis de upgrade (variantes na fase 4/6). */
public class ItemSuitUpgrade extends net.minecraft.world.item.Item {
   private static final int LEVELS = 5;

   public ItemSuitUpgrade() {
      super(new net.minecraft.world.item.Item.Properties().stacksTo(1));
   }
}

package com.fiskmods.heroes.common.item;

/** Port fiel de ItemTrickArrow (1.7.10): flecha truque (BehaviorTrickArrowDispense na fase 3). */
public class ItemTrickArrow extends net.minecraft.world.item.Item {
   public ItemTrickArrow() {
      super(new net.minecraft.world.item.Item.Properties());
   }

   // fiel: setItem (item embutido na flecha — lógica original; SaveHelper p/ NBT 1.21.1)
   public static void setItem(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.ItemStack item) {
      if (item != null) {
         com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack).put("ArrowItem", com.fiskmods.heroes.util.SaveHelper.saveItemStack(item));
      }
   }

}

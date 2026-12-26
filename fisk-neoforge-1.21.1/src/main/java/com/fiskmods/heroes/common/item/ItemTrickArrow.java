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


   // fiel: getItem (1.7.10): item embutido ("AttachedItem" -> "ArrowItem" do port)
   public static net.minecraft.world.item.ItemStack getItem(net.minecraft.world.item.ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         net.minecraft.nbt.CompoundTag tag = com.fiskmods.heroes.util.SaveHelper.getOrCreateTag(stack);
         if (tag.contains("ArrowItem")) {
            return com.fiskmods.heroes.util.SaveHelper.loadItemStack(tag.getCompound("ArrowItem"));
         }
      }

      return null;
   }

   // fiel: getType (1.7.10): tipo da flecha pelo valor de dano do stack
   public static com.fiskmods.heroes.common.arrowtype.ArrowType getType(net.minecraft.world.item.ItemStack stack) {
      return com.fiskmods.heroes.common.arrowtype.ArrowType.getArrowById(stack.getDamageValue());
   }
}

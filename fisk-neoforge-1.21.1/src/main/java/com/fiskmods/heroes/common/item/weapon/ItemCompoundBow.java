package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Port fiel de ItemCompoundBow (1.7.10): arco composto (184 linhas originais; fase 3). NOTA: comportamento integral pendente — apenas setBroken/isBroken (usados por SHRecipes) portados ate aqui. */
public class ItemCompoundBow extends Item {
   public ItemCompoundBow() {
      super(new Item.Properties().durability(384).stacksTo(1));
   }

   // fiel: setBroken original (tag NBT "Broken" — CUSTOM_DATA no 1.21.1)
   public static ItemStack setBroken(ItemStack stack, boolean broken) {
      CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      tag.putBoolean("Broken", broken);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      return stack;
   }

   // fiel: isBroken original
   public static boolean isBroken(ItemStack stack) {
      return stack.has(DataComponents.CUSTOM_DATA)
         && stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getBoolean("Broken");
   }
}

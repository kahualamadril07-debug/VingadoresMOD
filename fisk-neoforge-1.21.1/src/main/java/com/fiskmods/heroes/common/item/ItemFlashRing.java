package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.util.SaveHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de ItemFlashRing (1.7.10): anel do Flash — traje miniaturizado dentro do anel.
 * Adaptacoes 1.21.1: NBT do item via CustomData (DataComponents); ItemStack save/load via SaveHelper.
 */
public class ItemFlashRing extends net.minecraft.world.item.Item {
   public static final String TAG_SUIT = "Suit";

   public ItemFlashRing() {
      super(new net.minecraft.world.item.Item.Properties().stacksTo(1));
   }

   // fiel: guarda as 4 pecas de armadura no item ("Items" — lista NBT com Slot)
   public static void setContainedArmor(ItemStack stack, ItemStack... stacks) {
      ListTag list = new ListTag();

      for (int i = 0; i < stacks.length; i++) {
         if (stacks[i] != null && !stacks[i].isEmpty()) {
            CompoundTag tag = SaveHelper.saveItemStack(stacks[i]);
            tag.putByte("Slot", (byte)i);
            list.add(tag);
         }
      }

      net.minecraft.world.item.component.CustomData customData = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY);
      CompoundTag root = customData.copyTag();
      root.put("Items", list);
      stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(root));
   }

   // fiel: heroi contido no anel (Items sem Dispensed, ou tag Suit)
   public static com.fiskmods.heroes.common.hero.HeroIteration getContainedHero(ItemStack stack) {
      net.minecraft.world.item.component.CustomData customData = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY);
      CompoundTag root = customData.copyTag();
      if (root.contains("Items", 9) && !root.getBoolean("Dispensed")) {
         return com.fiskmods.heroes.common.hero.HeroTracker.getHeroIterFromArmor(com.fiskmods.heroes.util.FiskServerUtils.nonNull(getArmorFromNBT(stack)));
      }

      if (root.contains("Suit", 8)) {
         return com.fiskmods.heroes.common.hero.HeroIteration.lookup(root.getString("Suit"));
      }

      return null;
   }

   // fiel: le as 4 pecas de armadura do item
   public static ItemStack[] getArmorFromNBT(ItemStack stack) {
      net.minecraft.world.item.component.CustomData customData = stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY);
      CompoundTag root = customData.copyTag();
      if (root.contains("Items", 9)) {
         ListTag list = root.getList("Items", 10);
         ItemStack[] stacks = new ItemStack[4];

         for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            byte slot = tag.getByte("Slot");
            if (slot >= 0 && slot < stacks.length) {
               stacks[slot] = SaveHelper.loadItemStack(tag);
            }
         }

         return stacks;
      }

      return null;
   }
}

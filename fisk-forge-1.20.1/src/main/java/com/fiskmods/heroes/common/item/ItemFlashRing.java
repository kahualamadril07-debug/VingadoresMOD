package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.util.SHHelper;
import com.google.common.collect.Iterables;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.level.Level;

public class ItemFlashRing extends ItemUntextured implements IItemListEntry {
   private static final Predicate<Hero> PREDICATE = t -> Iterables.any(t.getEquipmentStacks(), t1 -> t1.getItem() == ModItems.flashRing);
   public static final String TAG_SUIT = "Suit";
   public static final String TAG_ITEMS = "Items";
   public static final String TAG_DISPENSED = "Dispensed";

   public ItemFlashRing() {
      this.setMaxStackSize(1);
      this.setHasSubtypes(true);
   }

   public void addInformation(ItemStack stack, Player player, List list, boolean advanced) {
      HeroIteration iter = getContainedHero(stack);
      if (iter != null) {
         list.add(SHFormatHelper.formatHero(iter));
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      if (stack.hasTagCompound()) {
         if (stack.getTagCompound().hasKey("Suit", 8)) {
            HeroIteration iter = HeroIteration.lookup(stack.getTagCompound().getString("Suit"));
            if (iter != null) {
               setContainedArmor(stack, iter.createArmorStacks());
            }

            stack.getTagCompound().removeTag("Suit");
         }

         if (stack.getTagCompound().getBoolean("Dispensed")) {
            stack.getTagCompound().removeTag("Items");
         }

         if (stack.getTagCompound().hasKey("Dispensed")) {
            stack.getTagCompound().removeTag("Dispensed");
         }
      }

      ItemStack[] equipment = SHHelper.getEquipment(player);
      HeroIteration iter = HeroTracker.getHeroIter(equipment, null);
      boolean dirty = false;
      if (stack.hasTagCompound() && stack.getTagCompound().hasKey("Items", 9)) {
         ItemStack[] armorFromNBT = getArmorFromNBT(stack);
         if (iter != null && PREDICATE.test(iter.hero)) {
            setContainedArmor(stack, equipment);
            if (armorFromNBT != null) {
               for (int i = 0; i < 4; i++) {
                  player.setCurrentItemOrArmor(4 - i, armorFromNBT[i]);
               }

               dirty = true;
            }
         } else {
            if (armorFromNBT != null) {
               for (int i = 0; i < 4; i++) {
                  this.swapArmor(player, armorFromNBT[i], 3 - i);
               }

               dirty = true;
            }

            stack.getTagCompound().removeTag("Items");
         }
      } else if (iter != null && PREDICATE.test(iter.hero)) {
         setContainedArmor(stack, equipment);

         for (int i = 1; i <= 4; i++) {
            player.setCurrentItemOrArmor(i, null);
         }

         dirty = true;
      }

      if (stack.hasTagCompound() && stack.getTagCompound().hasNoTags()) {
         stack.setTagCompound(null);
      }

      return stack;
   }

   public void swapArmor(Player player, ItemStack stack, int slot) {
      if (stack != null) {
         ItemStack armor = ItemStack.copyItemStack(player.getCurrentArmor(slot));
         if (armor != null && !player.inventory.addItemStackToInventory(armor)) {
            player.entityDropItem(armor, 0.0F);
         }

         player.setCurrentItemOrArmor(slot + 1, ItemStack.copyItemStack(stack));
      }
   }

   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      list.add(new ItemStack(item));
      Hero.REGISTRY.getValues().stream().filter(PREDICATE.and(t -> !t.isHidden())).sorted().forEach(t -> {
         if (tab == null) {
            t.getIterations().stream().sorted().forEach(t1 -> list.add(create(t1)));
         } else {
            list.add(create(t.getDefault()));
         }
      });
   }

   @Override
   public void getListItems(Item item, CreativeModeTab tab, List list) {
      super.getSubItems(item, tab, list);
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return stack.getUnlocalizedName();
   }

   public static void setContainedArmor(ItemStack stack, ItemStack... stacks) {
      ListTag list = new ListTag();

      for (int i = 0; i < stacks.length; i++) {
         if (stacks[i] != null) {
            CompoundTag tag = new CompoundTag();
            tag.setByte("Slot", (byte)i);
            list.appendTag(stacks[i].writeToNBT(tag));
         }
      }

      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      stack.getTagCompound().setTag("Items", list);
   }

   public static ItemStack[] getArmorFromNBT(ItemStack stack) {
      if (stack.hasTagCompound() && stack.getTagCompound().hasKey("Items")) {
         ListTag list = stack.getTagCompound().getTagList("Items", 10);
         ItemStack[] stacks = new ItemStack[4];

         for (int i = 0; i < list.tagCount(); i++) {
            CompoundTag tag = list.getCompoundTagAt(i);
            byte slot = tag.getByte("Slot");
            if (slot >= 0 && slot < stacks.length) {
               stacks[slot] = ItemStack.loadItemStackFromNBT(tag);
            }
         }

         return stacks;
      } else {
         return null;
      }
   }

   public static HeroIteration getContainedHero(ItemStack stack) {
      if (stack.hasTagCompound()) {
         if (stack.getTagCompound().hasKey("Items", 9) && !stack.getTagCompound().getBoolean("Dispensed")) {
            return HeroTracker.getHeroIterFromArmor(FiskServerUtils.nonNull(getArmorFromNBT(stack)));
         }

         if (stack.getTagCompound().hasKey("Suit", 8)) {
            return HeroIteration.lookup(stack.getTagCompound().getString("Suit"));
         }
      }

      return null;
   }

   public static ItemStack create(Item item, HeroIteration iter) {
      ItemStack stack = new ItemStack(item);
      stack.setTagCompound(new CompoundTag());
      stack.getTagCompound().setString("Suit", iter.toString());
      return stack;
   }

   public static ItemStack create(HeroIteration iter) {
      return create(ModItems.flashRing, iter);
   }
}

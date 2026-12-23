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
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;

public class ItemFlashRing extends ItemUntextured implements IItemListEntry {
   private static final Predicate<Hero> PREDICATE = t -> Iterables.any(t.getEquipmentStacks(), t1 -> t1.func_77973_b() == ModItems.flashRing);
   public static final String TAG_SUIT = "Suit";
   public static final String TAG_ITEMS = "Items";
   public static final String TAG_DISPENSED = "Dispensed";

   public ItemFlashRing() {
      this.func_77625_d(1);
      this.func_77627_a(true);
   }

   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
      HeroIteration iter = getContainedHero(stack);
      if (iter != null) {
         list.add(SHFormatHelper.formatHero(iter));
      }
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      if (stack.func_77942_o()) {
         if (stack.func_77978_p().func_150297_b("Suit", 8)) {
            HeroIteration iter = HeroIteration.lookup(stack.func_77978_p().func_74779_i("Suit"));
            if (iter != null) {
               setContainedArmor(stack, iter.createArmorStacks());
            }

            stack.func_77978_p().func_82580_o("Suit");
         }

         if (stack.func_77978_p().func_74767_n("Dispensed")) {
            stack.func_77978_p().func_82580_o("Items");
         }

         if (stack.func_77978_p().func_74764_b("Dispensed")) {
            stack.func_77978_p().func_82580_o("Dispensed");
         }
      }

      ItemStack[] equipment = SHHelper.getEquipment(player);
      HeroIteration iter = HeroTracker.getHeroIter(equipment, null);
      boolean dirty = false;
      if (stack.func_77942_o() && stack.func_77978_p().func_150297_b("Items", 9)) {
         ItemStack[] armorFromNBT = getArmorFromNBT(stack);
         if (iter != null && PREDICATE.test(iter.hero)) {
            setContainedArmor(stack, equipment);
            if (armorFromNBT != null) {
               for (int i = 0; i < 4; i++) {
                  player.func_70062_b(4 - i, armorFromNBT[i]);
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

            stack.func_77978_p().func_82580_o("Items");
         }
      } else if (iter != null && PREDICATE.test(iter.hero)) {
         setContainedArmor(stack, equipment);

         for (int i = 1; i <= 4; i++) {
            player.func_70062_b(i, null);
         }

         dirty = true;
      }

      if (stack.func_77942_o() && stack.func_77978_p().func_82582_d()) {
         stack.func_77982_d(null);
      }

      return stack;
   }

   public void swapArmor(EntityPlayer player, ItemStack stack, int slot) {
      if (stack != null) {
         ItemStack armor = ItemStack.func_77944_b(player.func_82169_q(slot));
         if (armor != null && !player.field_71071_by.func_70441_a(armor)) {
            player.func_70099_a(armor, 0.0F);
         }

         player.func_70062_b(slot + 1, ItemStack.func_77944_b(stack));
      }
   }

   public void func_150895_a(Item item, CreativeTabs tab, List list) {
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
   public void getListItems(Item item, CreativeTabs tab, List list) {
      super.func_150895_a(item, tab, list);
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return stack.func_77977_a();
   }

   public static void setContainedArmor(ItemStack stack, ItemStack... stacks) {
      NBTTagList list = new NBTTagList();

      for (int i = 0; i < stacks.length; i++) {
         if (stacks[i] != null) {
            NBTTagCompound tag = new NBTTagCompound();
            tag.func_74774_a("Slot", (byte)i);
            list.func_74742_a(stacks[i].func_77955_b(tag));
         }
      }

      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      stack.func_77978_p().func_74782_a("Items", list);
   }

   public static ItemStack[] getArmorFromNBT(ItemStack stack) {
      if (stack.func_77942_o() && stack.func_77978_p().func_74764_b("Items")) {
         NBTTagList list = stack.func_77978_p().func_150295_c("Items", 10);
         ItemStack[] stacks = new ItemStack[4];

         for (int i = 0; i < list.func_74745_c(); i++) {
            NBTTagCompound tag = list.func_150305_b(i);
            byte slot = tag.func_74771_c("Slot");
            if (slot >= 0 && slot < stacks.length) {
               stacks[slot] = ItemStack.func_77949_a(tag);
            }
         }

         return stacks;
      } else {
         return null;
      }
   }

   public static HeroIteration getContainedHero(ItemStack stack) {
      if (stack.func_77942_o()) {
         if (stack.func_77978_p().func_150297_b("Items", 9) && !stack.func_77978_p().func_74767_n("Dispensed")) {
            return HeroTracker.getHeroIterFromArmor(FiskServerUtils.nonNull(getArmorFromNBT(stack)));
         }

         if (stack.func_77978_p().func_150297_b("Suit", 8)) {
            return HeroIteration.lookup(stack.func_77978_p().func_74779_i("Suit"));
         }
      }

      return null;
   }

   public static ItemStack create(Item item, HeroIteration iter) {
      ItemStack stack = new ItemStack(item);
      stack.func_77982_d(new NBTTagCompound());
      stack.func_77978_p().func_74778_a("Suit", iter.toString());
      return stack;
   }

   public static ItemStack create(HeroIteration iter) {
      return create(ModItems.flashRing, iter);
   }
}

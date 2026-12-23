package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;

public class ItemSubatomicBattery extends Item implements IItemListEntry {
   public ItemSubatomicBattery() {
      this.func_77625_d(1);
   }

   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean b) {
      list.add(StatCollector.func_74837_a("tooltip.subatomicCharge", new Object[]{MathHelper.func_76141_d(getCharge(stack) * 100.0F)}));
   }

   public void func_150895_a(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item));
      list.add(new ItemStack(item, 1, 1000));
   }

   public static float getCharge(ItemStack stack) {
      return stack.func_77960_j() / 1000.0F;
   }

   @Override
   public void getListItems(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item, 1, 1000));
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return stack.func_77977_a();
   }
}

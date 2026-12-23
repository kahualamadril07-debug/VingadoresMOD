package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import java.util.List;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.client.resources.language.I18n;

public class ItemSubatomicBattery extends Item implements IItemListEntry {
   public ItemSubatomicBattery() {
      this.setMaxStackSize(1);
   }

   public void addInformation(ItemStack stack, Player player, List list, boolean b) {
      list.add(Language.translateToLocalFormatted("tooltip.subatomicCharge", new Object[]{Mth.floor_float(getCharge(stack) * 100.0F)}));
   }

   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      list.add(new ItemStack(item));
      list.add(new ItemStack(item, 1, 1000));
   }

   public static float getCharge(ItemStack stack) {
      return stack.getMetadata() / 1000.0F;
   }

   @Override
   public void getListItems(Item item, CreativeModeTab tab, List list) {
      list.add(new ItemStack(item, 1, 1000));
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return stack.getUnlocalizedName();
   }
}

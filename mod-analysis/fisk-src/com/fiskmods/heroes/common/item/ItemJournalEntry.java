package com.fiskmods.heroes.common.item;

import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

public class ItemJournalEntry extends Item {
   public ItemJournalEntry() {
      this.func_77627_a(true);
   }

   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean flag) {
      list.add(StatCollector.func_74837_a(this.func_77658_a() + ".desc", new Object[]{stack.func_77960_j()}));
   }

   public void func_150895_a(Item item, CreativeTabs tab, List list) {
   }
}

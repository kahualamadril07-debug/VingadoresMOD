package com.fiskmods.heroes.common.item;

import java.util.List;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.locale.Language;

public class ItemJournalEntry extends Item {
   public ItemJournalEntry() {
      this.setHasSubtypes(true);
   }

   public void addInformation(ItemStack stack, Player player, List list, boolean flag) {
      list.add(Language.translateToLocalFormatted(this.getUnlocalizedName() + ".desc", new Object[]{stack.getMetadata()}));
   }

   public void getSubItems(Item item, CreativeModeTab tab, List list) {
   }
}

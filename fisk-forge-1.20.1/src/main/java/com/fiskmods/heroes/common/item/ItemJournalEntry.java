package com.fiskmods.heroes.common.item;

import java.util.List;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.resources.language.I18n;

public class ItemJournalEntry extends Item {
   public ItemJournalEntry() {
      this.setHasSubtypes(true);
   }

   public void addInformation(ItemStack stack, Player player, List list, boolean flag) {
      list.add(Language.translateToLocalFormatted(this.getDescriptionId() + ".desc", new Object[]{stack.getDamageValue()}));
   }

   public void getSubItems(Item item, CreativeModeTab tab, List list) {
   }
}

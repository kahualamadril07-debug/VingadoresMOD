package com.fiskmods.heroes;

import com.fiskmods.heroes.common.item.ItemBullet;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class CreativeTabFirearms extends CreativeModeTab {
   public CreativeTabFirearms() {
      super("fiskheroes.firearms");
   }

   public Item getTabIconItem() {
      return ModItems.bullet;
   }

   @SideOnly(Side.CLIENT)
   public void displayAllReleventItems(List list) {
      Iterator iterator = Item.itemRegistry.iterator();
      List<ItemStack> bulletList = new ArrayList<>();

      while (iterator.hasNext()) {
         Item item = (Item)iterator.next();
         if (item != null) {
            for (CreativeModeTab tab : item.getCreativeTabs()) {
               if (tab == this) {
                  item.getSubItems(item, this, item instanceof ItemBullet ? bulletList : list);
               }
            }
         }
      }

      list.addAll(bulletList);
   }
}

package com.fiskmods.heroes;

import com.fiskmods.heroes.common.item.ItemBullet;
import com.fiskmods.heroes.common.item.ModItems;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class CreativeTabFirearms extends CreativeTabs {
   public CreativeTabFirearms() {
      super("fiskheroes.firearms");
   }

   public Item func_78016_d() {
      return ModItems.bullet;
   }

   @SideOnly(Side.CLIENT)
   public void func_78018_a(List list) {
      Iterator iterator = Item.field_150901_e.iterator();
      List<ItemStack> bulletList = new ArrayList<>();

      while (iterator.hasNext()) {
         Item item = (Item)iterator.next();
         if (item != null) {
            for (CreativeTabs tab : item.getCreativeTabs()) {
               if (tab == this) {
                  item.func_150895_a(item, this, item instanceof ItemBullet ? bulletList : list);
               }
            }
         }
      }

      list.addAll(bulletList);
   }
}

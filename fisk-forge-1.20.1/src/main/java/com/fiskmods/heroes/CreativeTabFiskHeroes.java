package com.fiskmods.heroes;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.PackReference;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

public class CreativeTabFiskHeroes extends CreativeModeTab {
   public static PackReference filter;

   public CreativeTabFiskHeroes() {
      super("fiskheroes");
   }

   public Item getTabIconItem() {
      return ModItems.metahumanLog;
   }

   @SideOnly(Side.CLIENT)
   public String getTranslatedTabLabel() {
      return filter != null
         ? String.format("%s %s(%s/%s)", filter.name, EnumChatFormatting.DARK_BLUE, filter.getPageNumber(), HeroPackLoader.INSTANCE.getVisiblePacks())
         : super.getTranslatedTabLabel() + (HeroPackLoader.INSTANCE.getVisiblePacks() > 1 ? ".all" : "");
   }

   @SideOnly(Side.CLIENT)
   public void displayAllReleventItems(List list) {
      Iterator iterator = Item.itemRegistry.iterator();
      List<ItemStack> heroList = new ArrayList<>();

      while (iterator.hasNext()) {
         Item item = (Item)iterator.next();
         if (item != null) {
            for (CreativeModeTab tab : item.getCreativeTabs()) {
               if (tab == this) {
                  item.getSubItems(item, this, item instanceof ItemHeroArmor ? heroList : list);
               }
            }
         }
      }

      Map<Hero, ItemStack[]> map = new TreeMap<>();

      for (ItemStack stack : heroList) {
         if (stack.getItem() instanceof ItemHeroArmor) {
            HeroIteration iter = ItemHeroArmor.get(stack);
            if (iter != null && (filter == null || iter.hero.getDomain().equals(filter.domain))) {
               ItemStack[] array = map.computeIfAbsent(iter.hero, t -> new ItemStack[4]);
               array[((ItemHeroArmor)stack.getItem()).armorType] = stack;
               map.put(iter.hero, array);
            }
         }
      }

      int i = 0;

      for (Entry<Hero, ItemStack[]> e : map.entrySet()) {
         for (int j = 0; j < 4; j++) {
            list.add(e.getValue()[j]);
         }

         if (++i % 2 == 1) {
            list.add(null);
         }
      }
   }
}

package com.fiskmods.heroes;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.PackReference;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class CreativeTabFiskHeroes extends CreativeTabs {
   public static PackReference filter;

   public CreativeTabFiskHeroes() {
      super("fiskheroes");
   }

   public Item func_78016_d() {
      return ModItems.metahumanLog;
   }

   @SideOnly(Side.CLIENT)
   public String func_78024_c() {
      return filter != null
         ? String.format("%s %s(%s/%s)", filter.name, EnumChatFormatting.DARK_BLUE, filter.getPageNumber(), HeroPackLoader.INSTANCE.getVisiblePacks())
         : super.func_78024_c() + (HeroPackLoader.INSTANCE.getVisiblePacks() > 1 ? ".all" : "");
   }

   @SideOnly(Side.CLIENT)
   public void func_78018_a(List list) {
      Iterator iterator = Item.field_150901_e.iterator();
      List<ItemStack> heroList = new ArrayList<>();

      while (iterator.hasNext()) {
         Item item = (Item)iterator.next();
         if (item != null) {
            for (CreativeTabs tab : item.getCreativeTabs()) {
               if (tab == this) {
                  item.func_150895_a(item, this, item instanceof ItemHeroArmor ? heroList : list);
               }
            }
         }
      }

      Map<Hero, ItemStack[]> map = new TreeMap<>();

      for (ItemStack stack : heroList) {
         if (stack.func_77973_b() instanceof ItemHeroArmor) {
            HeroIteration iter = ItemHeroArmor.get(stack);
            if (iter != null && (filter == null || iter.hero.getDomain().equals(filter.domain))) {
               ItemStack[] array = map.computeIfAbsent(iter.hero, t -> new ItemStack[4]);
               array[((ItemHeroArmor)stack.func_77973_b()).field_77881_a] = stack;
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

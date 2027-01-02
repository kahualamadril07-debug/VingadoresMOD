package com.fiskmods.fisktag.common.item;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import net.minecraft.world.item.Item;

/** Port fiel de FTItems (1.7.10). */
public class FTItems {
   public static Item weapon;

   public FTItems() {
   }

   public static void register() {
      RegistryBuilder.setDomain("fisktag");
      RegistryBuilder.setDefaultTab(FiskHeroes.TAB_EQUIPMENT);
      weapon = RegistryBuilder.item("weapon").register(new ItemFTWeapon());
   }
}

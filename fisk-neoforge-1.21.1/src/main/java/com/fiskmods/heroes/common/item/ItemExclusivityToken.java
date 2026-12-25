package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.ItemStack;

/** Port fiel de ItemExclusivityToken (1.7.10): IconType enum original preservado integralmente. */
public class ItemExclusivityToken extends net.minecraft.world.item.Item {
   public ItemExclusivityToken() {
      super(new net.minecraft.world.item.Item.Properties().stacksTo(1));
   }

   public enum IconType {
      TIER1("heroes/rip_hunter_1"),
      TIER10("heroes/the_monitor_1"),
      FACEPLANT("heroes/falcon_1"),
      LAND_DEADPOOL("heroes/deadpool_xmen_3"),
      KMPH_1000("heroes/the_flash_0"),
      SPODERMEN("heroes/spodermen_0");

      private final String iconString;

      IconType(String icon) {
         this.iconString = icon;
      }

      public ItemStack create() {
         return new ItemStack(ModItems.exclusivityToken, 1);
      }
   }
}

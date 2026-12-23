package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;

public class ItemExclusivityToken extends Item {
   private IIcon[] icons;

   public ItemExclusivityToken() {
      this.setMaxStackSize(1);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int damage) {
      return this.icons[Mth.clamp_int(damage, 0, this.icons.length - 1)];
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.icons = new IIcon[ItemExclusivityToken.IconType.values().length];

      for (ItemExclusivityToken.IconType type : ItemExclusivityToken.IconType.values()) {
         this.icons[type.ordinal()] = iconRegister.registerIcon("fiskheroes:" + type.iconString);
      }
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
         return new ItemStack(ModItems.exclusivityToken, 1, this.ordinal());
      }
   }
}

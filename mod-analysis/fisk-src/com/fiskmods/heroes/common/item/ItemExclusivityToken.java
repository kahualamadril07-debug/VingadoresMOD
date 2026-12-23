package com.fiskmods.heroes.common.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;

public class ItemExclusivityToken extends Item {
   private IIcon[] icons;

   public ItemExclusivityToken() {
      this.func_77625_d(1);
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_77617_a(int damage) {
      return this.icons[MathHelper.func_76125_a(damage, 0, this.icons.length - 1)];
   }

   @SideOnly(Side.CLIENT)
   public void func_94581_a(IIconRegister iconRegister) {
      this.icons = new IIcon[ItemExclusivityToken.IconType.values().length];

      for (ItemExclusivityToken.IconType type : ItemExclusivityToken.IconType.values()) {
         this.icons[type.ordinal()] = iconRegister.func_94245_a("fiskheroes:" + type.iconString);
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

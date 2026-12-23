package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.item.IBattlegearSheathed;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import mods.battlegear2.api.IAllowItem;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

@InterfaceList(
   {
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IOffhandWield"),
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IAllowItem")
   }
)
public class ItemDualOptSword extends ItemSwordSH implements IDualOptionalItem, IOffhandWield, IAllowItem, IBattlegearSheathed {
   public ItemDualOptSword(float damage, int durability) {
      super(damage, durability);
      this.func_77627_a(true);
   }

   public int getMaxDamage(ItemStack stack) {
      int i = super.getMaxDamage(stack);
      return this.isDual(stack) ? Math.round(i * 1.5F) : i;
   }

   public String func_77667_c(ItemStack stack) {
      String s = super.func_77667_c(stack);
      return this.isDual(stack) ? s + ".dual" : s;
   }

   @SideOnly(Side.CLIENT)
   public void func_150895_a(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item));
      list.add(IDualOptionalItem.setDual(new ItemStack(item)));
   }

   @Override
   public boolean onEntitySwingOffHand(EntityPlayer player, ItemStack stack) {
      return false;
   }

   @Override
   public boolean onSwingEnd(EntityPlayer player, ItemStack stack, boolean right) {
      return false;
   }

   public boolean isOffhandWieldable(ItemStack stack, EntityPlayer player) {
      return !this.isDual(stack);
   }

   public boolean allowOffhand(ItemStack main, ItemStack off) {
      return off != null && !this.isDual(off);
   }

   @Override
   public boolean renderSheathed(boolean back) {
      return false;
   }
}

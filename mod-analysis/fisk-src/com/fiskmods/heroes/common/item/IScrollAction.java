package com.fiskmods.heroes.common.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public interface IScrollAction {
   @SideOnly(Side.CLIENT)
   boolean hasScrollAction(EntityPlayer var1, ItemStack var2);

   @SideOnly(Side.CLIENT)
   void onScroll(EntityPlayer var1, ItemStack var2, int var3);
}

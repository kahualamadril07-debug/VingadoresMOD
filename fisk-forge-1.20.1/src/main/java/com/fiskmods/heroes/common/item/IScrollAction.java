package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface IScrollAction {
   @SideOnly(Side.CLIENT)
   boolean hasScrollAction(Player var1, ItemStack var2);

   @SideOnly(Side.CLIENT)
   void onScroll(Player var1, ItemStack var2, int var3);
}

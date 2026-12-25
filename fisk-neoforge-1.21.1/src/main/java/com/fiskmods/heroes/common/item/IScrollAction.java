package com.fiskmods.heroes.common.item;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de IScrollAction (1.7.10): item com ação de scroll do mouse (so cliente). */
public interface IScrollAction {
   @OnlyIn(Dist.CLIENT)
   boolean hasScrollAction(Player player, ItemStack stack);

   @OnlyIn(Dist.CLIENT)
   void onScroll(Player player, ItemStack stack, int scroll);
}

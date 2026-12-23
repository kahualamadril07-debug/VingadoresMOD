package com.fiskmods.heroes.client.render;

import net.minecraft.world.item.ItemStack;

public interface IOffhandRender {
   ItemStack getItemToRenderSH();

   void setItemToRenderSH(ItemStack var1);

   float getEquippedProgressSH();

   void setEquippedProgressSH(float var1);

   float getPrevEquippedProgressSH();

   void setPrevEquippedProgressSH(float var1);
}

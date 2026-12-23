package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.animation.DefaultAnimation;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;

public interface IAnimatedItem {
   @SideOnly(Side.CLIENT)
   DefaultAnimation getAnimationType(ItemStack var1);

   @SideOnly(Side.CLIENT)
   void applyItemAnimations(
      ModelBiped var1,
      EntityLivingBase var2,
      ItemStack var3,
      Vec3 var4,
      Vec3 var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12
   );
}

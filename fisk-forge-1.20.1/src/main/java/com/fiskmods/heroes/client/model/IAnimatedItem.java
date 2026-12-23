package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.ModelBiped;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public interface IAnimatedItem {
   @SideOnly(Side.CLIENT)
   DefaultAnimation getAnimationType(ItemStack var1);

   @SideOnly(Side.CLIENT)
   void applyItemAnimations(
      ModelBiped var1,
      LivingEntity var2,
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

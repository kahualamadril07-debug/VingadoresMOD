// Port fiel de IAnimatedItem (1.7.10): item com animação procedural de pose (reload/recuo).
// NOTA (1.21.1): ModelBiped vira HumanoidModel; os offsets de ModelRenderer viram x/y/z do ModelPart.
package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.animation.DefaultAnimation;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public interface IAnimatedItem {
   DefaultAnimation getAnimationType(ItemStack var1);

   void applyItemAnimations(
      HumanoidModel<?> var1,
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

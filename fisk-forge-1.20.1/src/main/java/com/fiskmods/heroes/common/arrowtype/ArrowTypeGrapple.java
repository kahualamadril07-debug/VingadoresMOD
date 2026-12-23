package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.arrow.EntityVineArrow;
import net.minecraft.core.BlockSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class ArrowTypeGrapple<T extends EntityTrickArrow> extends ArrowType<T> {
   public ArrowTypeGrapple(Class<T> clazz) {
      super(clazz);
   }

   @Override
   public void onShoot(LivingEntity shooter, IBlockSource source, T entity, ItemStack bow, ItemStack arrow, float f) {
      super.onShoot(shooter, source, entity, bow, arrow, f);
      if (entity instanceof EntityVineArrow && arrow.hasCustomHoverName() && arrow.getHoverName().equals("Snake Arrow")) {
         ((EntityVineArrow)entity).setIsSnake(true);
      }
   }

   @Override
   public boolean canDispense(IBlockSource blockSource, ItemStack stack) {
      return false;
   }
}

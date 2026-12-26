package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.arrow.EntityVineArrow;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Port fiel de ArrowTypeGrapple (1.7.10): tipo das flechas gancho/vinha. */
public class ArrowTypeGrapple<T extends EntityTrickArrow> extends ArrowType<T> {
   public ArrowTypeGrapple(Class<T> clazz) {
      super(clazz);
   }

   @Override
   public void onShoot(LivingEntity shooter, BlockSource source, T entity, ItemStack bow, ItemStack arrow, float f) {
      super.onShoot(shooter, source, entity, bow, arrow, f);
      if (entity instanceof EntityVineArrow && arrow.has(DataComponents.CUSTOM_NAME) && arrow.getHoverName().getString().equals("Snake Arrow")) {
         ((EntityVineArrow)entity).setIsSnake(true);
      }
   }

   @Override
   public boolean canDispense(BlockSource source, ItemStack stack) {
      return false;
   }
}

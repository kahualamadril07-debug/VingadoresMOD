package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import java.util.Random;
import net.minecraft.core.BlockSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ArrowTypeTriple<T extends EntityTrickArrow> extends ArrowType<T> {
   private final ArrowType arrowType;
   private final double spread;

   public ArrowTypeTriple(ArrowType<T> type, double d) {
      super(type.entity);
      this.arrowType = type;
      this.spread = d;
   }

   @Override
   public T shoot(Level world, LivingEntity shooter, BlockSource source, ItemStack bow, ItemStack arrow, float f) {
      if (world.isClientSide) {
         return null;
      }

      boolean horizontal = shooter != null && Vars.HORIZONTAL_BOW.get(shooter);
      Random random = new Random();
      T entity = null;
      arrow = arrow.copy();
      arrow.setMetadata(ArrowType.getIdFromArrow(this.arrowType));

      for (int i = 0; i < 3; i++) {
         entity = super.shoot(world, shooter, source, bow, arrow, f);
         if (entity != null && i > 0) {
            entity.motionX = entity.getDeltaMovement().x + (random.nextDouble() - 0.5) * this.spread;
            entity.motionZ = entity.getDeltaMovement().z + (random.nextDouble() - 0.5) * this.spread;
            if (!horizontal) {
               entity.motionY = entity.getDeltaMovement().y + (random.nextDouble() - 0.5) * this.spread;
            }
         }
      }

      return entity;
   }

   @Override
   public void onShoot(LivingEntity shooter, BlockSource source, T entity, ItemStack bow, ItemStack arrow, float f) {
      arrow = arrow.copy();
      arrow.setMetadata(ArrowType.getIdFromArrow(this.arrowType));
      this.arrowType.onShoot(shooter, source, entity, bow, arrow, f);
   }
}

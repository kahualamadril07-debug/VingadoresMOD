package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.monster.EntitySkeleton;

@Accessor
public class JSSkeleton extends JSEntityLiving {
   public static final JSSkeleton NULL = new JSSkeleton.Null();
   private final AbstractSkeleton entity;

   protected JSSkeleton(AbstractSkeleton entity) {
      super(entity);
      this.entity = entity;
   }

   public static JSSkeleton wrap(Entity entity) {
      return entity instanceof AbstractSkeleton ? new JSSkeleton((AbstractSkeleton)entity) : NULL;
   }

   @Override
   public String type() {
      return AccessorType.SKELETON.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.SKELETON.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return AccessorType.SKELETON.matches(type) ? this : super.as(type);
   }

   @Accessor.Desc("Checks if this skeleton is a wither skeleton.")
   public boolean isWitherSkeleton() {
      return this.entity.getSkeletonType() == 1;
   }

   private static class Null extends JSSkeleton {
      public Null() {
         super(null);
      }

      @Override
      public boolean isWitherSkeleton() {
         return false;
      }
   }
}

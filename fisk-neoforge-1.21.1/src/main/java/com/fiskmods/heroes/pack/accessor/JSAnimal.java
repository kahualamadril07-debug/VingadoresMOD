package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.AccessorType;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.pack.accessor.entity.JSEntityGeneric;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;

/** Port fiel de JSAnimal (1.7.10): accessor JS de animal (estende JSEntityGeneric como no original). */
@Accessor
public class JSAnimal extends JSEntityGeneric {
   public static final JSAnimal NULL = new JSAnimal.Null();
   private final Animal entity;

   protected JSAnimal(Animal entity) {
      super(entity);
      this.entity = entity;
   }

   public static JSAnimal wrap(Entity entity) {
      return entity instanceof Animal ? new JSAnimal((Animal) entity) : NULL;
   }

   @Override
   public String type() {
      return AccessorType.ANIMAL.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.ANIMAL.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return AccessorType.ANIMAL.matches(type) ? this : super.as(type);
   }

   @Accessor.Desc("Checks if this animal is currently in \"love mode\".")
   public boolean isInLove() {
      return this.entity.isInLove();
   }

   @Accessor.ParamNames("item")
   @Accessor.Desc("Checks if the specified item can be used to breed this animal.")
   public boolean isBreedingItem(JSItem item) {
      return item.stack != null && this.entity.isFood(item.stack);
   }

   private static class Null extends JSAnimal {
      public Null() {
         super(null);
      }

      @Override
      public boolean isInLove() {
         return false;
      }

      @Override
      public boolean isBreedingItem(JSItem item) {
         return false;
      }
   }
}

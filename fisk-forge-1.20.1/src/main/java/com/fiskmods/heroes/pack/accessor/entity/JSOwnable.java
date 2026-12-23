package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.IEntityOwnable;

@Accessor
public class JSOwnable extends JSEntityGeneric {
   public static final JSOwnable NULL = new JSOwnable.Null();
   private final IEntityOwnable ownable;

   protected JSOwnable(IEntityOwnable ownable) {
      super((Entity)ownable);
      this.ownable = ownable;
   }

   public static JSOwnable wrap(Entity entity) {
      return entity instanceof IEntityOwnable ? new JSOwnable((IEntityOwnable)entity) : NULL;
   }

   @Override
   public String type() {
      return AccessorType.OWNABLE.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.OWNABLE.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return AccessorType.OWNABLE.matches(type) ? this : super.as(type);
   }

   public JSEntity getOwner() {
      return JSEntity.wrap(this.ownable.getOwner());
   }

   private static class Null extends JSOwnable {
      public Null() {
         super(null);
      }

      @Override
      public JSEntity getOwner() {
         return JSEntity.NULL;
      }
   }
}

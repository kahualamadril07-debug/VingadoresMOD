package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityTameable;

@Accessor
public class JSTameable extends JSOwnable {
   public static final JSTameable NULL = new JSTameable.Null();
   private final EntityTameable entity;

   private JSTameable(EntityTameable entity) {
      super(entity);
      this.entity = entity;
   }

   public static JSTameable wrap(Entity entity) {
      return entity instanceof EntityTameable ? new JSTameable((EntityTameable)entity) : NULL;
   }

   @Override
   public String type() {
      return AccessorType.TAMEABLE.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.TAMEABLE.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return AccessorType.TAMEABLE.matches(type) ? this : super.as(type);
   }

   public boolean isTamed() {
      return this.entity.func_70909_n();
   }

   public boolean isSitting() {
      return this.entity.func_70906_o();
   }

   private static class Null extends JSTameable {
      public Null() {
         super(null);
      }

      @Override
      public JSEntity getOwner() {
         return JSEntity.NULL;
      }

      @Override
      public boolean isTamed() {
         return false;
      }

      @Override
      public boolean isSitting() {
         return false;
      }
   }
}

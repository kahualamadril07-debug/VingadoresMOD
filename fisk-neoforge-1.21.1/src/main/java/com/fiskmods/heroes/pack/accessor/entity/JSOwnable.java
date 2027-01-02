package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;

/** Port fiel de JSOwnable (1.7.10): accessor JS de entidade com dono.
 *  NOTA (1.21.1): IEntityOwnable vira OwnableEntity (so UUID do dono); getOwner resolve o
 *  jogador pelo UUID (donos nao-jogador nao sao resolviveis via essa API). */
@Accessor
public class JSOwnable extends JSEntityGeneric {
   public static final JSOwnable NULL = new JSOwnable.Null();
   private final OwnableEntity ownable;

   protected JSOwnable(OwnableEntity ownable) {
      super((Entity) ownable);
      this.ownable = ownable;
   }

   public static JSOwnable wrap(Entity entity) {
      return entity instanceof OwnableEntity ? new JSOwnable((OwnableEntity) entity) : NULL;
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
      return this.ownable.getOwnerUUID() != null
         ? JSEntity.wrap(((Entity) this.ownable).level().getPlayerByUUID(this.ownable.getOwnerUUID()))
         : JSEntity.NULL;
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

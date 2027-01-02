package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.common.entity.EntityCactus;
import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.entity.Entity;

/** Port fiel de JSCactus (1.7.10): accessor JS do EntityCactus. */
@Accessor
public class JSCactus extends JSEntityLiving {
   public static final JSCactus NULL = new JSCactus.Null();
   private final EntityCactus entity;

   protected JSCactus(EntityCactus entity) {
      super(entity);
      this.entity = entity;
   }

   public static JSCactus wrap(Entity entity) {
      return entity instanceof EntityCactus ? new JSCactus((EntityCactus) entity) : NULL;
   }

   @Override
   public String type() {
      return AccessorType.CACTUS.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.CACTUS.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return AccessorType.CACTUS.matches(type) ? this : super.as(type);
   }

   @Accessor.Desc("Gets the size of this cactus. 1=smallest size")
   public int getCactusSize() {
      return this.entity.getCactusSize();
   }

   private static class Null extends JSCactus {
      public Null() {
         super(null);
      }

      @Override
      public int getCactusSize() {
         return 1;
      }
   }
}

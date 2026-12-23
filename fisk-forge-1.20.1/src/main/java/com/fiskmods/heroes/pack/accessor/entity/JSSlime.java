package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.monster.EntitySlime;

@Accessor
public class JSSlime extends JSEntityLiving {
   public static final JSSlime NULL = new JSSlime.Null();
   private final EntitySlime entity;

   protected JSSlime(EntitySlime entity) {
      super(entity);
      this.entity = entity;
   }

   public static JSSlime wrap(Entity entity) {
      return entity instanceof EntitySlime ? new JSSlime((EntitySlime)entity) : NULL;
   }

   @Override
   public String type() {
      return AccessorType.SLIME.name();
   }

   @Override
   public boolean is(String type) {
      return AccessorType.SLIME.matches(type) || super.is(type);
   }

   @Override
   public JSEntity as(String type) {
      return AccessorType.SLIME.matches(type) ? this : super.as(type);
   }

   @Accessor.Desc("Gets the size of this slime. 1=smallest size")
   public int getSlimeSize() {
      return this.entity.getSlimeSize();
   }

   private static class Null extends JSSlime {
      public Null() {
         super(null);
      }

      @Override
      public int getSlimeSize() {
         return 1;
      }
   }
}

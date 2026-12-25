package com.fiskmods.heroes.pack.accessor.entity;

import net.minecraft.world.entity.LivingEntity;

/** Port fiel de JSEntityLiving (1.7.10): accessor JS de entidade viva — estende JSEntity (fiel); bindings na fase 5. */
public class JSEntityLiving extends JSEntity {
   public static JSEntityLiving wrap(LivingEntity entity) {
      return new JSEntityLiving();
   }
}

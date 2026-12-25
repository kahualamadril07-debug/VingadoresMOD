package com.fiskmods.heroes.common.data.var;

import net.minecraft.world.entity.Entity;

/** Port fiel de DataVarWebRope (1.7.10): corda de teia ativa (remove entidade ao desligar no server — fiel). */
public class DataVarWebRope extends DataVar<Integer> {
   public DataVarWebRope(Integer defaultValue) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value));
   }

   private static void onValueChanged(Entity entity, Integer prev, Integer value) {
      if (value == null && prev != null && !entity.level().isClientSide()) {
         Entity e = entity.level().getEntity(prev);
         if (e != null) {
            e.discard();
         }
      }
   }
}

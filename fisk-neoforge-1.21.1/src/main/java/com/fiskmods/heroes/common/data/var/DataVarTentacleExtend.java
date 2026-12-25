package com.fiskmods.heroes.common.data.var;

import net.minecraft.world.entity.Entity;

/** Port fiel de DataVarTentacleExtend (1.7.10): extensao dos tentaculos (desliga TENTACLES ao zerar — fiel). */
public class DataVarTentacleExtend extends DataVarInterp<Float> {
   public DataVarTentacleExtend(Float defaultValue) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value));
   }

   private static void onValueChanged(Entity entity, Float prev, Float value) {
      if (value <= 0.0F && prev > 0.0F) {
         Vars.TENTACLES.set(entity, null);
      }
   }
}

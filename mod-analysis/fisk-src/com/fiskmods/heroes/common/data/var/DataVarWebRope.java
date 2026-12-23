package com.fiskmods.heroes.common.data.var;

import net.minecraft.entity.Entity;

public class DataVarWebRope extends DataVar<Integer> {
   public DataVarWebRope(Integer defaultValue) {
      super(defaultValue);
      this.setListener(DataVarWebRope::onValueChanged);
   }

   private static void onValueChanged(Entity entity, Integer prev, Integer value) {
      if (value == null && prev != null && !entity.field_70170_p.field_72995_K) {
         Entity e = entity.field_70170_p.func_73045_a(prev);
         if (e != null) {
            e.func_70106_y();
         }
      }
   }
}

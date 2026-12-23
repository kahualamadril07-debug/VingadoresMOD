package com.fiskmods.heroes.common.data.var;

import net.minecraft.world.level.entity.Entity;

public class DataVarWebRope extends DataVar<Integer> {
   public DataVarWebRope(Integer defaultValue) {
      super(defaultValue);
      this.setListener(DataVarWebRope::onValueChanged);
   }

   private static void onValueChanged(Entity entity, Integer prev, Integer value) {
      if (value == null && prev != null && !entity.worldObj.isRemote) {
         Entity e = entity.worldObj.getEntityByID(prev);
         if (e != null) {
            e.setDead();
         }
      }
   }
}

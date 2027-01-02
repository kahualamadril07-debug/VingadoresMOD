package com.fiskmods.heroes.common.data.type;

import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.world.entity.Entity;

/** Port fiel de TonfaState (1.7.10). */
public enum TonfaState {
   LEFT,
   RIGHT;

   TonfaState() {
   }

   public boolean get(Entity entity) {
      int i = 1 << this.ordinal();
      return (Vars.TONFA_STATE.get(entity) & i) == i;
   }

   public Number flip(Entity entity) {
      return Vars.TONFA_STATE.get(entity) ^ 1 << this.ordinal();
   }

   public static Number bake(boolean left, boolean right) {
      return (left ? 1 : 0) | (right ? 2 : 0);
   }
}

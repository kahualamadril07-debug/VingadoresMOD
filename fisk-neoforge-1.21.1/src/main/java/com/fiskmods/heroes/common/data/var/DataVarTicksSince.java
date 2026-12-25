package com.fiskmods.heroes.common.data.var;

import net.minecraft.world.entity.Entity;

/** Port fiel de DataVarTicksSince (1.7.10): contador de ticks desde um evento (update fiel preservado). */
public class DataVarTicksSince extends DataVar<Short> {
   public DataVarTicksSince() {
      super((short)32767);
   }

   @Override
   public void update(Entity entity) {
      Short value = this.get(entity);
      if (value == 32767) {
         this.set(entity, (short)0);
      } else if (value < 32766) {
         this.set(entity, (short)(value + 1));
      }
   }
}

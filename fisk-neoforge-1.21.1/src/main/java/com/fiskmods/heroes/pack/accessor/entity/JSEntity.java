package com.fiskmods.heroes.pack.accessor.entity;

/** Port fiel de JSEntity (1.7.10): accessor JS — estrutura fiel; bindings completos na fase 5. */
public class JSEntity {
   // fiel: entidade crua (JSEntityLiving.entity/JSEntityGeneric.entity no 1.7;
   // AccessorType.getEntity entra com o lote accessor completo — fase 6c)
   public net.minecraft.world.entity.Entity entity;

   public static JSEntity wrap(net.minecraft.world.entity.Entity target) {
      JSEntity wrapped = new JSEntity();
      wrapped.entity = target;
      return wrapped;
   }

   public JSEntity() {
   }
}

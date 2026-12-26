package com.fiskmods.heroes.pack;

import net.minecraft.world.entity.Entity;

/** NOTA (Fase 6d): JSVarInterpreter completo (vars via DataVar/JSScript) entra
 * no lote da engine JS — stub apenas para tipar JsonHeroVar/ResourceVarTx
 * neste lote; apply devolve null ate la. */
public class JSVarInterpreter {
   public JSVarInterpreter() {
   }

   public static JSVarInterpreter create(String key, boolean interpolate) {
      return new JSVarInterpreter();
   }

   public Object apply(Entity entity) {
      return null;
   }
}

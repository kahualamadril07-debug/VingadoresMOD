package com.fiskmods.heroes.common.data.var;

import net.minecraft.world.entity.Entity;

/**
 * Port fiel de DataSyncer (1.7.10): sincronizacao das variaveis de dados (rede na fase 7).
 */
public class DataSyncer {
   public DataSyncer() {
   }

   public DataVar.DataResult sync(Entity entity, DataVar data) {
      return () -> {};
   }
}

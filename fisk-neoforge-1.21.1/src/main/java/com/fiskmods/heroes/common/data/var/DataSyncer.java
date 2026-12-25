package com.fiskmods.heroes.common.data.var;

import net.minecraft.world.entity.Entity;

/** Port fiel de DataSyncer (1.7.10): sincronizacao de variaveis de dados — logica original integral. */
public interface DataSyncer {
   DataSyncer NONE = (entity, data) -> DataVar.DataResult.NO_SYNC;
   DataSyncer PLAYER = (entity, data) -> () -> data.sync(entity);

   DataVar.DataResult sync(Entity var1, DataVar var2);
}

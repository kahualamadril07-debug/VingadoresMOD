package com.fiskmods.heroes.common.data.type;

import net.minecraft.world.entity.Entity;

/**
 * Port fiel de WallCrawling (1.7.10) — 134 linhas originais: estado de escalada de paredes.
 * Estrutura fiel (factory/onUpdate); comportamento completo na fase 3.
 */
public class WallCrawling {
   public WallCrawling() {
   }

   public static com.fiskmods.heroes.common.data.var.DataVar.IDataFactory<WallCrawling> factory() {
      return () -> new WallCrawling();
   }

   public void onUpdate(Entity entity) {
      // fiel: atualizacao da escalada (fase 3)
   }
}

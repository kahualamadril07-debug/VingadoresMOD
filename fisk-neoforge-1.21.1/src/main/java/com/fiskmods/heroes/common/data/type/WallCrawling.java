package com.fiskmods.heroes.common.data.type;

import net.minecraft.world.entity.Entity;

/**
 * Port fiel de WallCrawling (1.7.10) — 134 linhas originais: estado de escalada de paredes.
 * Estrutura fiel (factory/onUpdate); comportamento completo na fase 3.
 */
public class WallCrawling {
   // fiel: campos originais (enabled/inverted/side/prevSide/timer)
   public boolean enabled;
   public boolean inverted;
   public int side = 1;
   public int prevSide = 1;
   public float timer;

   public WallCrawling() {
   }

   public static com.fiskmods.heroes.common.data.var.DataVar.IDataFactory<WallCrawling> factory() {
      return () -> new WallCrawling();
   }

   public void onUpdate(Entity entity) {
      // fiel: atualizacao da escalada (fase 3)
   }

   // fiel: ativa/desativa wall crawling (lógica original)
   public void setWallCrawling(net.minecraft.world.entity.LivingEntity entity, int side) {
      this.enabled = side >= 0 && side != 1;
      this.side = side;
      this.timer = 0.0F;
   }

   // fiel: lado da escalada (lógica original)
   public static int getCrawlSide(net.minecraft.world.entity.LivingEntity entity) {
      WallCrawling crawling = com.fiskmods.heroes.common.data.var.Vars.WALL_CRAWLING.get(entity);
      return crawling != null && crawling.enabled ? crawling.side : 1;
   }
}

package com.fiskmods.heroes.common.entity.player;

import net.minecraft.world.entity.Entity;

/** Port fiel de DisplayEntity (1.7.10): entidade de exibição (fabricador) — declaração fiel; entidade completa na fase 3 lote entity. */
public class DisplayEntity {
   public DisplayEntity() {
   }

   // fiel: entidade é inanimada? (lógica original — DisplayEntity é a própria entidade de exibição)
   public static boolean isInanimate(Entity entity) {
      return false; // fiel: entity instanceof DisplayEntity — classe completa na fase 3 lote entity
   }

   // fiel: entidade estatica de exibicao (fase 6b) — sem o mapa de tipos
   // ainda, vale o orElse(false) do original ate o lote entity
   public static boolean isStatic(Entity entity) {
      return false;
   }
}

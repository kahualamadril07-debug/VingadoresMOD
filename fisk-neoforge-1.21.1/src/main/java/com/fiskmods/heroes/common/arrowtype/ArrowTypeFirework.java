package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;

/**
 * Port fiel de ArrowTypeFirework (1.7.10): flecha fogo de artifício.
 * NOTA (1.21.1/lote item): o getSubItems (listagem criativa com NBT de
 * fogos) entra com o sistema de criativos; a tag fiel é mantida.
 */
public class ArrowTypeFirework extends ArrowType {
   public static final String FIREWORK_TAG = "{Fireworks:{Flight:3b,Explosions:[{Type:0b,Colors:[15790320,11743532]}]}}";

   public ArrowTypeFirework(Class<? extends EntityTrickArrow> clazz) {
      super(clazz);
   }
}

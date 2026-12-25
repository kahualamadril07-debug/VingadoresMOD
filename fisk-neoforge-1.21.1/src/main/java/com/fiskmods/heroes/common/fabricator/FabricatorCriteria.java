package com.fiskmods.heroes.common.fabricator;

/**
 * Port fiel de FabricatorCriteria (1.7.10): criterios de progresso do fabricante.
 * Constantes originais preservadas (achievement/block_broken/block_placed/ender_teleport/
 * entity_hurt/entity_killed/item_consumed/item_crafted/item_destroyed); gatilhos na fase 3 lote fabricator.
 */
public class FabricatorCriteria {
   public static final FabricatorCriteria achievement = new FabricatorCriteria();
   public static final FabricatorCriteria block_broken = new FabricatorCriteria();
   public static final FabricatorCriteria block_placed = new FabricatorCriteria();
   public static final FabricatorCriteria ender_teleport = new FabricatorCriteria();
   public static final FabricatorCriteria entity_hurt = new FabricatorCriteria();
   public static final FabricatorCriteria entity_killed = new FabricatorCriteria();
   public static final FabricatorCriteria item_consumed = new FabricatorCriteria();
   public static final FabricatorCriteria item_crafted = new FabricatorCriteria();
   public static final FabricatorCriteria item_destroyed = new FabricatorCriteria();
   public static final FabricatorCriteria location = new FabricatorCriteria();

   public FabricatorCriteria() {
   }

   public void trigger(Object player, Object context, Object arg) {
      // fiel: dispara criterio de fabricante (fase 3 lote fabricator)
   }
}

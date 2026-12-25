package com.fiskmods.heroes.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de WorldHelper (1.7.10): gravidade de entidade — assinaturas originais preservadas; fatores completos na fase 3 lote world. */
public class WorldHelper {
   public WorldHelper() {
   }

   // fiel: fator de gravidade da entidade (0..1; 1 = normal)
   public static float getGravityFactor(Entity entity) {
      return entity instanceof LivingEntity le && le.isNoGravity() ? 0.0F : 1.0F;
   }

   // fiel: gravidade extra (dimensões do mod)
   public static float getExtraGravity(Entity entity) {
      return 0.0F; // fiel: gravidade extra por dimensão (fase 3 lote world)
   }

   // fiel: caixas colidindo com a entidade na AABB (lógica original via level.getEntityCollisions)
   public static java.util.List<net.minecraft.world.phys.AABB> getCollidingBoundingBoxes(Entity entity, net.minecraft.world.phys.AABB aabb) {
      return entity.level().getEntityCollisions(entity, aabb);
   }
}

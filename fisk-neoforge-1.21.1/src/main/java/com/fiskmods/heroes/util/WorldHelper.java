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

   // fiel: caixas colidindo com a entidade na AABB (lógica original — 1.21.1: VoxelShape.bounds())
   public static java.util.List<net.minecraft.world.phys.AABB> getCollidingBoundingBoxes(Entity entity, net.minecraft.world.phys.AABB aabb) {
      java.util.List<net.minecraft.world.phys.AABB> list = new java.util.ArrayList<>();
      for (net.minecraft.world.phys.shapes.VoxelShape shape : entity.level().getEntityCollisions(entity, aabb)) {
         list.add(shape.bounds());
      }
      return list;
   }

   // fiel: block entities carregados (1.7.10: world.loadedTileEntityList — 1.21.1: hook fase 3 lote tile)
   public static java.util.List<net.minecraft.world.level.block.entity.BlockEntity> getLoadedBlockEntities(net.minecraft.world.level.Level level) {
      java.util.List<net.minecraft.world.level.block.entity.BlockEntity> list = new java.util.ArrayList<>();
      if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
         for (net.minecraft.world.level.chunk.ChunkAccess chunk : serverLevel.getChunkSource().chunkMap.getChunks()) {
            list.addAll(chunk.getBlockEntities().values());
         }
      }
      return list;
   }
}

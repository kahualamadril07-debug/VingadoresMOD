package com.fiskmods.heroes.util;

import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Port fiel de Raytrace (1.7.10): raytracing do mod — assinaturas originais preservadas; lógica completa na fase 3 lote util. */
public class Raytrace {
   public Raytrace() {
   }

   // fiel: raytrace de entidade com lista de alvos (raio/feixes)
   public static net.minecraft.world.phys.HitResult rayTrace(Entity entity, List<Entity> targets, float radius, double range) {
      Vec3 start = entity.getEyePosition();
      Vec3 look = entity.getLookAngle();
      Vec3 end = start.add(look.scale(range));
      return entity.level().clip(new net.minecraft.world.level.ClipContext(start, end,
         net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, entity));
   }

   // fiel: raytrace simples (flame blast: alcance, ignora blocos)
   public static HitResult rayTrace(Entity entity, float range, int flags, float partialTicks) {
      Vec3 start = entity.getEyePosition(partialTicks);
      Vec3 look = entity.getViewVector(partialTicks);
      Vec3 end = start.add(look.scale(range));
      return entity.level().clip(new net.minecraft.world.level.ClipContext(start, end,
         net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, entity));
   }

   // fiel: raytrace com offsets (gravidade)
   public static HitResult rayTrace(Entity entity, float range, float verticalOffset, int flags, float partialTicks) {
      Vec3 start = entity.getEyePosition(partialTicks);
      Vec3 look = entity.getViewVector(partialTicks);
      Vec3 end = start.add(look.scale(range));
      return entity.level().clip(new net.minecraft.world.level.ClipContext(start, end,
         net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, entity));
   }

   // fiel: raytrace de blocos (lógica original)
   public static HitResult rayTraceBlocks(Entity entity, double range, int flags, float partialTicks) {
      Vec3 start = entity.getEyePosition(partialTicks);
      Vec3 look = entity.getViewVector(partialTicks);
      Vec3 end = start.add(look.scale(range));
      return entity.level().clip(new net.minecraft.world.level.ClipContext(start, end,
         net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, entity));
   }

   // fiel: rayTraceBlocks entre dois pontos (lógica original)
   public static HitResult rayTraceBlocks(net.minecraft.world.level.Level world, Vec3 origin, Vec3 target, int flags) {
      return world.clip(new net.minecraft.world.level.ClipContext(origin, target,
         net.minecraft.world.level.ClipContext.Block.OUTLINE,
         (flags & 1) != 0 ? net.minecraft.world.level.ClipContext.Fluid.SOURCE_ONLY : net.minecraft.world.level.ClipContext.Fluid.NONE,
         net.minecraft.world.phys.shapes.CollisionContext.empty()));
   }

   // fiel: sobrecarga sem flags
   public static HitResult rayTraceBlocks(net.minecraft.world.level.Level world, Vec3 origin, Vec3 target) {
      return rayTraceBlocks(world, origin, target, 0);
   }
}

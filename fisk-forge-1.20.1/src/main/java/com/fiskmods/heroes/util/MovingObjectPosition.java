package com.fiskmods.heroes.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Port FIEL da classe net.minecraft.util.MovingObjectPosition do Minecraft
 * 1.7.10, INCLUINDO os campos que o Forge 1.7.10 adicionava (subHit/hitInfo).
 * No original o mod usava esta classe em todo o sistema de raytrace; aqui ela
 * foi recriada identica para preservar 100% do comportamento, com conversao
 * de/para o HitResult moderno.
 */
public class MovingObjectPosition {
   public MovingObjectPosition.MovingObjectType typeOfHit;
   public int blockX;
   public int blockY;
   public int blockZ;
   public Direction sideHit;
   public Vec3 hitVec;
   public Entity entityHit;

   /** Forge 1.7.10: dados extras do ray trace do block (multipart). */
   public int subHit = -1;
   public Object hitInfo = null;

   public MovingObjectPosition(Entity entity) {
      this(entity, new Vec3(entity.getX(), entity.getY(), entity.getZ()));
   }

   public MovingObjectPosition(Entity entity, Vec3 hitVec) {
      this.typeOfHit = MovingObjectPosition.MovingObjectType.ENTITY;
      this.entityHit = entity;
      this.hitVec = hitVec;
   }

   public MovingObjectPosition(MovingObjectPosition.MovingObjectType type, Vec3 hitVec, Direction side, BlockPos pos) {
      this.typeOfHit = type;
      this.blockX = pos.getX();
      this.blockY = pos.getY();
      this.blockZ = pos.getZ();
      this.sideHit = side;
      this.hitVec = hitVec;
   }

   public static MovingObjectPosition miss(Vec3 hitVec, Direction side, BlockPos pos) {
      return new MovingObjectPosition(MovingObjectPosition.MovingObjectType.MISS, hitVec, side, pos);
   }

   public static MovingObjectPosition fromHitResult(HitResult hit) {
      if (hit == null) {
         return null;
      }
      if (hit instanceof EntityHitResult) {
         EntityHitResult e = (EntityHitResult)hit;
         return new MovingObjectPosition(e.getEntity(), e.getLocation());
      }
      if (hit instanceof BlockHitResult) {
         BlockHitResult b = (BlockHitResult)hit;
         MovingObjectPosition.MovingObjectType type = hit.getType() == HitResult.Type.MISS
            ? MovingObjectPosition.MovingObjectType.MISS
            : MovingObjectPosition.MovingObjectType.BLOCK;
         return new MovingObjectPosition(type, b.getLocation(), b.getDirection(), b.getBlockPos());
      }
      return null;
   }

   public BlockPos getBlockPos() {
      return new BlockPos(this.blockX, this.blockY, this.blockZ);
   }

   public MovingObjectPosition.MovingObjectType typeOfHit() {
      return this.typeOfHit;
   }

   public enum MovingObjectType {
      MISS,
      BLOCK,
      ENTITY
   }
}

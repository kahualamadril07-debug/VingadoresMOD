package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.level.Level;

public class ProjectileRay {
   private final Vec3 origin;
   private final ProjectileTarget target;
   private final Entity shooter;
   @SideOnly(Side.CLIENT)
   private Vec3 originClient;
   private final double startTime;
   private final double duration;
   private final double drop;
   private final double radius;
   private int trailLength;
   private boolean piercing;
   public double progress;
   public double prevProgress;
   public Double maxProgress;

   public ProjectileRay(Entity shooter, Vec3 origin, ProjectileTarget target, double startTime, double duration, double drop, double radius) {
      this.origin = origin;
      this.target = target;
      this.shooter = shooter;
      this.startTime = startTime;
      this.duration = duration;
      this.drop = drop;
      this.radius = radius;
   }

   public static ProjectileRay castTowards(Entity shooter, Vec3 origin, Vec3 target, double speed, double drop, double radius) {
      ProjectileTarget hitTarget = computeHitTarget(shooter.worldObj, origin, target);
      double distance = origin.distanceTo(hitTarget);
      double startTime = shooter.worldObj.getTotalWorldTime();
      double duration = distance / speed;
      return new ProjectileRay(shooter, origin, hitTarget, startTime, duration, drop, radius);
   }

   public static ProjectileRay castTowards(Entity shooter, Vec3 origin, Vec3 target, double speed) {
      return castTowards(shooter, origin, target, speed, 0.0, 0.0);
   }

   public static ProjectileRay castFrom(LivingEntity shooter, double maxDistance, double speed, double drop, double radius, float stray) {
      Vec3 origin = Vectors.getPosition(shooter, 1.0F).addVector(0.0, shooter.getEyeHeight(), 0.0);
      Vec3 target = Vectors.add(origin, Vectors.multiply(getLookVec(shooter, stray), maxDistance));
      return castTowards(shooter, origin, target, speed, drop, radius);
   }

   public static ProjectileRay castFrom(LivingEntity shooter, double maxDistance, double speed, double radius, float stray) {
      return castFrom(shooter, maxDistance, speed, 0.0, radius, stray);
   }

   private static Vec3 getLookVec(Entity entity, float stray) {
      if (stray == 0.0F) {
         return entity.getLookVec();
      }

      float yaw = (float)(entity.rotationYaw + stray * (Math.random() * 2.0 - 1.0));
      float pitch = (float)(entity.rotationPitch + stray * (Math.random() * 2.0 - 1.0));
      return Vectors.fromPitchYaw(pitch, yaw);
   }

   private static ProjectileTarget computeHitTarget(Level world, Vec3 origin, Vec3 target) {
      MovingObjectPosition mop = Raytrace.rayTraceBlocks(world, origin, target, 0);
      return mop != null && mop.typeOfHit == MovingObjectType.BLOCK ? new ProjectileTarget(mop) : new ProjectileTarget(target, null, 0);
   }

   public Vec3 getOrigin() {
      return this.origin;
   }

   public ProjectileTarget getTarget() {
      return this.target;
   }

   public Entity getShooter() {
      return this.shooter;
   }

   public double getStartTime() {
      return this.startTime;
   }

   public double getDuration() {
      return this.duration;
   }

   public double getDrop() {
      return this.drop;
   }

   public double getRadius() {
      return this.radius;
   }

   public int getTrailLength() {
      return this.trailLength;
   }

   public ProjectileRay setTrailLength(int trailLength) {
      this.trailLength = trailLength;
      return this;
   }

   public boolean isPiercing() {
      return this.piercing;
   }

   public ProjectileRay setPiercing(boolean piercing) {
      this.piercing = piercing;
      return this;
   }

   @SideOnly(Side.CLIENT)
   public void setClientOffset(Vec3 offset) {
      this.originClient = offset;
   }

   @SideOnly(Side.CLIENT)
   public void addClientOffset(Vec3 offset) {
      if (this.originClient == null) {
         this.originClient = this.origin;
      }

      this.originClient = Vectors.add(this.originClient, offset);
   }

   @SideOnly(Side.CLIENT)
   public Vec3 getOffsetClientPosition(double offset) {
      return this.getOffsetPosition(this.originClient != null ? this.originClient : this.origin, offset, ClientRenderHandler.renderTick);
   }

   public Vec3 getOffsetPosition(double offset, float partialTicks) {
      return this.getOffsetPosition(this.origin, offset, partialTicks);
   }

   public Vec3 getOffsetPosition(double offset) {
      return this.getOffsetPosition(offset, 1.0F);
   }

   public Vec3 getOffsetPosition(Vec3 origin, double offset, float partialTicks) {
      double max = this.duration;
      double p = this.progress;
      if (partialTicks != 1.0F) {
         p = FiskMath.lerp(this.prevProgress, this.progress, partialTicks);
      }

      if (this.maxProgress != null) {
         max = this.maxProgress;
      }

      double t = Mth.clamp_double(p + offset, 0.0, max);
      double d = t / this.duration;
      double x = origin.xCoord + (this.target.xCoord - origin.xCoord) * d;
      double y = origin.yCoord + (this.target.yCoord - origin.yCoord) * d;
      double z = origin.zCoord + (this.target.zCoord - origin.zCoord) * d;
      if (this.drop != 0.0) {
         y -= this.drop * t * t / 2.0;
      }

      return Vec3.createVectorHelper(x, y, z);
   }
}

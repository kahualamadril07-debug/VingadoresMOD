package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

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
      ProjectileTarget hitTarget = computeHitTarget(shooter.field_70170_p, origin, target);
      double distance = origin.func_72438_d(hitTarget);
      double startTime = shooter.field_70170_p.func_82737_E();
      double duration = distance / speed;
      return new ProjectileRay(shooter, origin, hitTarget, startTime, duration, drop, radius);
   }

   public static ProjectileRay castTowards(Entity shooter, Vec3 origin, Vec3 target, double speed) {
      return castTowards(shooter, origin, target, speed, 0.0, 0.0);
   }

   public static ProjectileRay castFrom(EntityLivingBase shooter, double maxDistance, double speed, double drop, double radius, float stray) {
      Vec3 origin = Vectors.getPosition(shooter, 1.0F).func_72441_c(0.0, shooter.func_70047_e(), 0.0);
      Vec3 target = Vectors.add(origin, Vectors.multiply(getLookVec(shooter, stray), maxDistance));
      return castTowards(shooter, origin, target, speed, drop, radius);
   }

   public static ProjectileRay castFrom(EntityLivingBase shooter, double maxDistance, double speed, double radius, float stray) {
      return castFrom(shooter, maxDistance, speed, 0.0, radius, stray);
   }

   private static Vec3 getLookVec(Entity entity, float stray) {
      if (stray == 0.0F) {
         return entity.func_70040_Z();
      }

      float yaw = (float)(entity.field_70177_z + stray * (Math.random() * 2.0 - 1.0));
      float pitch = (float)(entity.field_70125_A + stray * (Math.random() * 2.0 - 1.0));
      return Vectors.fromPitchYaw(pitch, yaw);
   }

   private static ProjectileTarget computeHitTarget(World world, Vec3 origin, Vec3 target) {
      MovingObjectPosition mop = Raytrace.rayTraceBlocks(world, origin, target, 0);
      return mop != null && mop.field_72313_a == MovingObjectType.BLOCK ? new ProjectileTarget(mop) : new ProjectileTarget(target, null, 0);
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

      double t = MathHelper.func_151237_a(p + offset, 0.0, max);
      double d = t / this.duration;
      double x = origin.field_72450_a + (this.target.field_72450_a - origin.field_72450_a) * d;
      double y = origin.field_72448_b + (this.target.field_72448_b - origin.field_72448_b) * d;
      double z = origin.field_72449_c + (this.target.field_72449_c - origin.field_72449_c) * d;
      if (this.drop != 0.0) {
         y -= this.drop * t * t / 2.0;
      }

      return Vec3.func_72443_a(x, y, z);
   }
}

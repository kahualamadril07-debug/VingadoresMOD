package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;

/** Port fiel de TrackingProjectile (1.7.10): projétil rastreado com render type — render na fase 4. */
public class TrackingProjectile extends Projectile {
   private final ProjectileRenderType renderType;
   private AABB bounds;
   public Object clientData;
   public byte[] data;

   public TrackingProjectile(short id, ProjectileRay ray, ProjectileRenderType renderType, byte[] data) {
      super(id, ray);
      this.renderType = renderType;
      this.data = data;
   }

   public ProjectileRenderType getRenderType() {
      return this.renderType;
   }

   // fiel: bounds de render (fase 4)
   public AABB computeRenderBounds() {
      if (this.bounds == null) {
         this.bounds = Vectors.aabb(this.ray.getOrigin(), this.ray.getTarget().toVec3());
      }

      return this.bounds;
   }

   // fiel: brilho de render (fase 4)
   public int getBrightnessForRender(Level world) {
      Vec3 v = this.ray.getOffsetPosition(0.0);
      int x = Mth.floor(v.x);
      int z = Mth.floor(v.z);
      return world.hasChunkAt(new net.minecraft.core.BlockPos(x, 0, z)) ? world.getBrightness(net.minecraft.world.level.LightLayer.SKY, new net.minecraft.core.BlockPos(x, Mth.floor(v.y), z)) : 0;
   }

   // fiel: fade do rastro (fase 4)
   public double getTrailFade() {
      return 1.0
         - Math.max(
               SHRenderHelper.interpolate(this.ray.progress, this.ray.prevProgress)
                  - (this.ray.maxProgress != null ? this.ray.maxProgress : this.ray.getDuration()),
               0.0
            )
            / this.ray.getTrailLength();
   }
}

package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class TrackingProjectile extends Projectile {
   private final ProjectileRenderType renderType;
   private AABB bounds;
   @SideOnly(Side.CLIENT)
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

   @SideOnly(Side.CLIENT)
   public AABB computeRenderBounds() {
      if (this.bounds == null) {
         this.bounds = Vectors.aabb(this.ray.getOrigin(), this.ray.getTarget());
      }

      return this.bounds;
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(Level world) {
      Vec3 v = this.ray.getOffsetPosition(0.0);
      int x = Mth.floor_double(v.xCoord);
      int z = Mth.floor_double(v.zCoord);
      return world.blockExists(x, 0, z) ? world.getLightBrightnessForSkyBlocks(x, Mth.floor_double(v.yCoord), z, 0) : 0;
   }

   @SideOnly(Side.CLIENT)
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

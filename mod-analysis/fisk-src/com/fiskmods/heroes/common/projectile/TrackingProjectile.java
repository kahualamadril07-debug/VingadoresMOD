package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TrackingProjectile extends Projectile {
   private final ProjectileRenderType renderType;
   private AxisAlignedBB bounds;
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
   public AxisAlignedBB computeRenderBounds() {
      if (this.bounds == null) {
         this.bounds = Vectors.aabb(this.ray.getOrigin(), this.ray.getTarget());
      }

      return this.bounds;
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(World world) {
      Vec3 v = this.ray.getOffsetPosition(0.0);
      int x = MathHelper.func_76128_c(v.field_72450_a);
      int z = MathHelper.func_76128_c(v.field_72449_c);
      return world.func_72899_e(x, 0, z) ? world.func_72802_i(x, MathHelper.func_76128_c(v.field_72448_b), z, 0) : 0;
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

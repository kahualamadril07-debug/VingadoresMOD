package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import javax.vecmath.Point3f;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ProjectileTrail {
   public final Vec3 origin;
   public final Vec3 target;
   public final Point3f[][] vertices;
   public final int maxDuration;
   private AxisAlignedBB bounds;
   private int duration;

   public ProjectileTrail(Vec3 origin, Vec3 target, Point3f[][] vertices, int maxDuration) {
      this.origin = origin;
      this.target = target;
      this.vertices = vertices;
      this.maxDuration = maxDuration;
   }

   public boolean tick() {
      return ++this.duration > this.maxDuration;
   }

   @SideOnly(Side.CLIENT)
   public float getProgress() {
      return (this.duration + FiskHeroes.proxy.getRenderTick()) / this.maxDuration;
   }

   @SideOnly(Side.CLIENT)
   public AxisAlignedBB computeRenderBounds() {
      if (this.bounds == null) {
         this.bounds = Vectors.aabb(this.origin, this.target);
      }

      return this.bounds;
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(World world, Vec3 v) {
      int x = MathHelper.func_76128_c(v.field_72450_a);
      int z = MathHelper.func_76128_c(v.field_72449_c);
      return world.func_72899_e(x, 0, z) ? world.func_72802_i(x, MathHelper.func_76128_c(v.field_72448_b), z, 0) : 0;
   }
}

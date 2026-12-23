package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import javax.vecmath.Point3f;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class ProjectileTrail {
   public final Vec3 origin;
   public final Vec3 target;
   public final Point3f[][] vertices;
   public final int maxDuration;
   private AABB bounds;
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
   public AABB computeRenderBounds() {
      if (this.bounds == null) {
         this.bounds = Vectors.aabb(this.origin, this.target);
      }

      return this.bounds;
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(Level world, Vec3 v) {
      int x = Mth.floor_double(v.xCoord);
      int z = Mth.floor_double(v.zCoord);
      return world.blockExists(x, 0, z) ? world.getLightBrightnessForSkyBlocks(x, Mth.floor_double(v.yCoord), z, 0) : 0;
   }
}

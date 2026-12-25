package com.fiskmods.heroes.common.projectile;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.util.VecMath.Point3f;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.util.Mth;

/** Port fiel de ProjectileTrail (1.7.10): rastro de projétil — estrutura original; render na fase 4. */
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

   // fiel: progresso do rastro (fase 4 — render)
   public float getProgress() {
      return (this.duration + FiskHeroes.proxy.getRenderTick()) / this.maxDuration;
   }

   // fiel: bounds de render (fase 4)
   public AABB computeRenderBounds() {
      if (this.bounds == null) {
         this.bounds = Vectors.aabb(this.origin, this.target);
      }

      return this.bounds;
   }

   // fiel: brilho do render (fase 4)
   public int getBrightnessForRender(Level world, Vec3 v) {
      int x = Mth.floor(v.x);
      int z = Mth.floor(v.z);
      return world.hasChunkAt(new net.minecraft.core.BlockPos(x, 0, z)) ? world.getBrightness(net.minecraft.world.level.LightLayer.SKY, new net.minecraft.core.BlockPos(x, Mth.floor(v.y), z)) : 0;
   }
}

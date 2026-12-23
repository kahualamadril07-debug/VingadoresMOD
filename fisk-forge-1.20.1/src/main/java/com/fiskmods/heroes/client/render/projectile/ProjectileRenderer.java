package com.fiskmods.heroes.client.render.projectile;

import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public interface ProjectileRenderer {
   void render(TrackingProjectile var1, double var2, double var4, double var6, float var8);

   void offset(
      TrackingProjectile var1,
      LivingEntity var2,
      Matrix var3,
      ModelBiped var4,
      Vec3 var5,
      double var6,
      float var8,
      float var9,
      float var10,
      float var11,
      boolean var12,
      boolean var13
   );

   default ProjectileRenderLayer getRenderLayer() {
      return ProjectileRenderLayers.DEFAULT;
   }
}

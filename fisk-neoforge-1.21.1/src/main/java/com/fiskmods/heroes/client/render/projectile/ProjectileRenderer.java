package com.fiskmods.heroes.client.render.projectile;

import com.fiskmods.heroes.common.projectile.TrackingProjectile;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de ProjectileRenderer (1.7.10): desenho dos projéteis rastreados.
 * NOTA (1.21.1): o render recebe a PoseStack do estágio de mundo (o pipeline atual
 * não tem o GL imediato do original) e o offset perde a Matrix utilitária do mod —
 * entra com RenderPropParticles no lote render hero.
 */
public interface ProjectileRenderer {
   void render(TrackingProjectile var1, PoseStack var2, double var3, double var5, double var7, float var9);

   void offset(
      TrackingProjectile var1,
      LivingEntity var2,
      HumanoidModel<?> var4,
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

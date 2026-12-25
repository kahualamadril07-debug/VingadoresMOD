package com.fiskmods.heroes.client.render.projectile;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.projectile.TrackingProjectile;

/**
 * Port fiel de ProjectileRenderLayers (1.7.10): camadas de estado de render.
 * NOTA (1.21.1): shadeModel/alphaFunc/lighting do GL imediato não têm equivalente
 * direto no pipeline atual — os equivalentes RenderSystem são usados e o restante
 * fica registrado para o lote de render definitivo (projéteis por material).
 */
public enum ProjectileRenderLayers implements ProjectileRenderLayer {
   DEFAULT {
      @Override
      public void setupRenderLayer() {
      }

      @Override
      public void cleanRenderLayer() {
      }
   },
   LASER {
      @Override
      public void setupRenderLayer() {
         RenderSystem.enableBlend();
         RenderSystem.disableCull();
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         RenderSystem.blendFunc(770, 32772); // fiel: glBlendFunc(SRC_ALPHA, SRC_ALPHA_SATURATE)
      }

      @Override
      public void cleanRenderLayer() {
         RenderSystem.disableBlend();
         RenderSystem.blendFunc(770, 771);
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
         RenderSystem.enableCull();
      }
   },
   SHADING {
      @Override
      public void setupRenderLayer() {
         // NOTA (1.21.1): RenderHelper.enableStandardItemLighting/assistant clear não
         // existem no pipeline novo — shading por material no lote render definitivo.
      }

      @Override
      public void cleanRenderLayer() {
         // NOTA (1.21.1): ver setupRenderLayer
      }

      @Override
      public void setup(Level world, TrackingProjectile projectile) {
         // NOTA (1.21.1): brilho por projétil via lightmap direto (OpenGlHelper) sai
         // com os shaders de projétil do lote render definitivo.
         super.setup(world, projectile);
      }
   };

   ProjectileRenderLayers() {
   }
}

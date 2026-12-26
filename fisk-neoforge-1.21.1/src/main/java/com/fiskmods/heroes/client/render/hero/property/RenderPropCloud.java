// Port fiel do original 1.7.10 (Fase 6g) - nuvem de particulas ao se mover.
// NOTA (lote json/cloud): o loop de spawn (EntitySHCloudSmokeFX com
// cloud.color) entra com o JsonCloud completo + o caminho de spawn com
// SpriteSet do lote de particulas; holder/Effect/load fieis desde ja.
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.Phase;
import com.fiskmods.heroes.common.hero.HeroIteration;
import net.minecraft.world.entity.LivingEntity;

public class RenderPropCloud extends AbstractRenderPropCloud {

   public RenderPropCloud() {
   }

   @Override
   void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      if (phase == Phase.END && this.cloudHolder != null && (slot < 0 || slot == iter.hero.getCorePieceOfSet()) && this.isActive(entity)) {
         // NOTA (lote json/cloud): spawn do EntitySHCloudSmokeFX (cloud.color,
         // spread/thickness do original) quando o JsonCloud completo entrar.
      }
   }

   public static class Effect extends AbstractRenderPropCloud.Effect<RenderPropCloud> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropCloud();
      }
   }
}

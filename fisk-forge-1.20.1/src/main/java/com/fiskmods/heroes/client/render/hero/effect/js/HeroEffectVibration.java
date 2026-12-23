package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.List;
import net.minecraft.world.entity.Entity;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectVibration extends AbstractHeroEffectOverlay {
   public HeroEffectVibration() {
   }

   protected HeroEffectVibration.Renderer createRenderer(List<HeroEffectRenderer> wrapped, boolean last) {
      return new HeroEffectVibration.Renderer(wrapped, last);
   }

   private static class Renderer extends AbstractHeroEffectOverlay.Renderer {
      public Renderer(List<HeroEffectRenderer> wrapped, boolean last) {
         super(wrapped, last);
      }

      @Override
      protected void renderInternal(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, Runnable runnable) {
         if (renderer.isPassTextured(pass)) {
            int q = 2;
            int layers = 10 * q;
            float smear = 0.03F / q;
            float spread = 0.075F;
            float a = 1.0F / layers;
            float t = 18.0F;
            float ticks = entity.ticksExisted + ClientRenderHandler.renderTick;
            if (pass == 1) {
               smear /= 2.0F;
               layers *= 3;
               a = (float)(a * 1.2);
            }

            this.pushTexture();
            renderer.bindDefaultTexture(pass);
            GL11.glDepthMask(false);
            SHRenderHelper.setAlpha(a);

            for (int i = 0; i < layers; i++) {
               double d = Math.sin((ticks - i * smear) * t) * spread;
               double d1 = Math.cos((ticks - i * smear) * t * 2.0F) * spread;
               GL11.glPushMatrix();
               GL11.glTranslated(pass == 1 ? d * 1.5 : d, 0.0, -d1 / 2.0);
               runnable.run();
               GL11.glPopMatrix();
            }

            SHRenderHelper.setAlpha(1.0F);
            GL11.glDepthMask(true);
            this.popTexture();
         }
      }
   }
}

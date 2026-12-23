package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.List;
import net.minecraft.world.entity.Entity;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectMetalHeat extends AbstractHeroEffectOverlay {
   public final MultiTexture texture = MultiTexture.empty();
   public final CachedColor color = new CachedColor().set(16760703);
   public float opacity = 1.0F;

   public HeroEffectMetalHeat() {
   }

   @Override
   public void render() {
      if (this.opacity > 0.0F) {
         super.render();
      }
   }

   protected HeroEffectMetalHeat.Renderer createRenderer(List<HeroEffectRenderer> wrapped, boolean last) {
      return new HeroEffectMetalHeat.Renderer(wrapped, last, this.texture, this.color, this.opacity);
   }

   private static class Renderer extends AbstractHeroEffectOverlay.Renderer {
      private final MultiTexture texture;
      private final CachedColor color;
      private final float opacity;

      public Renderer(List<HeroEffectRenderer> wrapped, boolean last, MultiTexture texture, CachedColor color, float opacity) {
         super(wrapped, last);
         this.texture = MultiTexture.copy(texture);
         this.color = new CachedColor(color);
         this.opacity = opacity;
      }

      @Override
      protected void renderInternal(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, Runnable runnable) {
         if (pass == 1) {
            renderer.bindTexture(entity, this.texture, 0);
            GL11.glDepthMask(false);
            GL11.glDepthFunc(514);
            GL11.glBlendFunc(770, 32772);
            SHRenderHelper.setGlColor(this.color.getRGB(), this.opacity);
            runnable.run();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glBlendFunc(770, 771);
            GL11.glDepthFunc(515);
            GL11.glDepthMask(true);
         }
      }
   }
}

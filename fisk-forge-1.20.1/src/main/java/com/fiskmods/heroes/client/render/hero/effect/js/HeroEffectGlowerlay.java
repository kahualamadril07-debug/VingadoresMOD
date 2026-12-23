package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.List;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.Render;
import com.fiskmods.heroes.client.compat.RenderManager;
import com.fiskmods.heroes.client.compat.RenderPlayer;
import net.minecraft.world.entity.Entity;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectGlowerlay extends AbstractHeroEffectOverlay {
   public CachedColor color = new CachedColor();
   public float opacity = 1.0F;

   public HeroEffectGlowerlay() {
   }

   @Override
   public void render() {
      if (this.opacity > 0.0F) {
         super.render();
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   protected HeroEffectGlowerlay.Renderer createRenderer(List<HeroEffectRenderer> wrapped, boolean last) {
      return new HeroEffectGlowerlay.Renderer(wrapped, last, this.color, this.opacity);
   }

   private static class Renderer extends AbstractHeroEffectOverlay.Renderer {
      private final CachedColor color;
      private final float opacity;

      public Renderer(List<HeroEffectRenderer> wrapped, boolean last, CachedColor color, float opacity) {
         super(wrapped, last);
         this.color = new CachedColor(color);
         this.opacity = opacity;
      }

      @Override
      protected void renderInternal(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, Runnable runnable) {
         if (pass == 1) {
            renderer.bindDefaultTexture(0);
            GL11.glDepthMask(false);
            GL11.glDepthFunc(514);
            GL11.glDisable(3553);
            SHRenderHelper.setGlColor(this.color.getRGB(), this.opacity);
            runnable.run();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3553);
            GL11.glDepthFunc(515);
            GL11.glDepthMask(true);
         }
      }

      @Override
      protected void renderPart(
         HeroRendererJS renderer,
         ModelBipedMultiLayer model,
         Entity entity,
         int pass,
         float f,
         float f1,
         float f2,
         float f3,
         float f4,
         float scale,
         boolean hand,
         SlotType slot,
         Runnable runnable
      ) {
         super.renderPart(renderer, model, entity, pass, f, f1, f2, f3, f4, scale, hand, slot, runnable);
         Render render = RenderManager.instance.getEntityRenderObject(entity);
         if (render instanceof RenderPlayer) {
            if (hand) {
               ((RenderPlayer)render).modelBipedMain.bipedRightArm.render(scale);
            } else {
               HumanoidModel biped = ((RenderPlayer)render).modelBipedMain;
               renderer.setupRenderLayers(biped, model.armorSlot);
               biped.render(entity, f, f1, f2, f3, f4, scale);
               biped.bipedHead.showModel = true;
               biped.bipedHeadwear.showModel = true;
               biped.bipedBody.showModel = true;
               biped.bipedRightArm.showModel = true;
               biped.bipedLeftArm.showModel = true;
               biped.bipedRightLeg.showModel = true;
               biped.bipedLeftLeg.showModel = true;
            }
         }
      }
   }
}

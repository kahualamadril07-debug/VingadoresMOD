package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.item.ModelRetractableShield;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.client.compat.util.vector.Point2f;
import net.minecraft.world.entity.Entity;

public class HeroEffectShield extends AbstractHeroEffectPositioned {
   private static final ModelRetractableShield MODEL = new ModelRetractableShield(2, 6, 2);
   private static final ModelRetractableShield MODEL_LARGE = new ModelRetractableShield(3, 11, 6);
   public final MultiTexture texture = MultiTexture.undefined();
   private final Point2f curve = new Point2f();
   @Accessor.Desc("How unfolded this shield is.")
   public float unfold = 1.0F;
   public float opacity = 1.0F;
   @Accessor.Desc(
      "Whether or not to use the \"large\" shield texture layout.\nIf true, the shield will be 14x22 pixels on a 32x32 texture file.\nIf false, the shield will be 10x12 pixels on 32x16 texture file."
   )
   public boolean large;

   public HeroEffectShield() {
      super(BodyPart.RIGHT_ARM);
   }

   @Accessor.ParamNames({"x", "y"})
   @Accessor.ParamDescs({"The angle by which to curve this shield around the X-axis", "The angle by which to curve this shield around the Y-axis"})
   @Accessor.Desc("Sets the cumulative angles of the curve of this shield to the specified angles in degrees.")
   public HeroEffectJS setCurve(float x, float y) {
      this.curve.set((float)Math.toRadians(x), (float)Math.toRadians(y));
      return this;
   }

   @Override
   public void render() {
      if (this.unfold > 0.0F && this.opacity > 0.0F) {
         super.render();
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectShield.Renderer(this);
   }

   private static class Renderer extends AbstractHeroEffectPositioned.Renderer {
      private final MultiTexture texture;
      private final Point2f curve;
      private final float unfold;
      private final float opacity;
      private final boolean large;

      public Renderer(HeroEffectShield effect) {
         super(effect);
         this.texture = MultiTexture.copy(effect.texture);
         this.curve = new Point2f(effect.curve);
         this.unfold = effect.unfold;
         this.opacity = effect.opacity;
         this.large = effect.large;
      }

      @Override
      protected boolean canRenderPass(int pass) {
         return !HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass);
      }

      @Override
      protected void render(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, float scale, boolean hand) {
         this.pushCull(true);
         this.pushAlpha(this.opacity, true, true);
         this.pushTexture();
         renderer.bindTexture(entity, this.texture, pass);
         super.renderAll(
            model,
            entity,
            pass,
            scale,
            hand,
            mirrored -> (this.large ? HeroEffectShield.MODEL_LARGE : HeroEffectShield.MODEL).render(this.unfold, this.curve.x, this.curve.y, scale)
         );
         this.popTexture();
         this.popAlpha();
         this.popCull();
      }
   }
}

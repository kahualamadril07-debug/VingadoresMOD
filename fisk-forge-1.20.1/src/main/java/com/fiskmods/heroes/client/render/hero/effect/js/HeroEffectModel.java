package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ModelHolder;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.world.level.entity.Entity;

public class HeroEffectModel extends AbstractHeroEffectPositioned {
   private ModelHolder modelHolder;
   public float opacity = 1.0F;

   public HeroEffectModel() {
      super(BodyPart.BODY);
   }

   @Accessor.ParamNames("model")
   @Accessor.ParamDescs("The model resource object")
   @Accessor.Desc("Sets the model to render.")
   public HeroEffectJS setModel(ModelHolder obj) {
      this.modelHolder = obj;
      return this;
   }

   @Override
   public void render() {
      if (this.opacity > 0.0F && this.modelHolder != null && HolderAccess.getModel(this.modelHolder) != null) {
         super.render();
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectModel.Renderer(this);
   }

   private static class Renderer extends AbstractHeroEffectPositioned.Renderer {
      private final ModelHolder modelHolder;
      private final float opacity;

      public Renderer(HeroEffectModel effect) {
         super(effect);
         this.modelHolder = new ModelHolder(effect.modelHolder);
         this.opacity = effect.opacity;
      }

      @Override
      protected boolean canRenderPass(int pass) {
         return !HeroRenderer.Pass.isTexturePass(pass) || this.modelHolder.texture.hasTexture(pass);
      }

      @Override
      protected AbstractHeroEffectPositioned.MirrorScalingMode getMirrorMode() {
         return HolderAccess.shouldMirror(this.modelHolder)
            ? AbstractHeroEffectPositioned.MirrorScalingMode.NONE
            : AbstractHeroEffectPositioned.MirrorScalingMode.ROTATED;
      }

      @Override
      protected void render(HeroRendererJS renderer, ModelBipedMultiLayer model, Entity entity, int pass, float scale, boolean hand) {
         this.pushAlpha(this.opacity, true, true);
         this.pushTexture();
         renderer.bindTexture(entity, this.modelHolder.texture, pass);
         this.renderAll(model, entity, pass, scale, hand, mirrored -> {
            HolderAccess.primeAndApply(this.modelHolder, entity);
            HolderAccess.render(this.modelHolder, mirrored, scale);
         });
         this.popTexture();
         this.popAlpha();
      }
   }
}

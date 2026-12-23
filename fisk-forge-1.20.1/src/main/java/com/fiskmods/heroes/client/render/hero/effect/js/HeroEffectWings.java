package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.DefaultWingAnimation;
import com.fiskmods.heroes.client.WingPair;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.ModelFalconWings;
import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.WingAnimationHolder;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.FiskMath;
import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectWings extends HeroEffectJS {
   private ModelFalconWings modelWings;
   private WingAnimationHolder animation;
   public final MultiTexture texture = MultiTexture.undefined();
   public final AnchorHolder anchor = new AnchorHolder(BodyPart.BODY);
   @Accessor.Desc("How unfolded these wings are.")
   public float unfold = 1.0F;
   @Accessor.Desc("How unfolded the right wing is when used as a shield.")
   public float shieldUnfold;
   public float opacity = 1.0F;
   private float yOffset;

   public HeroEffectWings() {
   }

   @Accessor.ParamNames("yOffset")
   @Accessor.Desc("Sets how far down the rotation point of each wing is, in pixels.\n\nCan only be invoked during the init() phase.")
   public HeroEffectJS setYOffset(float yOffset) {
      this.assertInit("setYOffset");
      this.yOffset = yOffset;
      return this;
   }

   @Accessor.ParamNames("key")
   @Accessor.ParamDescs("The namespaced path key corresponding to the animation file to be bound")
   @Accessor.Desc("Constructs and binds a new wing animation to this effect.\n\nCan only be invoked during the init() phase.")
   public WingAnimationHolder bindAnimation(String key) {
      this.assertInit("bindAnimation");
      return this.animation = new WingAnimationHolder(key);
   }

   @Override
   public void render() {
      if (this.opacity > 0.0F) {
         super.render();
      }
   }

   @Override
   protected void load(IResourceManager manager) throws IOException {
      this.modelWings = new ModelFalconWings(this.yOffset);
      if (this.animation != null) {
         HolderAccess.load(this.animation, manager);
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectWings.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      private final ModelFalconWings modelWings;
      private final WingAnimationHolder animation;
      private final MultiTexture texture;
      private final AnchorHolder anchor;
      private final float unfold;
      private final float shieldUnfold;
      private final float opacity;

      public Renderer(HeroEffectWings effect) {
         this.modelWings = effect.modelWings;
         this.animation = effect.animation;
         this.texture = MultiTexture.copy(effect.texture);
         this.anchor = new AnchorHolder(effect.anchor);
         this.unfold = effect.unfold;
         this.shieldUnfold = effect.shieldUnfold;
         this.opacity = effect.opacity;
      }

      @Override
      public void render(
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
         if (!HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass)) {
            if (!hand || this.anchor.is(BodyPart.RIGHT_ARM)) {
               this.pushAlpha(this.opacity, true, true);
               this.renderNormal(renderer, model, entity, pass, f, f1, f2, f3, f4, scale, hand, slot, runnable);
               this.popAlpha();
            } else if (this.anchor.is(BodyPart.BODY)) {
               this.pushAlpha(this.opacity, true, true);
               this.renderFirstPerson(renderer, model, entity, pass, f, f1, f2, f3, f4, scale, hand, slot, runnable);
               this.popAlpha();
            }
         }
      }

      private void renderFirstPerson(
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
         model.renderParts(entity, model.bipedRightArm, 0.0625F, anim -> {
            this.modelWings.resetAngles();
            this.modelWings.right[0].rotationPointX += 12.0F;
            this.modelWings.right[0].rotationPointY -= 3.0F;
            this.modelWings.right[0].rotationPointZ += 2.0F;
            if (this.shieldUnfold > 0.0F) {
               float shield = 1.0F - FiskMath.curve(this.shieldUnfold);

               for (int i = 0; i < 8; i++) {
                  for (int j = 0; j < 2; j++) {
                     this.modelWings.right[i + 8 * j].rotateAngleX *= shield;
                     this.modelWings.right[i + 8 * j].rotateAngleY *= shield;
                     this.modelWings.right[i + 8 * j].rotateAngleZ *= shield;
                  }

                  this.modelWings.right[i + 8].rotationPointY += 4.0F * (1.0F - shield);
               }

               shield = 1.0F - shield;
               this.modelWings.right[0].rotateAngleZ += (shield - shield * shield) * 3.0F;
               this.modelWings.right[3].rotateAngleY -= 0.1F * shield;
               this.modelWings.right[4].rotateAngleY -= 0.3F * shield;
               this.modelWings.right[5].rotateAngleY -= 0.2F * shield;
               this.modelWings.right[6].rotateAngleY -= 0.1F * shield;
               this.modelWings.right[7].rotateAngleY -= 0.1F * shield;
            }

            this.pushTexture();
            renderer.bindTexture(entity, this.texture, pass);
            GL11.glPushMatrix();
            model.bipedRightArm.postRender(0.0625F);
            GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            this.modelWings.render(0, 1.0F + this.shieldUnfold * 0.5F, 0.0625F);
            GL11.glPopMatrix();
            this.popTexture();
         });
      }

      private void renderNormal(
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
         model.renderParts(entity, this.anchor, false, scale, (anim, postRender) -> {
            float s = 1.0F + this.unfold * 0.5F;
            WingPair pair = new WingPair();
            if (this.animation != null && HolderAccess.get(this.animation) != null) {
               HolderAccess.primeAndApply(this.animation, entity, pair);
            } else {
               DefaultWingAnimation.apply(entity, pair, this.unfold);
            }

            this.pushTexture();
            renderer.bindTexture(entity, this.texture, pass);
            HolderAccess.primeAndApply(this.anchor, entity);
            this.modelWings.setAngles(entity, pair, this.unfold, this.shieldUnfold);
            GL11.glPushMatrix();
            postRender.run();
            HolderAccess.postRender(this.anchor, false, scale);
            this.modelWings.render(1, s, scale);
            this.modelWings.render(0, Math.max(s, 1.0F + this.shieldUnfold * 0.5F), scale);
            GL11.glPopMatrix();
            this.popTexture();
         });
      }

      @Override
      protected boolean shouldIgnoreAnchorFP() {
         return this.anchor.shouldIgnoreAnchor();
      }
   }
}

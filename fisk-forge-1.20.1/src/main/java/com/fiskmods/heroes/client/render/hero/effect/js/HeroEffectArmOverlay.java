package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.client.compat.util.vector.Point3f;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.world.entity.Entity;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectArmOverlay extends HeroEffectJS {
   public final MultiTexture texture = MultiTexture.undefined();
   private HeroEffectArmOverlay.RenderSide renderSide = HeroEffectArmOverlay.RenderSide.RIGHT;
   private final Point3f offset = new Point3f();
   private final Point3f rotation = new Point3f();
   @Accessor.Desc(
      "How far extended this overlay is. More specifically, as 'progress' approaches 1.0, the offset and rotation of the effect approaches those set by the setOffset() and setRotation() functions."
   )
   public float progress = 1.0F;
   public float opacity = 1.0F;

   public HeroEffectArmOverlay() {
   }

   @Accessor.ParamNames("side")
   @Accessor.Desc("Sets the side on which to render this overlay. Accepted values are \"LEFT\", \"RIGHT\", and \"BOTH\".")
   public HeroEffectJS setSide(String s) {
      this.renderSide = s.equals("BOTH")
         ? HeroEffectArmOverlay.RenderSide.BOTH
         : (s.equals("LEFT") ? HeroEffectArmOverlay.RenderSide.LEFT : HeroEffectArmOverlay.RenderSide.RIGHT);
      return this;
   }

   public HeroEffectJS setOffset(float x, float y, float z) {
      this.offset.set(x, y, z);
      return this;
   }

   public HeroEffectJS setRotation(float x, float y, float z) {
      this.rotation.set(x, y, z);
      return this;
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

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectArmOverlay.Renderer(this);
   }

   private enum RenderSide {
      RIGHT,
      LEFT,
      BOTH;

      RenderSide() {
      }

      public boolean hasRight() {
         return this == RIGHT || this == BOTH;
      }

      public boolean hasLeft() {
         return this == LEFT || this == BOTH;
      }
   }

   private static class Renderer extends HeroEffectRenderer {
      private final MultiTexture texture;
      private final HeroEffectArmOverlay.RenderSide renderSide;
      private final Point3f offset;
      private final Point3f rotation;
      private final float progress;
      private final float opacity;

      public Renderer(HeroEffectArmOverlay effect) {
         this.texture = MultiTexture.copy(effect.texture);
         this.renderSide = effect.renderSide;
         this.offset = new Point3f(effect.offset);
         this.rotation = new Point3f(effect.rotation);
         this.progress = effect.progress;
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
         if ((!hand || this.renderSide.hasRight()) && (!HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass))) {
            float mult = this.progress;
            int i = pass == 2 ? 1 : 0;
            if (mult > 0.0F) {
               mult = FiskMath.curve(mult);
            }

            this.pushAlpha(this.opacity, true, true);
            this.pushTexture();
            renderer.bindTexture(entity, this.texture, pass);
            if (this.renderSide.hasRight()) {
               this.renderParts(model, model.bipedRightArm, model.bipedRightArmL2[i], entity, scale, mult, -1);
            }

            if (!hand && this.renderSide.hasLeft()) {
               this.renderParts(model, model.bipedLeftArm, model.bipedLeftArmL2[i], entity, scale, mult, 1);
            }

            this.popTexture();
            this.popAlpha();
         }
      }

      protected void renderParts(ModelBipedMultiLayer model, ModelRenderer r, ModelRenderer l2, Entity entity, float scale, float mult, int mirrorX) {
         model.renderParts(entity, r, scale, anim -> this.render(model, r, l2, entity, scale, mult, mirrorX));
      }

      protected void render(ModelBipedMultiLayer model, ModelRenderer r, ModelRenderer l2, Entity entity, float scale, float mult, int mirrorX) {
         float[] rot = new float[]{r.rotateAngleX, r.rotateAngleY, r.rotateAngleZ};
         float[] pos = new float[]{r.rotationPointX, r.rotationPointY, r.rotationPointZ};
         GL11.glPushMatrix();
         r.postRender(scale);
         r.rotateAngleX = 0.0F;
         r.rotateAngleY = 0.0F;
         r.rotateAngleZ = 0.0F;
         r.setRotationPoint(0.0F, 0.0F, 0.0F);
         ModelBipedMultiLayer.sync(r, l2);
         if (mult > 0.0F) {
            GL11.glTranslatef(this.offset.x * mult * scale * mirrorX, this.offset.y * mult * scale, this.offset.z * mult * scale);
            GL11.glRotatef(mult * this.rotation.z, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(mult * this.rotation.y, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(mult * this.rotation.x, 1.0F, 0.0F, 0.0F);
            float s = 1.0F + mult * 0.01F;
            GL11.glTranslatef(2.0F * scale * mirrorX, 4.0F * scale, 0.0F);
            GL11.glScalef(s, s, s);
            GL11.glTranslatef(-2.0F * scale * mirrorX, -4.0F * scale, 0.0F);
         }

         r.render(scale);
         l2.render(scale);
         GL11.glPopMatrix();
         r.rotateAngleX = rot[0];
         r.rotateAngleY = rot[1];
         r.rotateAngleZ = rot[2];
         r.setRotationPoint(pos[0], pos[1], pos[2]);
         ModelBipedMultiLayer.sync(r, l2);
      }
   }
}

package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.client.compat.util.vector.Point3f;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectOpeningMask extends HeroEffectJS {
   public final MultiTexture texture = MultiTexture.undefined();
   public final AnchorHolder anchor = new AnchorHolder(BodyPart.HEAD);
   private final Point3f offset = new Point3f();
   private final Point3f rotation = new Point3f();
   @Accessor.Desc(
      "How far open this mask is. More specifically, as 'progress' approaches 1.0, the offset and rotation of the effect approaches those set by the setOffset() and setRotation() functions."
   )
   public float progress = 1.0F;
   public float opacity = 1.0F;

   public HeroEffectOpeningMask() {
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
      return new HeroEffectOpeningMask.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      private final MultiTexture texture;
      private final AnchorHolder anchor;
      private final Point3f offset;
      private final Point3f rotation;
      private final float progress;
      private final float opacity;

      public Renderer(HeroEffectOpeningMask effect) {
         this.texture = MultiTexture.copy(effect.texture);
         this.anchor = new AnchorHolder(effect.anchor);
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
         if ((!hand || this.anchor.is(BodyPart.RIGHT_ARM)) && (!HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass))) {
            BodyPart part = HolderAccess.getPart(this.anchor);
            ModelRenderer r = part.getPart(model);
            this.pushAlpha(this.opacity, true, true);
            model.renderParts(entity, r, scale, anim -> {
               ModelRenderer l2 = part.getPartL2(model, pass);
               float[] rot = new float[]{r.rotateAngleX, r.rotateAngleY, r.rotateAngleZ};
               float[] pos = new float[]{r.rotationPointX, r.rotationPointY, r.rotationPointZ};
               float y = 1.0F - Mth.cos((float)(this.progress * Math.PI / 2.0));
               float x = Mth.sin((float)(this.progress * Math.PI / 2.0));
               float s = 1.0F + 0.002F * this.progress;
               this.pushTexture();
               renderer.bindTexture(entity, this.texture, pass);
               HolderAccess.primeAndApply(this.anchor, entity);
               GL11.glPushMatrix();
               r.postRender(scale);
               r.rotateAngleX = 0.0F;
               r.rotateAngleY = 0.0F;
               r.rotateAngleZ = 0.0F;
               r.setRotationPoint(0.0F, 0.0F, 0.0F);
               HolderAccess.postRender(this.anchor, false, scale);
               GL11.glTranslatef(x * this.offset.x * scale, y * this.offset.y * scale, x * this.offset.z * scale);
               GL11.glRotatef(this.progress * this.rotation.z, 0.0F, 0.0F, 1.0F);
               GL11.glRotatef(this.progress * this.rotation.y, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(this.progress * this.rotation.x, 1.0F, 0.0F, 0.0F);
               GL11.glScalef(s, s, s);
               r.render(scale);
               if (l2 != null) {
                  ModelBipedMultiLayer.sync(r, l2);
                  l2.render(scale);
               }

               r.rotateAngleX = rot[0];
               r.rotateAngleY = rot[1];
               r.rotateAngleZ = rot[2];
               r.setRotationPoint(pos[0], pos[1], pos[2]);
               GL11.glPopMatrix();
               if (l2 != null) {
                  ModelBipedMultiLayer.sync(r, l2);
               }

               this.popTexture();
            });
            this.popAlpha();
         }
      }

      @Override
      protected boolean shouldIgnoreAnchorFP() {
         return this.anchor.shouldIgnoreAnchor();
      }
   }
}

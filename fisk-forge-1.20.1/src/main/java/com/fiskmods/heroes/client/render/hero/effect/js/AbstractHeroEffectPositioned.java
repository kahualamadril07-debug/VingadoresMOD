package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.function.Consumer;
import com.fiskmods.heroes.client.compat.util.vector.Point3f;
import net.minecraft.world.entity.Entity;
import com.fiskmods.heroes.client.compat.GL11;

public abstract class AbstractHeroEffectPositioned extends HeroEffectJS {
   public final AnchorHolder anchor;
   protected final Point3f offset = new Point3f();
   protected final Point3f rotation = new Point3f();
   protected final Point3f renderScale = new Point3f();
   protected AbstractHeroEffectPositioned.RotationOrder rotationOrder = AbstractHeroEffectPositioned.RotationOrder.XYZ;
   public boolean mirror;

   protected AbstractHeroEffectPositioned(BodyPart part) {
      this.anchor = new AnchorHolder(part);
   }

   public HeroEffectJS setOffset(float x, float y, float z) {
      this.offset.set(x, y, z);
      return this;
   }

   public HeroEffectJS setRotation(float x, float y, float z) {
      this.rotation.set(x, y, z);
      return this;
   }

   @Accessor.ParamNames("order")
   @Accessor.ParamDescs("The order of axes. Possible values are XYZ and ZYX.")
   @Accessor.Desc("Sets the order in which axes of rotation should be applied.\nDefault: XYZ")
   public HeroEffectJS setRotationOrder(String order) {
      this.rotationOrder = AbstractHeroEffectPositioned.RotationOrder.valueOf(order);
      return this;
   }

   public HeroEffectJS setScale(float x, float y, float z) {
      this.renderScale.set(x, y, z);
      return this;
   }

   public HeroEffectJS setScale(float scale) {
      return this.setScale(scale, scale, scale);
   }

   public enum MirrorScalingMode {
      NONE(scale -> SHRenderHelper.applyScale(scale)),
      SCALED(scale -> GL11.glScalef(-scale.x, scale.y, scale.z)),
      ROTATED(scale -> {
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         SHRenderHelper.applyScale(scale);
      });

      private final Consumer<Point3f> consumer;

      MirrorScalingMode(Consumer<Point3f> c) {
         this.consumer = c;
      }
   }

   protected abstract static class Renderer extends HeroEffectRenderer {
      private final AnchorHolder anchor;
      private final Point3f offset;
      private final Point3f rotation;
      private final Point3f renderScale;
      private final AbstractHeroEffectPositioned.RotationOrder rotationOrder;
      private final boolean mirror;

      public Renderer(AbstractHeroEffectPositioned effect) {
         this.anchor = new AnchorHolder(effect.anchor);
         this.offset = new Point3f(effect.offset);
         this.rotation = new Point3f(effect.rotation);
         this.renderScale = new Point3f(effect.renderScale);
         this.rotationOrder = effect.rotationOrder;
         this.mirror = effect.mirror;
      }

      protected abstract boolean canRenderPass(int var1);

      protected abstract void render(HeroRendererJS var1, ModelBipedMultiLayer var2, Entity var3, int var4, float var5, boolean var6);

      protected AbstractHeroEffectPositioned.MirrorScalingMode getMirrorMode() {
         return AbstractHeroEffectPositioned.MirrorScalingMode.ROTATED;
      }

      protected final void renderAll(ModelBipedMultiLayer model, Entity entity, int pass, float scale, boolean hand, Consumer<Boolean> render) {
         if (!hand && this.mirror && !this.anchor.hasMirror()) {
            model.renderParts(entity, this.anchor, false, scale, (anim, postRender) -> {
               HolderAccess.primeAndApply(this.anchor, entity);
               GL11.glPushMatrix();
               postRender.run();
               GL11.glPushMatrix();
               HolderAccess.postRender(this.anchor, false, scale);
               GL11.glTranslatef(-this.offset.x * scale, this.offset.y * scale, this.offset.z * scale);
               this.rotationOrder.apply(this.rotation, 1.0F, 1.0F, 1.0F);
               SHRenderHelper.applyScale(this.renderScale);
               render.accept(false);
               GL11.glPopMatrix();
               GL11.glPushMatrix();
               HolderAccess.postRender(this.anchor, true, scale);
               GL11.glTranslatef(this.offset.x * scale, this.offset.y * scale, this.offset.z * scale);
               this.rotationOrder.apply(this.rotation, 1.0F, -1.0F, -1.0F);
               this.getMirrorMode().consumer.accept(this.renderScale);
               render.accept(true);
               GL11.glPopMatrix();
               GL11.glPopMatrix();
            });
         } else {
            if (!hand || this.anchor.is(BodyPart.RIGHT_ARM)) {
               model.renderParts(entity, this.anchor, false, scale, (anim, postRender) -> {
                  HolderAccess.primeAndApply(this.anchor, entity);
                  GL11.glPushMatrix();
                  postRender.run();
                  HolderAccess.postRender(this.anchor, false, scale);
                  GL11.glTranslatef(-this.offset.x * scale, this.offset.y * scale, this.offset.z * scale);
                  this.rotationOrder.apply(this.rotation, 1.0F, 1.0F, 1.0F);
                  SHRenderHelper.applyScale(this.renderScale);
                  render.accept(false);
                  GL11.glPopMatrix();
               });
            }

            if (this.mirror && this.anchor.hasMirror() && (!hand || this.anchor.is(BodyPart.LEFT_ARM))) {
               model.renderParts(entity, this.anchor, true, scale, (anim, postRender) -> {
                  HolderAccess.primeAndApply(this.anchor, entity);
                  GL11.glPushMatrix();
                  postRender.run();
                  HolderAccess.postRender(this.anchor, true, scale);
                  GL11.glTranslatef(this.offset.x * scale, this.offset.y * scale, this.offset.z * scale);
                  this.rotationOrder.apply(this.rotation, 1.0F, -1.0F, -1.0F);
                  this.getMirrorMode().consumer.accept(this.renderScale);
                  render.accept(true);
                  GL11.glPopMatrix();
               });
            }
         }
      }

      @Override
      public final void render(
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
         if (this.canRenderPass(pass) && (!hand || this.anchor.is(BodyPart.RIGHT_ARM) || this.mirror && this.anchor.is(BodyPart.LEFT_ARM))) {
            this.render(renderer, model, entity, pass, scale, hand);
         }
      }

      @Override
      protected boolean shouldIgnoreAnchorFP() {
         return this.anchor.shouldIgnoreAnchor();
      }
   }

   public enum RotationOrder {
      XYZ {
         @Override
         public void apply(Point3f p, float x, float y, float z) {
            if (p.x != 0.0F) {
               GL11.glRotatef(p.x * x, 1.0F, 0.0F, 0.0F);
            }

            if (p.y != 0.0F) {
               GL11.glRotatef(p.y * y, 0.0F, 1.0F, 0.0F);
            }

            if (p.z != 0.0F) {
               GL11.glRotatef(p.z * z, 0.0F, 0.0F, 1.0F);
            }
         }
      },
      ZYX {
         @Override
         public void apply(Point3f p, float x, float y, float z) {
            if (p.z != 0.0F) {
               GL11.glRotatef(p.z * z, 0.0F, 0.0F, 1.0F);
            }

            if (p.y != 0.0F) {
               GL11.glRotatef(p.y * y, 0.0F, 1.0F, 0.0F);
            }

            if (p.x != 0.0F) {
               GL11.glRotatef(p.x * x, 1.0F, 0.0F, 0.0F);
            }
         }
      };

      RotationOrder() {
      }

      public abstract void apply(Point3f var1, float var2, float var3, float var4);
   }
}

package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.mapper.Accessor;
import java.io.IOException;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectAntennae extends HeroEffectJS {
   public final AnchorHolder anchor = new AnchorHolder(BodyPart.HEAD);
   private ShapeRenderer antennae;
   @Accessor.Desc("The cumulative angle in degrees that the antennae will bend forward by.")
   public float angle;
   @Accessor.Desc("How far back from the base of the forehead that these antennae will render, in pixels.")
   public float offset;
   public float opacity = 1.0F;
   private int segments = 8;

   public HeroEffectAntennae() {
   }

   @Accessor.ParamNames("segments")
   @Accessor.ParamDescs("The number of segments")
   @Accessor.Desc("Sets how many segments make up these antennae, i.e. how many \"bends\" they will have.\n\nCan only be invoked during the init() phase.")
   public HeroEffectJS setSegments(int segments) {
      this.assertInit("setSegments");
      this.segments = segments;
      return this;
   }

   @Override
   public void render() {
      if (this.opacity > 0.0F && this.antennae != null) {
         super.render();
      }
   }

   @Override
   protected void load(IResourceManager manager) throws IOException {
      if (this.segments > 0) {
         ShapeRenderer[] shapes = new ShapeRenderer[this.segments];
         float a = (float)Math.toRadians(this.angle / this.segments);
         float f = 8.0F / this.segments;

         for (int i = 0; i < this.segments; i++) {
            int texX = 56;
            float texY = 8.0F - f * i;
            shapes[i] = new ShapeRenderer(64, 64);
            shapes[i].startBuildingQuads();
            shapes[i].addVertex(4.0F, -f, 0.0F, texX, texY - f);
            shapes[i].addVertex(4.0F, 0.0F, 0.0F, texX, texY);
            shapes[i].addVertex(-4.0F, 0.0F, 0.0F, texX + 8, texY);
            shapes[i].addVertex(-4.0F, -f, 0.0F, texX + 8, texY - f);
            shapes[i].build();
            shapes[i].rotateAngleX = a;
            if (i > 0) {
               shapes[i].rotationPointY = -f;
               shapes[i - 1].addChild(shapes[i]);
            }
         }

         this.antennae = shapes[0];
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectAntennae.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      private final AnchorHolder anchor;
      private final ShapeRenderer antennae;
      private final float angle;
      private final float offset;
      private final float opacity;

      private Renderer(HeroEffectAntennae effect) {
         this.anchor = new AnchorHolder(effect.anchor);
         this.antennae = effect.antennae;
         this.angle = effect.angle;
         this.offset = effect.offset;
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
         if ((!hand || this.anchor.is(BodyPart.RIGHT_ARM)) && renderer.isPassTextured(pass)) {
            this.pushAlpha(this.opacity, true, true);
            model.renderParts(entity, this.anchor, false, scale, (anim, postRender) -> {
               this.pushTexture();
               renderer.bindDefaultTexture(pass);
               HolderAccess.primeAndApply(this.anchor, entity);
               GL11.glPushMatrix();
               postRender.run();
               HolderAccess.postRender(this.anchor, false, scale);
               GL11.glTranslatef(0.0F, -8.0F * scale, -this.offset * scale);
               this.antennae.render(scale);
               GL11.glPopMatrix();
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

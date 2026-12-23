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

public class HeroEffectEars extends HeroEffectJS {
   private static ShapeRenderer[] rightEar;
   private static ShapeRenderer[] leftEar;
   public final AnchorHolder anchor = new AnchorHolder(BodyPart.HEAD);
   @Accessor.Desc("The angle at which the ears angle outwards, in degrees.")
   public float angle;
   @Accessor.Desc("How far the ears stick into the head.")
   public float inset;
   public float opacity = 1.0F;

   public HeroEffectEars() {
   }

   @Override
   public void render() {
      if (this.opacity > 0.0F && rightEar != null) {
         super.render();
      }
   }

   @Override
   protected void load(IResourceManager manager) throws IOException {
      if (rightEar == null) {
         rightEar = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};
         leftEar = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};

         for (int glint = 0; glint < 2; glint++) {
            int texXR = 24;
            int texYR = 0;
            int texXL = 32;
            int texYL = 0;
            if (glint == 1) {
               texXR = 32;
               texYR = 8;
               texXL = 48;
               texYL = 8;
            }

            rightEar[glint].startBuildingQuads();
            rightEar[glint].addVertex(0.0F, 0.0F, 8.0F, texXR, texYR);
            rightEar[glint].addVertex(0.0F, 8.0F, 8.0F, texXR, texYR + 8);
            rightEar[glint].addVertex(0.0F, 8.0F, 0.0F, texXR + 8, texYR + 8);
            rightEar[glint].addVertex(0.0F, 0.0F, 0.0F, texXR + 8, texYR);
            rightEar[glint].build();
            leftEar[glint].startBuildingQuads();
            leftEar[glint].addVertex(0.0F, 8.0F, 0.0F, texXL, texYL + 8);
            leftEar[glint].addVertex(0.0F, 8.0F, 8.0F, texXL + 8, texYL + 8);
            leftEar[glint].addVertex(0.0F, 0.0F, 8.0F, texXL + 8, texYL);
            leftEar[glint].addVertex(0.0F, 0.0F, 0.0F, texXL, texYL);
            leftEar[glint].build();
         }
      }
   }

   @Override
   protected boolean shouldRenderLast() {
      return this.opacity < 1.0F;
   }

   @Override
   protected HeroEffectRenderer createRenderer() {
      return new HeroEffectEars.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      private final AnchorHolder anchor;
      private final float angle;
      private final float inset;
      private final float opacity;

      public Renderer(HeroEffectEars effect) {
         this.anchor = new AnchorHolder(effect.anchor);
         this.angle = effect.angle;
         this.inset = effect.inset;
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
               int glint = pass == 2 ? 1 : 0;
               this.pushTexture();
               renderer.bindDefaultTexture(pass);
               HolderAccess.primeAndApply(this.anchor, entity);
               GL11.glPushMatrix();
               postRender.run();
               GL11.glPushMatrix();
               HolderAccess.postRender(this.anchor, false, scale);
               GL11.glTranslatef(-0.251F + this.inset, -0.5F, -0.25F);
               GL11.glRotatef(-this.angle, 0.0F, 1.0F, 0.0F);
               HeroEffectEars.rightEar[glint].render(scale);
               GL11.glPopMatrix();
               HolderAccess.postRender(this.anchor, true, scale);
               GL11.glTranslatef(0.251F - this.inset, -0.5F, -0.25F);
               GL11.glRotatef(this.angle, 0.0F, 1.0F, 0.0F);
               HeroEffectEars.leftEar[glint].render(scale);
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

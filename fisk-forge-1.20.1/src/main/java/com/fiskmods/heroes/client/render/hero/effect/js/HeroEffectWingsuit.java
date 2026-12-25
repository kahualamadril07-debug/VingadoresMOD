package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.render.Mocap;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.client.compat.util.vector.Point3f;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.entity.Entity;

public class HeroEffectWingsuit extends HeroEffectJS {
   public final MultiTexture texture = MultiTexture.undefined();
   @Accessor.Desc("How unfolded this wingsuit is.")
   public float unfold = 1.0F;
   public float opacity = 1.0F;

   public HeroEffectWingsuit() {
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
      return new HeroEffectWingsuit.Renderer(this);
   }

   private static class Renderer extends HeroEffectRenderer {
      private final MultiTexture texture;
      private final float unfold;
      private final float opacity;

      public Renderer(HeroEffectWingsuit effect) {
         this.texture = MultiTexture.copy(effect.texture);
         this.unfold = effect.unfold;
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
         if (!hand && (!HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass))) {
            this.pushCull(true);
            this.pushAlpha(this.opacity, true, true);
            this.pushTexture();
            renderer.bindTexture(entity, this.texture, pass);
            model.renderParts(entity, model.bipedBody, scale, anim -> this.renderSuit(model, entity, scale));
            this.popTexture();
            this.popAlpha();
            this.popCull();
         }
      }

      private void renderSuit(ModelBipedMultiLayer model, Entity entity, float scale) {
         Tessellator tessellator = Tessellator.instance;
         ModelRenderer[] arms = new ModelRenderer[]{model.bipedRightArm, model.bipedLeftArm};
         Matrix m = new Matrix();
         float texW = 0.390625F;
         float texH = 0.5F;
         float f = texW;
         float u = 0.0F;
         Point3f[] p = new Point3f[]{new Point3f(-4.0F, 17.0F, 0.0F), new Point3f(4.0F, 17.0F, 0.0F)};
         this.computePoints(model.bipedBody, m, scale, p[0], p[1]);

         for (int i = 0; i < arms.length; i++) {
            int j = 1 - i * 2;
            Point3f r1 = new Point3f(j, -1.0F, 0.0F);
            Point3f r2 = new Point3f(j, 8.0F, 0.0F);
            this.computePoints(arms[i], m, scale, r1, r2);
            Point3f n = Vectors.computeNormals(r1, r2, p[i]);
            tessellator.startDrawing(4);
            if (this.unfold < 1.0F) {
               Point3f rm = Vectors.interpolate(r1, Vectors.avg(r2, p[i]), this.unfold);
               tessellator.setNormal(n.x, n.y, n.z);
               tessellator.addVertexWithUV(r1.x, r1.y, r1.z, u, 0.0);
               tessellator.addVertexWithUV(r2.x, r2.y, r2.z, u, texH);
               tessellator.addVertexWithUV(rm.x, rm.y, rm.z, u + texW / 2.0F, texH);
               tessellator.addVertexWithUV(rm.x, rm.y, rm.z, u + texW / 2.0F, texH);
               tessellator.addVertexWithUV(p[i].x, p[i].y, p[i].z, u + texW, texH);
               tessellator.addVertexWithUV(r1.x, r1.y, r1.z, u, 0.0);
               u += f;
               tessellator.setNormal(-n.x, -n.y, -n.z);
               tessellator.addVertexWithUV(rm.x, rm.y, rm.z, u + texW / 2.0F, texH);
               tessellator.addVertexWithUV(r2.x, r2.y, r2.z, u, texH);
               tessellator.addVertexWithUV(r1.x, r1.y, r1.z, u, 0.0);
               tessellator.addVertexWithUV(r1.x, r1.y, r1.z, u, 0.0);
               tessellator.addVertexWithUV(p[i].x, p[i].y, p[i].z, u + texW, texH);
               tessellator.addVertexWithUV(rm.x, rm.y, rm.z, u + texW / 2.0F, texH);
            } else {
               tessellator.setNormal(n.x, n.y, n.z);
               tessellator.addVertexWithUV(r1.x, r1.y, r1.z, u, 0.0);
               tessellator.addVertexWithUV(r2.x, r2.y, r2.z, u, texH);
               tessellator.addVertexWithUV(p[i].x, p[i].y, p[i].z, u + texW, texH);
               u += f;
               tessellator.setNormal(-n.x, -n.y, -n.z);
               tessellator.addVertexWithUV(p[i].x, p[i].y, p[i].z, u + texW, texH);
               tessellator.addVertexWithUV(r2.x, r2.y, r2.z, u, texH);
               tessellator.addVertexWithUV(r1.x, r1.y, r1.z, u, 0.0);
            }

            tessellator.draw();
            u = texW;
            f *= -1.0F;
         }
      }

      private void computePoints(ModelRenderer r, Matrix m, float scale, Point3f p1, Point3f p2) {
         boolean flag = r.showModel;
         r.showModel = true;
         p1.scale(scale);
         p2.scale(scale);
         m.push();
         Mocap.capture(r, m, scale);
         m.transform(p1);
         m.transform(p2);
         m.pop();
         r.showModel = false;
      }
   }
}

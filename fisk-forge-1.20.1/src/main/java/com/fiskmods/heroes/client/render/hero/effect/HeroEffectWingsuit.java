package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.Mocap;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.fiskmods.heroes.client.compat.util.vector.Point3f;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectWingsuit extends HeroEffectJson {
   protected MultiTexture texture = MultiTexture.undefined();
   protected float opacity = 1.0F;
   protected FloatData data = FloatData.NULL;

   public HeroEffectWingsuit() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return this.texture.hasTexture(pass);
   }

   @Override
   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      this.render(model, entity, model.getArmorStack(entity), pass, scale);
   }

   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale) {
      if (this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 1.0F);
         if (mult > 0.0F) {
            boolean flag = GL11.glGetBoolean(2884);
            GL11.glEnable(2884);
            if (this.opacity < 1.0F) {
               GL11.glDepthMask(false);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, this.opacity);
            }

            this.pushTexture();
            this.bindTexture(entity, model.armorSlot, this.texture, pass);
            this.renderSuit(model, entity, mult, scale);
            this.popTexture();
            if (this.opacity < 1.0F) {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glDepthMask(true);
            }

            if (!flag) {
               GL11.glDisable(2884);
            }
         }
      }
   }

   private void renderSuit(ModelBipedMultiLayer model, Entity entity, float mult, float scale) {
      Tessellator tessellator = Tessellator.instance;
      ModelRenderer[] arms = new ModelRenderer[]{model.bipedRightArm, model.bipedLeftArm};
      Matrix m = new Matrix();
      float u = 0.78125F;
      Point3f[] p = new Point3f[]{new Point3f(-4.0F, 17.0F, 0.0F), new Point3f(4.0F, 17.0F, 0.0F)};
      this.computePoints(model.bipedBody, m, scale, p[0], p[1]);

      for (int i = 0; i < arms.length; i++) {
         int j = 1 - i * 2;
         Point3f r1 = new Point3f(j, -1.0F, 0.0F);
         Point3f r2 = new Point3f(j, 8.0F, 0.0F);
         this.computePoints(arms[i], m, scale, r1, r2);
         Point3f n = Vectors.computeNormals(r1, r2, p[i]);
         tessellator.startDrawing(4);
         if (mult < 1.0F) {
            Point3f rm = Vectors.interpolate(r1, Vectors.avg(r2, p[i]), mult);
            tessellator.setNormal(n.x, n.y, n.z);
            tessellator.addVertexWithUV(r1.x, r1.y, r1.z, 0.0, 0.0);
            tessellator.addVertexWithUV(r2.x, r2.y, r2.z, 0.0, 1.0);
            tessellator.addVertexWithUV(rm.x, rm.y, rm.z, u / 2.0F, 1.0);
            tessellator.addVertexWithUV(rm.x, rm.y, rm.z, u / 2.0F, 1.0);
            tessellator.addVertexWithUV(p[i].x, p[i].y, p[i].z, u, 1.0);
            tessellator.addVertexWithUV(r1.x, r1.y, r1.z, 0.0, 0.0);
            tessellator.setNormal(-n.x, -n.y, -n.z);
            tessellator.addVertexWithUV(rm.x, rm.y, rm.z, u / 2.0F, 1.0);
            tessellator.addVertexWithUV(r2.x, r2.y, r2.z, 0.0, 1.0);
            tessellator.addVertexWithUV(r1.x, r1.y, r1.z, 0.0, 0.0);
            tessellator.addVertexWithUV(r1.x, r1.y, r1.z, 0.0, 0.0);
            tessellator.addVertexWithUV(p[i].x, p[i].y, p[i].z, u, 1.0);
            tessellator.addVertexWithUV(rm.x, rm.y, rm.z, u / 2.0F, 1.0);
         } else {
            tessellator.setNormal(n.x, n.y, n.z);
            tessellator.addVertexWithUV(r1.x, r1.y, r1.z, 0.0, 0.0);
            tessellator.addVertexWithUV(r2.x, r2.y, r2.z, 0.0, 1.0);
            tessellator.addVertexWithUV(p[i].x, p[i].y, p[i].z, u, 1.0);
            tessellator.setNormal(-n.x, -n.y, -n.z);
            tessellator.addVertexWithUV(p[i].x, p[i].y, p[i].z, u, 1.0);
            tessellator.addVertexWithUV(r2.x, r2.y, r2.z, 0.0, 1.0);
            tessellator.addVertexWithUV(r1.x, r1.y, r1.z, 0.0, 0.0);
         }

         tessellator.draw();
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

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else if (name.equals("opacity") && next == JsonToken.NUMBER) {
         this.opacity = (float)in.nextDouble();
      } else if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else {
         in.skipValue();
      }
   }
}

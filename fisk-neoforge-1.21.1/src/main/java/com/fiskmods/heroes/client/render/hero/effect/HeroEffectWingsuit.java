// Port fiel do original 1.7.10 (Fase 6d) - membrana do wingsuit entre bracos e corpo.
// NOTA (1.21.1): a emissao Tessellator/GL do 1.7 vira VertexConsumer com
// PoseStack (geometria/UV/normais literais); cull/depthMask/color via
// RenderSystem; o gancho postRenderBody ganha pose/consumer quando o
// HeroRendererJson real os passar (lote hero-render) — ate la, render()
// e o metodo completo a ligar.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.Mocap;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.util.VecMath.Point3f;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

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
      // NOTA (lote hero-render): sem PoseStack/VertexConsumer na assinatura
      // base — a emissao entra quando o HeroRendererJson real passar o par
      // (ver render(...) completo abaixo)
   }

   protected void render(
      ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale, PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 1.0F);
         if (mult > 0.0F) {
            boolean flag = GL11.glGetBoolean(2884);
            RenderSystem.enableCull();
            if (this.opacity < 1.0F) {
               RenderSystem.depthMask(false);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, this.opacity);
            }

            this.pushTexture();
            this.bindTexture(entity, model.armorSlot, this.texture, pass);
            this.renderSuit(model, entity, mult, scale, pose, consumer, packedLight, packedOverlay, color);
            this.popTexture();
            if (this.opacity < 1.0F) {
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.depthMask(true);
            }

            if (!flag) {
               RenderSystem.disableCull();
            }
         }
      }
   }

   private void renderSuit(
      ModelBipedMultiLayer model, Entity entity, float mult, float scale, PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      ModelPart[] arms = new ModelPart[]{model.rightArm, model.leftArm};
      Matrix m = new Matrix();
      float u = 0.78125F;
      Point3f[] p = new Point3f[]{new Point3f(-4.0F, 17.0F, 0.0F), new Point3f(4.0F, 17.0F, 0.0F)};
      this.computePoints(model.body, m, scale, p[0], p[1]);

      for (int i = 0; i < arms.length; i++) {
         int j = 1 - i * 2;
         Point3f r1 = new Point3f(j, -1.0F, 0.0F);
         Point3f r2 = new Point3f(j, 8.0F, 0.0F);
         this.computePoints(arms[i], m, scale, r1, r2);
         Point3f n = Vectors.computeNormals(r1, r2, p[i]);
         if (mult < 1.0F) {
            Point3f rm = Vectors.interpolate(r1, Vectors.avg(r2, p[i]), mult);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, n, r1, 0.0F, 0.0F);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, n, r2, 0.0F, 1.0F);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, n, rm, u / 2.0F, 1.0F);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, n, rm, u / 2.0F, 1.0F);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, n, p[i], u, 1.0F);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, n, r1, 0.0F, 0.0F);
            Point3f nn = new Point3f(-n.x, -n.y, -n.z);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, nn, rm, u / 2.0F, 1.0F);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, nn, r2, 0.0F, 1.0F);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, nn, r1, 0.0F, 0.0F);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, nn, r1, 0.0F, 0.0F);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, nn, p[i], u, 1.0F);
         } else {
            this.vertex(pose, consumer, packedLight, packedOverlay, color, n, r1, 0.0F, 0.0F);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, n, r2, 0.0F, 1.0F);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, n, p[i], u, 1.0F);
            Point3f nn = new Point3f(-n.x, -n.y, -n.z);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, nn, p[i], u, 1.0F);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, nn, r2, 0.0F, 1.0F);
            this.vertex(pose, consumer, packedLight, packedOverlay, color, nn, r1, 0.0F, 0.0F);
         }
      }
   }

   private void vertex(PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color, Point3f n, Point3f v, float u, float uv) {
      consumer.addVertex(pose.last().pose(), v.x, v.y, v.z)
         .setColor(color)
         .setUv(u, uv)
         .setNormal(n.x, n.y, n.z)
         .setLight(packedLight)
         .setOverlay(packedOverlay);
   }

   private void computePoints(ModelPart r, Matrix m, float scale, Point3f p1, Point3f p2) {
      boolean flag = r.visible;
      r.visible = true;
      p1.scale(scale);
      p2.scale(scale);
      m.push();
      Mocap.capture(r, m, scale);
      Vector3f v1 = new Vector3f(p1.x, p1.y, p1.z);
      m.transform(v1);
      p1.set(v1.x, v1.y, v1.z);
      Vector3f v2 = new Vector3f(p2.x, p2.y, p2.z);
      m.transform(v2);
      p2.set(v2.x, v2.y, v2.z);
      m.pop();
      r.visible = false; // fiel: o original restaura false fixo (flag salvo nao reutilizado)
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

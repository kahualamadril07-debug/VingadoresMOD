package com.fiskmods.heroes.client.render;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.shape.ShapeFactory;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.MeshHolder;
import com.fiskmods.heroes.client.pack.js.mesh.Mesh;
import com.fiskmods.heroes.client.pack.js.mesh.MeshResolution;
import com.fiskmods.heroes.client.pack.js.mesh.MeshVertex;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRendererJS;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.client.compat.util.vector.AxisAngle4d;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.client.compat.GL11;

public class CapeRenderHandler {
   public CapeRenderHandler() {
   }

   public static void renderCape(
      HeroRendererJS renderer,
      ModelBipedMultiLayer model,
      ModelRenderer r,
      Entity entity,
      int pass,
      MeshHolder mesh,
      MultiTexture texture,
      BodyPart anchor,
      float rigid,
      float texLength,
      float texWidth
   ) {
      Tessellator tessellator = Tessellator.instance;
      MeshResolution res = new MeshResolution();
      float maxV = texLength / 32.0F;
      float maxU = texWidth / 64.0F;
      HolderAccess.loadData(mesh, entity, texWidth, texLength, res);
      float divs = Mesh.getWidth(res);
      float segs = Mesh.getLength(res);
      if (divs <= 0.0F) {
         divs = texWidth / 2.0F;
      }

      if (segs <= 0.0F) {
         segs = texLength;
      }

      GL11.glPushMatrix();
      GL11.glEnable(2884);
      r.postRender(0.0625F);
      GL11.glTranslatef(0.0F, -0.02F, 0.1575F);
      Cape cape = Cape.get(entity);
      float angle = SHRenderHelper.interpolate(cape.angle, cape.prevAngle);
      float flare = SHRenderHelper.interpolate(cape.flare, cape.prevFlare);
      float curve = 0.0F;
      if (rigid < 1.0F) {
         curve = (float)Math.toRadians((Mth.cos(SHRenderHelper.interpolate(cape.curve, cape.prevCurve) * 1.5F) - 1.0F) / segs * 40.0F)
            * (1.0F - rigid);
         if (entity instanceof LivingEntity) {
            float scale = Vars.SCALE.interpolate(entity);
            double yOffset = Vectors.getOffset((LivingEntity)entity) - 0.21F * entity.height / 1.8F;
            double srcX = SHRenderHelper.interpolate(entity.getX(), entity.lastTickPosX);
            double srcY = SHRenderHelper.interpolate(entity.getY(), entity.lastTickPosY) + yOffset;
            double srcZ = SHRenderHelper.interpolate(entity.getZ(), entity.lastTickPosZ);
            Matrix m = new Matrix();
            Mocap.setup((LivingEntity)entity, m, scale, srcX, srcY, srcZ, ClientRenderHandler.renderTick);
            AxisAngle4d a = m.getAngle();
            float bodyAngle = (float)(Math.toDegrees(a.angle) * a.x);
            bodyAngle = Mth.wrapDegrees(bodyAngle - 180.0F);
            angle = Mth.clamp(angle - bodyAngle, 0.0F, 160.0F);
            angle += Mth.sin(
               SHRenderHelper.interpolate(((LivingEntity)entity).limbSwingAmount, ((LivingEntity)entity).prevLimbSwingAmount) * 10.0F
            );
         }

         angle -= flare * flare * 10.0F - 6.0F;
         angle = FiskMath.rotLerp(angle, 6.0F, rigid);
         if (angle != 0.0F) {
            GL11.glRotatef(angle, 1.0F, 0.0F, 0.0F);
         }
      } else {
         GL11.glRotatef(6.0F, 1.0F, 0.0F, 0.0F);
      }

      float w = texWidth * 0.0625F / 2.0F;
      float l = texLength * 0.0625F;
      ShapeFactory.startDrawingQuads();
      ShapeFactory.enableNormals(true);

      for (float div = -divs; div < divs; div++) {
         float xp0 = div / divs;
         float xp1 = (div + 1.0F) / divs;
         MeshVertex p00 = HolderAccess.apply(mesh, xp0, 0.0F, w, l);
         MeshVertex p10 = HolderAccess.apply(mesh, xp1, 0.0F, w, l);
         float a = 0.0F;

         for (int seg = 0; seg < segs; seg++) {
            float yp1 = (seg + Math.min(segs - seg, 1.0F)) / segs;
            MeshVertex p01 = HolderAccess.apply(mesh, xp0, yp1, w, l);
            MeshVertex p11 = HolderAccess.apply(mesh, xp1, yp1, w, l);
            a += curve;
            float cosa = Mth.cos(a);
            float sina = Mth.sin(a);
            float py01 = p01.vertY * cosa + p01.vertZ * sina;
            float py11 = p11.vertY * cosa + p11.vertZ * sina;
            p01.vertZ = p01.vertZ * cosa - p01.vertY * sina;
            p11.vertZ = p11.vertZ * cosa - p11.vertY * sina;
            p01.vertY = py01;
            p11.vertY = py11;
            ShapeFactory.addVertexWithUV(-p00.vertX, p00.vertY, p00.vertZ, maxU * (xp0 + 1.0F) / 2.0F, maxV * seg / segs);
            ShapeFactory.addVertexWithUV(-p01.vertX, p01.vertY, p01.vertZ, maxU * (xp0 + 1.0F) / 2.0F, maxV * yp1);
            ShapeFactory.addVertexWithUV(-p11.vertX, p11.vertY, p11.vertZ, maxU * (xp1 + 1.0F) / 2.0F, maxV * yp1);
            ShapeFactory.addVertexWithUV(-p10.vertX, p10.vertY, p10.vertZ, maxU * (xp1 + 1.0F) / 2.0F, maxV * seg / segs);
            p00.vertX = p01.vertX;
            p10.vertX = p11.vertX;
            p00.vertY = p01.vertY;
            p10.vertY = p11.vertY;
            p00.vertZ = p01.vertZ;
            p10.vertZ = p11.vertZ;
         }
      }

      int i = ShapeFactory.copy();
      ShapeFactory.addUV(i, maxU, 0.0F);
      ShapeFactory.flip(i);
      ShapeFactory.draw();
      GL11.glDisable(2884);
      GL11.glPopMatrix();
   }
}

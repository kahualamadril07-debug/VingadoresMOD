// Port fiel do original 1.7.10 (Fase 6a) - captura de pose/ancoras para props e efeitos.
package com.fiskmods.heroes.client.render;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.model.AbstractTblModelRenderer;
import com.fiskmods.heroes.client.pack.json.model.TblModelCube;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.Vectors;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * NOTAS (1.21.1) vs o original:
 * - ModelRenderer vira sobrecargas capture(ModelPart) e
 *   capture(AbstractTblModelRenderer) — mesmos campos (ponto/angulos) com
 *   nomes atuais; getSize(List) so existia para os renderers tbl
 *   (TblModelBase.getBounds), entao fica tipado neles.
 * - javax.vecmath.Point3f vira Vector3f (JOML); Matrix e a do port.
 * - field_70131_O (altura) vira getBbHeight(); func_70093_af (sneaking)
 *   vira isCrouching(). AABB do 1.21.1 e imutavel — bounds acumulam em
 *   doubles estaticos (mesma semantica do campo estatico original).
 */
public class Mocap {
   private static boolean hasBounds;
   private static double mocapMinX;
   private static double mocapMinY;
   private static double mocapMinZ;
   private static double mocapMaxX;
   private static double mocapMaxY;
   private static double mocapMaxZ;

   public Mocap() {
   }

   public static Matrix capture(ModelPart renderer, Matrix m, float scale) {
      if (renderer.xRot != 0.0F || renderer.yRot != 0.0F || renderer.zRot != 0.0F) {
         m.translate(renderer.x * scale, renderer.y * scale, renderer.z * scale);
         if (renderer.zRot != 0.0F) {
            m.rotate(renderer.zRot * (180.0 / Math.PI), 0.0, 0.0, 1.0);
         }

         if (renderer.yRot != 0.0F) {
            m.rotate(renderer.yRot * (180.0 / Math.PI), 0.0, 1.0, 0.0);
         }

         if (renderer.xRot != 0.0F) {
            m.rotate(renderer.xRot * (180.0 / Math.PI), 1.0, 0.0, 0.0);
         }
      } else if (renderer.x != 0.0F || renderer.y != 0.0F || renderer.z != 0.0F) {
         m.translate(renderer.x * scale, renderer.y * scale, renderer.z * scale);
      }

      return m;
   }

   public static Matrix capture(AbstractTblModelRenderer renderer, Matrix m, float scale) {
      if (renderer.rotateAngleX != 0.0F || renderer.rotateAngleY != 0.0F || renderer.rotateAngleZ != 0.0F) {
         m.translate(renderer.rotationPointX * scale, renderer.rotationPointY * scale, renderer.rotationPointZ * scale);
         if (renderer.rotateAngleZ != 0.0F) {
            m.rotate(renderer.rotateAngleZ * (180.0 / Math.PI), 0.0, 0.0, 1.0);
         }

         if (renderer.rotateAngleY != 0.0F) {
            m.rotate(renderer.rotateAngleY * (180.0 / Math.PI), 0.0, 1.0, 0.0);
         }

         if (renderer.rotateAngleX != 0.0F) {
            m.rotate(renderer.rotateAngleX * (180.0 / Math.PI), 1.0, 0.0, 0.0);
         }
      } else if (renderer.rotationPointX != 0.0F || renderer.rotationPointY != 0.0F || renderer.rotationPointZ != 0.0F) {
         m.translate(renderer.rotationPointX * scale, renderer.rotationPointY * scale, renderer.rotationPointZ * scale);
      }

      return m;
   }

   public static void setup(LivingEntity entity, Matrix m, float scale, double anchorX, double anchorY, double anchorZ, float partialTicks) {
      m.scale(-1.0, 1.0, -1.0);
      Vec3 motion = SHClientUtils.getMotion(entity);
      ModelHelper.rotateGliding(entity, motion, m, partialTicks);
      int id = Vars.WEB_ROPE_ID.get(entity);
      Entity rope;
      float t;
      if (id > -1 && (t = SHClientUtils.getWebSwingTimer(entity)) > 0.0F && (rope = entity.level().getEntity(id)) instanceof EntityWebRope) {
         double dx = FiskMath.lerp(rope.xo, rope.getX(), partialTicks) - anchorX;
         double dy = FiskMath.lerp(rope.yo, rope.getY(), partialTicks) + rope.getBbHeight() / 2.0F - anchorY;
         double dz = FiskMath.lerp(rope.zo, rope.getZ(), partialTicks) - anchorZ;
         ModelHelper.rotateWebSwing(entity, motion, m, dx, dy, dz, t, partialTicks);
      }

      ModelHelper.applyRotations(entity, motion, m, partialTicks);
      m.rotate(0.001F, 1.0, 0.0, 0.0);
      m.translate(0.0, 1.62F * scale - 0.21F * entity.getBbHeight() / 1.8F, 0.0);
      m.scale(-1.0, -1.0, 1.0);
   }

   public static Vec3 orient(
      LivingEntity entity, ModelBipedMultiLayer biped, BodyPart anchor, Vector3f p, Matrix m, float yawOffset, float scale, boolean isClientPlayer
   ) {
      Vector3f point = new Vector3f(p.x * scale, p.y * scale, p.z * scale);
      m.push();
      if (biped != null && anchor != null) {
         m = capture(anchor.getPart(biped), m, scale);
      }

      m.transform(point);
      m.pop();
      Vec3 v = new Vec3(point.x, point.y, point.z);
      v = new Vec3(v.x, v.y - 1.41F * entity.getBbHeight() / 1.8F, v.z);
      if (!isClientPlayer && entity.isCrouching()) {
         v = new Vec3(v.x, v.y - 2.0F * scale, v.z);
      }

      if (yawOffset != 0.0F) {
         v = Vectors.rotateAroundY(v, -Math.toRadians(yawOffset));
      }

      return v;
   }

   public static AABB getSize(List<? extends AbstractTblModelRenderer> list) {
      hasBounds = false;
      Matrix m = new Matrix();

      for (AbstractTblModelRenderer r : list) {
         getSize(m, r);
      }

      if (!hasBounds) {
         return new AABB(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
      }

      return new AABB(mocapMinX, mocapMinY, mocapMinZ, mocapMaxX, mocapMaxY, mocapMaxZ);
   }

   private static void getSize(Matrix m, AbstractTblModelRenderer r) {
      m.push();
      capture(r, m, 1.0F);

      for (TblModelCube cube : r.cubeList) {
         capture(m, cube);
      }

      for (AbstractTblModelRenderer child : r.childModels) {
         getSize(m, child);
      }

      m.pop();
   }

   private static void capture(Matrix m, TblModelCube box) {
      if ((box.posX1 == box.posX2 ? 1 : 0)
            + (box.posY1 == box.posY2 ? 1 : 0)
            + (box.posZ1 == box.posZ2 ? 1 : 0)
         <= 1) {
         capture(m, box.posX1, box.posY1, box.posZ1);
         capture(m, box.posX2, box.posY1, box.posZ1);
         capture(m, box.posX1, box.posY2, box.posZ1);
         capture(m, box.posX2, box.posY2, box.posZ1);
         capture(m, box.posX1, box.posY1, box.posZ2);
         capture(m, box.posX2, box.posY1, box.posZ2);
         capture(m, box.posX1, box.posY2, box.posZ2);
         capture(m, box.posX2, box.posY2, box.posZ2);
      }
   }

   private static void capture(Matrix m, float x, float y, float z) {
      Vector3f p = new Vector3f();
      m.push();
      m.translate(x, y, z);
      m.transform(p);
      m.pop();
      if (!hasBounds) {
         hasBounds = true;
         mocapMinX = mocapMaxX = p.x;
         mocapMinY = mocapMaxY = p.y;
         mocapMinZ = mocapMaxZ = p.z;
      } else {
         mocapMinX = Math.min(mocapMinX, p.x);
         mocapMinY = Math.min(mocapMinY, p.y);
         mocapMinZ = Math.min(mocapMinZ, p.z);
         mocapMaxX = Math.max(mocapMaxX, p.x);
         mocapMaxY = Math.max(mocapMaxY, p.y);
         mocapMaxZ = Math.max(mocapMaxZ, p.z);
      }
   }

}

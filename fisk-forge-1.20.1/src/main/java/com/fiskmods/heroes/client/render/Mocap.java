package com.fiskmods.heroes.client.render;

import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import java.util.List;
import javax.vecmath.Point3f;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.ModelBox;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Mocap {
   private static AABB bounds;

   public Mocap() {
   }

   public static Matrix capture(ModelRenderer renderer, Matrix m, float scale) {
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
      if (id > -1 && (t = SHClientUtils.getWebSwingTimer(entity)) > 0.0F && (rope = entity.worldObj.getEntityByID(id)) instanceof EntityWebRope) {
         double dx = FiskMath.lerp(rope.prevPosX, rope.posX, partialTicks) - anchorX;
         double dy = FiskMath.lerp(rope.prevPosY, rope.posY, partialTicks) + rope.height / 2.0F - anchorY;
         double dz = FiskMath.lerp(rope.prevPosZ, rope.posZ, partialTicks) - anchorZ;
         ModelHelper.rotateWebSwing(entity, motion, m, dx, dy, dz, t, partialTicks);
      }

      ModelHelper.applyRotations(entity, motion, m, partialTicks);
      m.rotate(0.001F, 1.0, 0.0, 0.0);
      m.translate(0.0, 1.62F * scale - 0.21F * entity.height / 1.8F, 0.0);
      m.scale(-1.0, -1.0, 1.0);
   }

   public static Vec3 orient(
      LivingEntity entity, HumanoidModel biped, BodyPart anchor, Point3f p, Matrix m, float yawOffset, float scale, boolean isClientPlayer
   ) {
      p = new Point3f(p.x * scale, p.y * scale, p.z * scale);
      m.push();
      if (biped != null && anchor != null) {
         m = capture(anchor.getPart(biped), m, scale);
      }

      m.transform(p);
      m.pop();
      Vec3 v = Vec3.createVectorHelper(p.x, p.y, p.z);
      v.yCoord = v.yCoord - 1.41F * entity.height / 1.8F;
      if (!isClientPlayer && entity.isSneaking()) {
         v.yCoord -= 2.0F * scale;
      }

      if (yawOffset != 0.0F) {
         v.rotateAroundY(-((float)Math.toRadians(yawOffset)));
      }

      return v;
   }

   public static AABB getSize(List<? extends ModelRenderer> list) {
      bounds = null;
      Matrix m = new Matrix();

      for (ModelRenderer r : list) {
         getSize(m, r);
      }

      if (bounds == null) {
         bounds = AABB.getBoundingBox(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
      }

      return bounds;
   }

   private static void getSize(Matrix m, ModelRenderer r) {
      m.push();
      capture(r, m, 1.0F);

      for (ModelBox box : r.cubeList) {
         capture(m, box);
      }

      if (r.childModels != null) {
         for (ModelRenderer child : r.childModels) {
            getSize(m, child);
         }
      }

      m.pop();
   }

   private static void capture(Matrix m, ModelBox box) {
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
      Point3f p = new Point3f();
      m.push();
      m.translate(x, y, z);
      m.transform(p);
      m.pop();
      if (bounds == null) {
         bounds = AABB.getBoundingBox(p.x, p.y, p.z, p.x, p.y, p.z);
      } else {
         bounds.minX = Math.min(bounds.minX, p.x);
         bounds.minY = Math.min(bounds.minY, p.y);
         bounds.minZ = Math.min(bounds.minZ, p.z);
         bounds.maxX = Math.max(bounds.maxX, p.x);
         bounds.maxY = Math.max(bounds.maxY, p.y);
         bounds.maxZ = Math.max(bounds.maxZ, p.z);
      }
   }
}

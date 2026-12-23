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
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

public class Mocap {
   private static AxisAlignedBB bounds;

   public Mocap() {
   }

   public static Matrix capture(ModelRenderer renderer, Matrix m, float scale) {
      if (renderer.field_78795_f != 0.0F || renderer.field_78796_g != 0.0F || renderer.field_78808_h != 0.0F) {
         m.translate(renderer.field_78800_c * scale, renderer.field_78797_d * scale, renderer.field_78798_e * scale);
         if (renderer.field_78808_h != 0.0F) {
            m.rotate(renderer.field_78808_h * (180.0 / Math.PI), 0.0, 0.0, 1.0);
         }

         if (renderer.field_78796_g != 0.0F) {
            m.rotate(renderer.field_78796_g * (180.0 / Math.PI), 0.0, 1.0, 0.0);
         }

         if (renderer.field_78795_f != 0.0F) {
            m.rotate(renderer.field_78795_f * (180.0 / Math.PI), 1.0, 0.0, 0.0);
         }
      } else if (renderer.field_78800_c != 0.0F || renderer.field_78797_d != 0.0F || renderer.field_78798_e != 0.0F) {
         m.translate(renderer.field_78800_c * scale, renderer.field_78797_d * scale, renderer.field_78798_e * scale);
      }

      return m;
   }

   public static void setup(EntityLivingBase entity, Matrix m, float scale, double anchorX, double anchorY, double anchorZ, float partialTicks) {
      m.scale(-1.0, 1.0, -1.0);
      Vec3 motion = SHClientUtils.getMotion(entity);
      ModelHelper.rotateGliding(entity, motion, m, partialTicks);
      int id = Vars.WEB_ROPE_ID.get(entity);
      Entity rope;
      float t;
      if (id > -1 && (t = SHClientUtils.getWebSwingTimer(entity)) > 0.0F && (rope = entity.field_70170_p.func_73045_a(id)) instanceof EntityWebRope) {
         double dx = FiskMath.lerp(rope.field_70169_q, rope.field_70165_t, partialTicks) - anchorX;
         double dy = FiskMath.lerp(rope.field_70167_r, rope.field_70163_u, partialTicks) + rope.field_70131_O / 2.0F - anchorY;
         double dz = FiskMath.lerp(rope.field_70166_s, rope.field_70161_v, partialTicks) - anchorZ;
         ModelHelper.rotateWebSwing(entity, motion, m, dx, dy, dz, t, partialTicks);
      }

      ModelHelper.applyRotations(entity, motion, m, partialTicks);
      m.rotate(0.001F, 1.0, 0.0, 0.0);
      m.translate(0.0, 1.62F * scale - 0.21F * entity.field_70131_O / 1.8F, 0.0);
      m.scale(-1.0, -1.0, 1.0);
   }

   public static Vec3 orient(
      EntityLivingBase entity, ModelBiped biped, BodyPart anchor, Point3f p, Matrix m, float yawOffset, float scale, boolean isClientPlayer
   ) {
      p = new Point3f(p.x * scale, p.y * scale, p.z * scale);
      m.push();
      if (biped != null && anchor != null) {
         m = capture(anchor.getPart(biped), m, scale);
      }

      m.transform(p);
      m.pop();
      Vec3 v = Vec3.func_72443_a(p.x, p.y, p.z);
      v.field_72448_b = v.field_72448_b - 1.41F * entity.field_70131_O / 1.8F;
      if (!isClientPlayer && entity.func_70093_af()) {
         v.field_72448_b -= 2.0F * scale;
      }

      if (yawOffset != 0.0F) {
         v.func_72442_b(-((float)Math.toRadians(yawOffset)));
      }

      return v;
   }

   public static AxisAlignedBB getSize(List<? extends ModelRenderer> list) {
      bounds = null;
      Matrix m = new Matrix();

      for (ModelRenderer r : list) {
         getSize(m, r);
      }

      if (bounds == null) {
         bounds = AxisAlignedBB.func_72330_a(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
      }

      return bounds;
   }

   private static void getSize(Matrix m, ModelRenderer r) {
      m.push();
      capture(r, m, 1.0F);

      for (ModelBox box : r.field_78804_l) {
         capture(m, box);
      }

      if (r.field_78805_m != null) {
         for (ModelRenderer child : r.field_78805_m) {
            getSize(m, child);
         }
      }

      m.pop();
   }

   private static void capture(Matrix m, ModelBox box) {
      if ((box.field_78252_a == box.field_78248_d ? 1 : 0)
            + (box.field_78250_b == box.field_78249_e ? 1 : 0)
            + (box.field_78251_c == box.field_78246_f ? 1 : 0)
         <= 1) {
         capture(m, box.field_78252_a, box.field_78250_b, box.field_78251_c);
         capture(m, box.field_78248_d, box.field_78250_b, box.field_78251_c);
         capture(m, box.field_78252_a, box.field_78249_e, box.field_78251_c);
         capture(m, box.field_78248_d, box.field_78249_e, box.field_78251_c);
         capture(m, box.field_78252_a, box.field_78250_b, box.field_78246_f);
         capture(m, box.field_78248_d, box.field_78250_b, box.field_78246_f);
         capture(m, box.field_78252_a, box.field_78249_e, box.field_78246_f);
         capture(m, box.field_78248_d, box.field_78249_e, box.field_78246_f);
      }
   }

   private static void capture(Matrix m, float x, float y, float z) {
      Point3f p = new Point3f();
      m.push();
      m.translate(x, y, z);
      m.transform(p);
      m.pop();
      if (bounds == null) {
         bounds = AxisAlignedBB.func_72330_a(p.x, p.y, p.z, p.x, p.y, p.z);
      } else {
         bounds.field_72340_a = Math.min(bounds.field_72340_a, p.x);
         bounds.field_72338_b = Math.min(bounds.field_72338_b, p.y);
         bounds.field_72339_c = Math.min(bounds.field_72339_c, p.z);
         bounds.field_72336_d = Math.max(bounds.field_72336_d, p.x);
         bounds.field_72337_e = Math.max(bounds.field_72337_e, p.y);
         bounds.field_72334_f = Math.max(bounds.field_72334_f, p.z);
      }
   }
}

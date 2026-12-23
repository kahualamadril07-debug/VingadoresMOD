package com.fiskmods.heroes.client.render;

import com.fiskmods.heroes.client.pack.js.hero.CapePhysicsHolder;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.UUID;
import java.util.WeakHashMap;
import javax.vecmath.AxisAngle4d;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class Cape {
   public static final WeakHashMap<UUID, Cape> CAPES = new WeakHashMap<>();
   public static final Cape STILL = new Cape();
   public float angle;
   public float prevAngle;
   public float curve;
   public float prevCurve;
   public float flare;
   public float prevFlare;
   public float flutter;
   public float prevFlutter;
   public boolean wasUpdated;

   public Cape() {
   }

   public float getCurve() {
      return SHRenderHelper.interpolate(this.curve, this.prevCurve);
   }

   public float getFlare() {
      return SHRenderHelper.interpolate(this.flare, this.prevFlare);
   }

   public float getFlutter() {
      return SHRenderHelper.interpolate(this.flutter, this.prevFlutter);
   }

   public void tick(LivingEntity entity, CapePhysicsHolder p) {
      this.prevAngle = this.angle;
      this.prevCurve = this.curve;
      this.prevFlare = this.flare;
      this.prevFlutter = this.flutter;
      this.wasUpdated = true;
      float scale = Vars.SCALE.get(entity);
      float bodyAngle = 0.0F;
      if (entity instanceof LivingEntity) {
         double yOffset = Vectors.getOffset(entity) - 0.21F * entity.height / 1.8F;
         Matrix m = new Matrix();
         Mocap.setup(entity, m, scale, entity.posX, entity.posY + yOffset, entity.posZ, 1.0F);
         AxisAngle4d a = m.getAngle();
         bodyAngle = Mth.wrapAngleTo180_float((float)Math.toDegrees(a.angle * a.x) - 180.0F);
      }

      Vec3 m = SHClientUtils.getCurrMotion(entity);
      float heading = -(
         (float)(Math.atan2(m.yCoord, Mth.sqrt_double(m.xCoord * m.xCoord + m.zCoord * m.zCoord)) * 180.0 / Math.PI)
      );
      float speed = (float)m.lengthVector();
      this.angle = FiskMath.rotLerp(this.angle, heading + p.headingAngle - 6.0F, 0.4F * Math.min(speed / p.weight, 2.0F));
      this.flare = (float)(
         this.flare + (Math.min(p.restFlare + p.flareDegree * Math.log1p(p.flareFactor * speed), 1.0) * p.maxFlare - this.flare) / p.flareElasticity
      );
      float angle0 = this.angle;
      this.angle = this.angle - (bodyAngle + p.restAngle);
      this.angle = this.angle + (Math.min(speed, 1.0F) - 1.0F) * this.angle / 14.0F * Mth.sqrt_float(p.weight);
      this.angle = this.angle + (bodyAngle + p.restAngle);
      this.curve = Mth.clamp_float((angle0 - this.angle) / 3.0F, 0.0F, 1.0F) * (1.0F - Math.min(speed, 1.0F));
      m.rotateAroundY((float)Math.toRadians(entity.renderYawOffset));
      float reverse = 1.0F - 0.9F * Mth.clamp_float(-((float)m.zCoord) * 4.0F, 0.0F, 1.0F);
      this.angle -= bodyAngle;
      this.angle *= reverse;
      this.angle += bodyAngle;
      this.curve *= reverse;
      angle0 = this.angle;
      this.angle %= 360.0F;
      if (this.angle >= 180.0F) {
         this.angle -= 360.0F;
      }

      if (this.angle < -180.0F) {
         this.angle += 360.0F;
      }

      if (this.angle != angle0) {
         this.prevAngle = this.prevAngle + (this.angle - angle0);
      }

      if (this.angle < bodyAngle || Float.isNaN(this.angle)) {
         this.angle = bodyAngle;
      }

      this.flutter = (float)(this.flutter + (p.idleFlutter + p.flutterSpeed * Math.log1p(p.flutterFactor * speed)));
   }

   public static Cape get(Entity entity) {
      return CAPES.getOrDefault(entity.getUniqueID(), STILL);
   }
}

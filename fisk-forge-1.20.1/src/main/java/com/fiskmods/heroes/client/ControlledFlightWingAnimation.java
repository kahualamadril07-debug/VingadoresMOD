package com.fiskmods.heroes.client;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.DataVarInterp;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class ControlledFlightWingAnimation {
   public ControlledFlightWingAnimation() {
   }

   public static void apply(LivingEntity entity, WingPair pair, float timer) {
      Vec3 motion = SHClientUtils.getMotion(entity);
      float diff = SHRenderHelper.interpolate(entity.rotationYaw - entity.renderYawOffset, entity.prevRotationYaw - entity.prevRenderYawOffset) / 180.0F;
      float roll = Vars.BARREL_ROLL_TIMER.interpolate(entity);
      roll = (float)(1.5 * Math.signum(roll) * Math.sin(Math.abs(roll) * Math.PI));
      float bodyYaw = (float)Math.toRadians(SHRenderHelper.interpolate(entity.renderYawOffset, entity.prevRenderYawOffset));
      float cosa = Mth.cos(bodyYaw);
      float sina = Mth.sin(bodyYaw);
      float strafe = (float)(motion.xCoord * cosa + motion.zCoord * sina);
      float forward = (float)(motion.zCoord * cosa - motion.xCoord * sina);
      strafe = FiskMath.curve(Math.min(Math.abs(strafe) / 1.0F, 1.0F)) * Math.signum(strafe);
      forward = FiskMath.curve(Math.min(Math.abs(forward) / 1.0F, 1.0F)) * Math.signum(forward);
      int i = motion.yCoord < 0.0 ? -1 : 1;
      float descent = Math.min(i * (float)motion.yCoord / 2.0F, 1.0F);
      descent = Mth.sqrt_float(FiskMath.curve(descent)) * i;
      float boost = FiskMath.curve(Vars.FLIGHT_BOOST_TIMER.interpolate(entity));
      float swing = entity.getSwingProgress(ClientRenderHandler.renderTick);
      swing = Mth.sin(Mth.sqrt_float(swing) * (float) Math.PI * 2.0F) * 0.18F;
      Vec3 m = motion.normalize();
      float dive = (float)(Math.pow(Math.abs(m.yCoord), 1.5) * Math.signum(m.yCoord));
      float ab = Math.min(-dive, 0.0F);
      float turbo = FiskMath.curve(
         ((Number)DataVar.getJSWrappedDataValue(
               "fiskheroes:dyn/flight_super_boost_timer", entity, d -> d instanceof DataVarInterp ? ((DataVarInterp)d).interpolate(entity) : d.get(entity)
            ))
            .floatValue()
      );
      pair.right.rotX = (float)Math.toRadians(FiskMath.lerp(10.0F, -6.0F, boost));
      pair.left.rotX = pair.right.rotX;
      pair.right.rotY = (float)Math.toRadians(FiskMath.lerp(-6.0F, -6.0F - 20.0F * Math.abs(diff) - 4.0F * turbo, boost));
      pair.left.rotY = pair.right.rotY - swing;
      pair.right.rotY += swing;
      float rotZBoost = -10.0F + 10.0F * Math.abs(diff) + ab * 10.0F + Math.min(Math.max(-dive, 0.0F) * 75.0F + turbo * 35.0F, 80.0F);
      pair.right.rotZ = (float)Math.toRadians(FiskMath.lerp(-12.0F + 6.0F * forward + 15.0F * strafe + 20.0F * descent, rotZBoost, boost));
      pair.left.rotZ = (float)Math.toRadians(FiskMath.lerp(-12.0F + 6.0F * forward - 15.0F * strafe + 20.0F * descent, rotZBoost, boost));
      pair.right.flexY = (float)Math.toRadians(FiskMath.lerp(13.0F - 60.0F * forward - 20.0F * strafe, -15.0F + 60.0F * (diff + roll) - ab * 20.0F, boost));
      pair.left.flexY = (float)Math.toRadians(FiskMath.lerp(13.0F - 60.0F * forward + 20.0F * strafe, -15.0F - 60.0F * (diff + roll) - ab * 20.0F, boost));
      pair.right.flexZ = (float)Math.toRadians(FiskMath.lerp(-10.0F + 40.0F * descent, 15.0F + ab * 60.0F, boost));
      pair.left.flexZ = pair.right.flexZ;
   }

   public static void apply(Entity entity, WingPair pair, float timer) {
      if (entity instanceof LivingEntity) {
         apply((LivingEntity)entity, pair, timer);
      }
   }
}

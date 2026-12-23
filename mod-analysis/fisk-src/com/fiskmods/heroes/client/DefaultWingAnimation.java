package com.fiskmods.heroes.client;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class DefaultWingAnimation {
   public DefaultWingAnimation() {
   }

   public static void apply(EntityLivingBase entity, WingPair pair, float timer) {
      Vec3 motion = SHClientUtils.getMotion(entity);
      float differential = SHRenderHelper.interpolate(entity.field_70177_z - entity.field_70761_aq, entity.field_70126_B - entity.field_70760_ar) / 180.0F;
      float boost = 1.0F;
      float dive = 1.0F;
      float descent = 0.0F;
      float drag = 0.0F;
      if (SHPredicates.GLIDING_FLIGHT2.test(entity)) {
         boost = Math.max(1.0F - timer, FiskMath.curve(Vars.GLIDING_TIMER.interpolate(entity)));
         drag = MathHelper.func_76133_a(motion.field_72450_a * motion.field_72450_a + motion.field_72449_c * motion.field_72449_c);
         drag = MathHelper.func_76129_c(FiskMath.curve(Math.min(drag / 2.0F, 1.0F)));
         int i = motion.field_72448_b < 0.0 ? -1 : 1;
         descent = Math.min(i * (float)motion.field_72448_b / 2.0F, 1.0F);
         descent = MathHelper.func_76129_c(FiskMath.curve(descent)) / 3.0F * i;
      }

      if (motion.field_72448_b < 0.0) {
         motion = motion.func_72432_b();
         dive -= (float)Math.pow(-motion.field_72448_b, 1.5) * boost;
      }

      pair.right.rotX = pair.left.rotX = FiskMath.lerp(0.2F + Math.abs(descent) * 0.8F, -0.2F, boost);
      pair.right.rotZ = pair.left.rotZ = 1.570796F * (1.0F - dive) - FiskMath.lerp(0.15F - descent * 0.9F, 0.4F, boost);
      float swing = entity.func_70678_g(ClientRenderHandler.renderTick);
      swing = MathHelper.func_76126_a(MathHelper.func_76129_c(swing) * (float) Math.PI * 2.0F) * 0.18F;
      pair.right.rotY = ((boost - 1.0F) * drag * 5.0F - 1.0F + differential * 2.0F * -1.0F) * 0.1F + swing;
      pair.left.rotY = ((boost - 1.0F) * drag * 5.0F - 1.0F + differential * 2.0F * 1.0F) * 0.1F - swing;
      pair.right.flexY = FiskMath.lerp(0.22222F + descent * 1.33333F + drag * 0.88888F, -0.333333F - differential * -1.0F * 0.88888F, boost);
      pair.left.flexY = FiskMath.lerp(0.22222F + descent * 1.33333F + drag * 0.88888F, -0.333333F - differential * 1.0F * 0.88888F, boost);
      pair.right.flexZ = pair.left.flexZ = FiskMath.lerp(Math.max(descent * 4.44444F, 0.0F) - 0.333333F, 0.444444F, boost);
   }

   public static void apply(Entity entity, WingPair pair, float timer) {
      if (entity instanceof EntityLivingBase) {
         apply((EntityLivingBase)entity, pair, timer);
      }
   }
}

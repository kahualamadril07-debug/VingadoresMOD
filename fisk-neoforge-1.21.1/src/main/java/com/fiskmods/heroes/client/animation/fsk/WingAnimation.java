package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.heroes.client.WingPair;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de WingAnimation (1.7.10): alimenta as variáveis da animação de asas.
 * NOTA (lote utils/models): getMotion (movimento interpolado) vira o delta atual e o
 * limbSwingAmount interpolado vira o atual; o refinamento entra com SHClientUtils.
 */
public class WingAnimation {
   private static final String[] VAR_NAMES = new String[]{
      "motX", "motY", "motZ", "lookX", "lookY", "lookZ", "limbSwing", "limbSwingAmount", "ticks", "bodyYaw", "yaw", "pitch"
   };
   private final IAnimation<WingPair> animation;

   public WingAnimation(IAnimation<WingPair> anim) {
      this.animation = anim;
      anim.init(VAR_NAMES);
      anim.setup(null);
   }

   public WingAnimation prime(Entity entity, float... data) {
      Vec3 motion = entity.getDeltaMovement();
      this.animation.prime(data);
      this.animation.set(0, motion.x);
      this.animation.set(1, motion.y);
      this.animation.set(2, motion.z);
      this.animation.set(8, entity.tickCount + ClientRenderHandler.renderTick);
      this.animation.set(10, SHRenderHelper.interpolate(entity.getYRot(), entity.yRotO));
      this.animation.set(11, SHRenderHelper.interpolate(entity.getXRot(), entity.xRotO));
      if (entity instanceof LivingEntity) {
         LivingEntity living = (LivingEntity) entity;
         Vec3 look = living.getViewVector(ClientRenderHandler.renderTick);
         this.animation.set(3, look.x);
         this.animation.set(4, look.y);
         this.animation.set(5, look.z);
         this.animation.set(6, living.walkAnimation.position() - living.walkAnimation.speed() * (1.0F - ClientRenderHandler.renderTick));
         this.animation.set(7, living.walkAnimation.speed());
         this.animation.set(9, SHRenderHelper.interpolate(living.yBodyRot, living.yBodyRotO));
      } else {
         this.animation.set(3, 0.0);
         this.animation.set(4, 0.0);
         this.animation.set(5, 1.0);
         this.animation.set(6, 0.0);
         this.animation.set(7, 0.0);
         this.animation.set(9, 0.0);
      }

      return this;
   }

   public WingAnimation apply(WingPair pair) {
      this.animation.apply(pair);
      return this;
   }
}

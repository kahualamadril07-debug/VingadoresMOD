package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.heroes.client.WingPair;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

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
      Vec3 motion = SHClientUtils.getMotion(entity);
      this.animation.prime(data);
      this.animation.set(0, motion.xCoord);
      this.animation.set(1, motion.yCoord);
      this.animation.set(2, motion.zCoord);
      this.animation.set(8, entity.ticksExisted + ClientRenderHandler.renderTick);
      this.animation.set(10, SHRenderHelper.interpolate(entity.rotationYaw, entity.prevRotationYaw));
      this.animation.set(11, SHRenderHelper.interpolate(entity.rotationPitch, entity.prevRotationPitch));
      if (entity instanceof LivingEntity) {
         LivingEntity living = (LivingEntity)entity;
         Vec3 look = living.getLook(ClientRenderHandler.renderTick);
         this.animation.set(3, look.xCoord);
         this.animation.set(4, look.yCoord);
         this.animation.set(5, look.zCoord);
         this.animation.set(6, living.limbSwing - living.limbSwingAmount * (1.0F - ClientRenderHandler.renderTick));
         this.animation.set(7, SHRenderHelper.interpolate(living.limbSwingAmount, living.prevLimbSwingAmount));
         this.animation.set(9, SHRenderHelper.interpolate(living.renderYawOffset, living.prevRenderYawOffset));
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

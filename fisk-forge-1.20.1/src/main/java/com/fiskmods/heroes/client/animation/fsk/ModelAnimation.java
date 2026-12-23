package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ModelAnimation {
   private static final String[] VAR_NAMES = new String[]{
      "motX", "motY", "motZ", "lookX", "lookY", "lookZ", "limbSwing", "limbSwingAmount", "ticks", "bodyYaw", "yaw", "pitch"
   };
   private final IAnimation<TblModelBase> animation;

   public ModelAnimation(IAnimation<TblModelBase> anim) {
      this.animation = anim;
      anim.init(VAR_NAMES);
   }

   public ModelAnimation setup(TblModelBase model) {
      this.animation.setup(model);
      return this;
   }

   public ModelAnimation prime(Entity entity, float... data) {
      this.animation.prime(data);
      if (entity != null) {
         Vec3 motion = SHClientUtils.getMotion(entity);
         this.animation.set(0, motion.xCoord);
         this.animation.set(1, motion.yCoord);
         this.animation.set(2, motion.zCoord);
         this.animation.set(8, entity.ticksExisted + ClientRenderHandler.renderTick);
         this.animation.set(10, SHRenderHelper.interpolate(entity.rotationYaw, entity.prevRotationYaw));
         this.animation.set(11, SHRenderHelper.interpolate(entity.rotationPitch, entity.prevRotationPitch));
      } else {
         this.animation.set(0, 0.0);
         this.animation.set(1, 0.0);
         this.animation.set(2, 0.0);
         this.animation.set(8, 0.0);
         this.animation.set(10, 0.0);
         this.animation.set(11, 0.0);
      }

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

   public ModelAnimation apply(TblModelBase model) {
      this.animation.apply(model);
      return this;
   }
}

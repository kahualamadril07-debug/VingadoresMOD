package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;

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
         this.animation.set(0, motion.field_72450_a);
         this.animation.set(1, motion.field_72448_b);
         this.animation.set(2, motion.field_72449_c);
         this.animation.set(8, entity.field_70173_aa + ClientRenderHandler.renderTick);
         this.animation.set(10, SHRenderHelper.interpolate(entity.field_70177_z, entity.field_70126_B));
         this.animation.set(11, SHRenderHelper.interpolate(entity.field_70125_A, entity.field_70127_C));
      } else {
         this.animation.set(0, 0.0);
         this.animation.set(1, 0.0);
         this.animation.set(2, 0.0);
         this.animation.set(8, 0.0);
         this.animation.set(10, 0.0);
         this.animation.set(11, 0.0);
      }

      if (entity instanceof EntityLivingBase) {
         EntityLivingBase living = (EntityLivingBase)entity;
         Vec3 look = living.func_70676_i(ClientRenderHandler.renderTick);
         this.animation.set(3, look.field_72450_a);
         this.animation.set(4, look.field_72448_b);
         this.animation.set(5, look.field_72449_c);
         this.animation.set(6, living.field_70754_ba - living.field_70721_aZ * (1.0F - ClientRenderHandler.renderTick));
         this.animation.set(7, SHRenderHelper.interpolate(living.field_70721_aZ, living.field_70722_aY));
         this.animation.set(9, SHRenderHelper.interpolate(living.field_70761_aq, living.field_70760_ar));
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

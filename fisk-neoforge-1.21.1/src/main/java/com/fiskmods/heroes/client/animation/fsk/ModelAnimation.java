// Port fiel do original 1.7.10 (Fase 6a) - animacao FSK aplicada a modelo tbl com vars de entidade.
package com.fiskmods.heroes.client.animation.fsk;

import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * NOTA (1.21.1): os indices 6/7 do original interpolavam limbSwing/
 * limbSwingAmount (prev/curr do 1.7); o port usa walkAnimation.position()
 * menos o termo de velocidade (como o WingAnimation) e speed() cru no 7,
 * por nao haver prevSpeed exposto no 1.21.1.
 */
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
         this.animation.set(0, motion.x);
         this.animation.set(1, motion.y);
         this.animation.set(2, motion.z);
         this.animation.set(8, entity.tickCount + ClientRenderHandler.renderTick);
         this.animation.set(10, SHRenderHelper.interpolate(entity.getYRot(), entity.yRotO));
         this.animation.set(11, SHRenderHelper.interpolate(entity.getXRot(), entity.xRotO));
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

   public ModelAnimation apply(TblModelBase model) {
      this.animation.apply(model);
      return this;
   }
}

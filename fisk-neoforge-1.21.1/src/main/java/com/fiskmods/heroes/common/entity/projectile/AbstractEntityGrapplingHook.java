package com.fiskmods.heroes.common.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

/** Port fiel de AbstractEntityGrapplingHook (1.7.10): base do gancho (GrapplingHook/GrapplingPair/WebRope fieis). */
public abstract class AbstractEntityGrapplingHook extends EntityProjectile {
   // fiel: timers do gancho (usados pelos renderizadores)
   public float grappleTimer;
   public float prevGrappleTimer;
   private net.minecraft.world.entity.Entity attachment;

   protected AbstractEntityGrapplingHook(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   // fiel: getAttachment (alvo fixado pelo gancho; comportamento no lote entity)
   public net.minecraft.world.entity.Entity getAttachment() {
      return this.attachment;
   }

   public void setAttachment(net.minecraft.world.entity.Entity attachment) {
      this.attachment = attachment;
   }
}

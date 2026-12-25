package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.util.Raytrace;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Port fiel de SpellTargeted (1.7.10): magia com alvo — collectTarget original integral
 * (loop de f +=1 até 1.0, EntityDragonPart → EnderDragonPart no 1.21.1).
 */
public abstract class SpellTargeted extends Spell {
   private LivingEntity target;

   public SpellTargeted(SpellType type, SpellSet set) {
      super(type, set);
   }

   @Override
   public boolean canTrigger(LivingEntity caster) {
      this.collectTarget(caster);
      return this.target != null;
   }

   @Override
   public void onTrigger(LivingEntity caster) {
      if (!caster.level().isClientSide) {
         if (this.target == null) {
            this.collectTarget(caster);
         }

         if (this.target != null) {
            this.cast(caster, this.target);
            this.target = null;
         }
      }
   }

   public abstract void cast(LivingEntity caster, LivingEntity target);

   public abstract float getRange(LivingEntity caster);

   private void collectTarget(LivingEntity caster) {
      HitResult mop = null;
      float range = this.getRange(caster);

      for (float f = 0.0F; f <= 1.0F && (mop == null || !(mop instanceof EntityHitResult) || ((EntityHitResult)mop).getEntity() == null); f++) {
         mop = Raytrace.rayTrace(caster, range, f, 4, 1.0F);
      }

      Entity entity = mop instanceof EntityHitResult && ((EntityHitResult)mop).getEntity() != null ? ((EntityHitResult)mop).getEntity() : null;
      if (entity instanceof EnderDragonPart && ((EnderDragonPart)entity).getParent() instanceof LivingEntity) {
         entity = (Entity)((EnderDragonPart)entity).getParent();
      }

      this.target = entity instanceof LivingEntity ? (LivingEntity)entity : null;
   }
}

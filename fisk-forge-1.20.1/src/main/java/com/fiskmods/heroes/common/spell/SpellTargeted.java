package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.util.Raytrace;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.boss.enderdragon.EnderDragonPart;
import com.fiskmods.heroes.util.MovingObjectPosition;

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
      if (!caster.worldObj.isRemote) {
         if (this.target == null) {
            this.collectTarget(caster);
         }

         if (this.target != null) {
            this.cast(caster, this.target);
            this.target = null;
         }
      }
   }

   public abstract void cast(LivingEntity var1, LivingEntity var2);

   public abstract float getRange(LivingEntity var1);

   private void collectTarget(LivingEntity caster) {
      MovingObjectPosition mop = null;
      float range = this.getRange(caster);

      for (float f = 0.0F; f <= 1.0F && (mop == null || mop.entityHit == null); f++) {
         mop = Raytrace.rayTrace(caster, range, f, 4, 1.0F);
      }

      Entity entity = mop != null ? mop.entityHit : null;
      if (entity instanceof EntityDragonPart && ((EntityDragonPart)entity).entityDragonObj instanceof LivingEntity) {
         entity = (Entity)((EntityDragonPart)entity).entityDragonObj;
      }

      this.target = entity instanceof LivingEntity ? (LivingEntity)entity : null;
   }
}

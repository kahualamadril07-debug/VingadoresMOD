package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.util.Raytrace;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.util.MovingObjectPosition;

public abstract class SpellTargeted extends Spell {
   private EntityLivingBase target;

   public SpellTargeted(SpellType type, SpellSet set) {
      super(type, set);
   }

   @Override
   public boolean canTrigger(EntityLivingBase caster) {
      this.collectTarget(caster);
      return this.target != null;
   }

   @Override
   public void onTrigger(EntityLivingBase caster) {
      if (!caster.field_70170_p.field_72995_K) {
         if (this.target == null) {
            this.collectTarget(caster);
         }

         if (this.target != null) {
            this.cast(caster, this.target);
            this.target = null;
         }
      }
   }

   public abstract void cast(EntityLivingBase var1, EntityLivingBase var2);

   public abstract float getRange(EntityLivingBase var1);

   private void collectTarget(EntityLivingBase caster) {
      MovingObjectPosition mop = null;
      float range = this.getRange(caster);

      for (float f = 0.0F; f <= 1.0F && (mop == null || mop.field_72308_g == null); f++) {
         mop = Raytrace.rayTrace(caster, range, f, 4, 1.0F);
      }

      Entity entity = mop != null ? mop.field_72308_g : null;
      if (entity instanceof EntityDragonPart && ((EntityDragonPart)entity).field_70259_a instanceof EntityLivingBase) {
         entity = (Entity)((EntityDragonPart)entity).field_70259_a;
      }

      this.target = entity instanceof EntityLivingBase ? (EntityLivingBase)entity : null;
   }
}

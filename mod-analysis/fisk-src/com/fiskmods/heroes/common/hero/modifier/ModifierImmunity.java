package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.DamageSourceProjectile;
import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.common.projectile.behavior.IPiercingProjectileBehavior;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

public class ModifierImmunity extends Modifier {
   public ModifierImmunity() {
   }

   @Override
   public float damageTaken(
      EntityLivingBase entity, EntityLivingBase attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      DamageType type = entry.get(PowerProperty.DAMAGE_TYPE);
      if (this.isUnblockable(entity, source, type)) {
         return amount;
      }

      float f = Math.min(type.get(source), 1.0F);
      if (f > 0.0F && !entity.field_70170_p.field_72995_K) {
         entry.dispatchSoundAtEntity(entity, SoundTrigger.APPLY);
      }

      return amount * (1.0F - f);
   }

   @Override
   public boolean canTakeDamage(EntityLivingBase entity, EntityLivingBase attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      DamageType type = entry.get(PowerProperty.DAMAGE_TYPE);
      if (this.isUnblockable(entity, source, type)) {
         return true;
      }

      boolean flag = type.get(source) < 1.0F;
      if (!flag && !entity.field_70170_p.field_72995_K) {
         entry.dispatchSoundAtEntity(entity, SoundTrigger.APPLY);
      }

      return flag;
   }

   private boolean isUnblockable(EntityLivingBase entity, DamageSource source, DamageType type) {
      if (type == DamageType.BULLET && source instanceof DamageSourceProjectile) {
         SimulatedProjectile projectile = ((DamageSourceProjectile)source).field_76382_s;
         if (projectile.behavior instanceof IPiercingProjectileBehavior
            && ((IPiercingProjectileBehavior)projectile.behavior).canPierceDurability(projectile, entity)) {
            return true;
         }
      }

      return false;
   }
}

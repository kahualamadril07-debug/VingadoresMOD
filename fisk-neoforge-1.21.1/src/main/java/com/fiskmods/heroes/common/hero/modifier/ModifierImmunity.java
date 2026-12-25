package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.DamageSourceProjectile;
import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.common.projectile.behavior.IPiercingProjectileBehavior;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierImmunity (1.7.10): imunidade por tipo de dano — lógica original integral. */
public class ModifierImmunity extends Modifier {
   public ModifierImmunity() {
   }

   @Override
   public float damageTaken(
      LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      DamageType type = entry.get(PowerProperty.DAMAGE_TYPE);
      if (this.isUnblockable(entity, source, type)) {
         return amount;
      }

      float f = Math.min(type.get(source), 1.0F);
      if (f > 0.0F && !entity.level().isClientSide()) {
         entry.dispatchSoundAtEntity(entity, SoundTrigger.APPLY);
      }

      return amount * (1.0F - f);
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      DamageType type = entry.get(PowerProperty.DAMAGE_TYPE);
      if (this.isUnblockable(entity, source, type)) {
         return true;
      }

      boolean flag = type.get(source) < 1.0F;
      if (!flag && !entity.level().isClientSide()) {
         entry.dispatchSoundAtEntity(entity, SoundTrigger.APPLY);
      }

      return flag;
   }

   private boolean isUnblockable(LivingEntity entity, DamageSource source, DamageType type) {
      if (type == DamageType.BULLET && source instanceof DamageSourceProjectile dsp) {
         SimulatedProjectile projectile = ((com.fiskmods.heroes.common.damage.DamageSourceProjectile)dsp).field_76382_s;
         if (projectile.behavior instanceof IPiercingProjectileBehavior piercing
            && piercing.canPierceDurability(projectile, entity)) {
            return true;
         }
      }

      return false;
   }
}

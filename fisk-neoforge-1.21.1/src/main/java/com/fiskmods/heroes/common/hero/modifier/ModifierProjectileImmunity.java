package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.DamageSourceProjectile;
import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.entity.projectile.IPiercingProjectile;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.common.projectile.behavior.IPiercingProjectileBehavior;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;

/** Port fiel de ModifierProjectileImmunity (1.7.10): imunidade a projéteis — lógica original integral. */
public class ModifierProjectileImmunity extends Modifier {
   public ModifierProjectileImmunity() {
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (this.canHarm(entity, source)) {
         return true;
      }

      if (!entity.level().isClientSide()) {
         entry.dispatchSoundAtEntity(entity, SoundTrigger.DEFLECT);
      }

      return false;
   }

   private boolean canHarm(LivingEntity entity, DamageSource source) {
      if (source instanceof DamageSourceProjectile dsp) {
         SimulatedProjectile projectile = ((com.fiskmods.heroes.common.damage.DamageSourceProjectile)dsp).field_76382_s;
         if (projectile.behavior instanceof IPiercingProjectileBehavior piercing) {
            return piercing.canPierceDurability(projectile, entity);
         }
      }

      if (DamageType.BULLET.isPresent(source)) {
         return false;
      } else if (FiskServerUtils.isProjectileDamage(source)) {
         Entity projectile = source.getEntity(); // fiel: func_76364_f() = directEntity
         return projectile instanceof IPiercingProjectile piercing
            ? piercing.canPierceDurability(entity)
            : !(projectile instanceof AbstractArrow);
      } else {
         return true;
      }
   }
}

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
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.projectile.EntityArrow;
import net.minecraft.world.damagesource.DamageSource;

public class ModifierProjectileImmunity extends Modifier {
   public ModifierProjectileImmunity() {
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (this.canHarm(entity, source)) {
         return true;
      }

      if (!entity.worldObj.isRemote) {
         entry.dispatchSoundAtEntity(entity, SoundTrigger.DEFLECT);
      }

      return false;
   }

   private boolean canHarm(LivingEntity entity, DamageSource source) {
      if (source instanceof DamageSourceProjectile) {
         SimulatedProjectile projectile = ((DamageSourceProjectile)source).projectile;
         if (projectile.behavior instanceof IPiercingProjectileBehavior) {
            return ((IPiercingProjectileBehavior)projectile.behavior).canPierceDurability(projectile, entity);
         }
      }

      if (DamageType.BULLET.isPresent(source)) {
         return false;
      } else if (FiskServerUtils.isProjectileDamage(source)) {
         Entity projectile = source.getSourceOfDamage();
         return projectile instanceof IPiercingProjectile
            ? ((IPiercingProjectile)projectile).canPierceDurability(entity)
            : !(projectile instanceof AbstractArrow);
      } else {
         return true;
      }
   }
}

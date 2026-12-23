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
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.DamageSource;

public class ModifierProjectileImmunity extends Modifier {
   public ModifierProjectileImmunity() {
   }

   @Override
   public boolean canTakeDamage(EntityLivingBase entity, EntityLivingBase attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (this.canHarm(entity, source)) {
         return true;
      }

      if (!entity.field_70170_p.field_72995_K) {
         entry.dispatchSoundAtEntity(entity, SoundTrigger.DEFLECT);
      }

      return false;
   }

   private boolean canHarm(EntityLivingBase entity, DamageSource source) {
      if (source instanceof DamageSourceProjectile) {
         SimulatedProjectile projectile = ((DamageSourceProjectile)source).field_76382_s;
         if (projectile.behavior instanceof IPiercingProjectileBehavior) {
            return ((IPiercingProjectileBehavior)projectile.behavior).canPierceDurability(projectile, entity);
         }
      }

      if (DamageType.BULLET.isPresent(source)) {
         return false;
      } else if (FiskServerUtils.isProjectileDamage(source)) {
         Entity projectile = source.func_76364_f();
         return projectile instanceof IPiercingProjectile
            ? ((IPiercingProjectile)projectile).canPierceDurability(entity)
            : !(projectile instanceof EntityArrow);
      } else {
         return true;
      }
   }
}

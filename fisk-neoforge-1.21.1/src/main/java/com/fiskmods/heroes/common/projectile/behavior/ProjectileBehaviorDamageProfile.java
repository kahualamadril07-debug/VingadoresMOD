package com.fiskmods.heroes.common.projectile.behavior;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.damagesource.DamageSource;

/** Port fiel de ProjectileBehaviorDamageProfile (1.7.10): dano por perfil de dano — original. */
public class ProjectileBehaviorDamageProfile<T extends DamageSource & IExtendedDamage<T>> implements ProjectileBehavior {
   private final DamageProfile profile;
   private final Function<Entity, T> source;

   public ProjectileBehaviorDamageProfile(DamageProfile profile, Function<Entity, T> source) {
      this.profile = profile;
      this.source = source;
   }

   @Override
   public boolean handleEntityCollision(SimulatedProjectile projectile, Entity entity, Vec3 hitVec, Vec3 direction, int sideHit) {
      Entity shooter = projectile.ray.getShooter();
      this.profile.apply(entity, shooter, this.source.apply(shooter), false);
      return true;
   }
}

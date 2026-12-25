package com.fiskmods.heroes.common.projectile.behavior;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import java.util.function.BiFunction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/** Port fiel de ProjectileBehaviorBullet (1.7.10): comportamento de bala — original integral. */
public class ProjectileBehaviorBullet implements ProjectileBehavior, IPiercingProjectileBehavior {
   private final BiFunction<Entity, Hero, Float> damage;
   private final Bullet type;

   public ProjectileBehaviorBullet(BiFunction<Entity, Hero, Float> damage, Bullet type) {
      this.type = type;
      this.damage = (e, h) -> damage.apply(e, h) * Rule.DMGMULT_BULLET.get(e, h) * type.getDamage();
   }

   @Override
   public void handleBlockCollision(SimulatedProjectile projectile, Level world, ProjectileTarget target, Vec3 direction) {
      this.type.getTip().handleBlockCollision(projectile, world, target, direction);
   }

   @Override
   public boolean handleEntityCollision(SimulatedProjectile projectile, Entity entity, Vec3 hitVec, Vec3 direction, int sideHit) {
      return !this.type.getTip().handleEntityCollision(projectile, entity, hitVec, direction, sideHit, this.damage);
   }

   @Override
   public boolean canPierceDurability(SimulatedProjectile projectile, LivingEntity entity) {
      return this.type.getTip().canPierceDurability(projectile, entity, this.type);
   }
}

package com.fiskmods.fisktag.common.projectile.behavior;

import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ProjectileBehaviorFT (1.7.10): func_142014_c vira canHarmPlayer.
 *  NOTA (1.21.1): ScoreEvent.HEADSHOT.add adiado com o engine de partida (a flag headshot e fiel). */
public class ProjectileBehaviorFT implements ProjectileBehavior {
   private final FiskTagWeapon weapon;
   private final ProjectileEntry entry;
   private final boolean scoped;
   private float charge = 1.0F;
   private boolean headshot;
   public Object data;

   public ProjectileBehaviorFT(FiskTagWeapon weapon, ProjectileEntry entry, boolean scoped) {
      this.weapon = weapon;
      this.entry = entry;
      this.scoped = scoped;
   }

   public ProjectileBehaviorFT(FiskTagWeapon weapon, ProjectileEntry entry, Entity entity, float charge) {
      this(weapon, entry, weapon.getScope() != null && Vars.SCOPE_TIMER.get(entity) > 0.0F);
      this.charge = charge;
   }

   public float getCharge() {
      return this.charge;
   }

   public boolean isScoped() {
      return this.scoped;
   }

   public boolean isHeadshot() {
      return this.headshot;
   }

   @Override
   public boolean handleEntityCollision(SimulatedProjectile projectile, Entity entity, Vec3 hitVec, Vec3 direction, int sideHit) {
      Entity shooter = projectile.ray.getShooter();
      if (!entity.level().isClientSide) {
         this.weapon.dispatchSoundAtEntity(entity, SoundTrigger.IMPACT_ENTITY);
      }

      if (this.scoped
         && this.weapon.getScope() != null
         && this.weapon.getScope().allowHeadshots
         && FTHelper.isFiskTagActive(entity.level())
         && FTHelper.isGameInProgress(entity.level())
         && hitVec.y > entity.getY() + entity.getEyeHeight()
         && shooter instanceof Player player) {
         if (!(entity instanceof LivingEntity) || !player.canHarmPlayer((LivingEntity)entity)) {
            // NOTA (1.21.1): ScoreEvent.HEADSHOT.add(player, 15) adiado com a sessao de partida
            this.headshot = true;
         }
      }

      return this.entry.projectile.handleEntityCollision(projectile, this.weapon, this.entry, this, entity, hitVec, direction, sideHit);
   }

   @Override
   public void handleBlockCollision(SimulatedProjectile projectile, Level world, ProjectileTarget target, Vec3 direction) {
      this.entry.projectile.handleBlockCollision(projectile, this.weapon, this.entry, this, world, target, direction);
   }

   @Override
   public boolean handleOtherCollision(SimulatedProjectile projectile, Level world, Object obj, Vec3 hitVec, Vec3 direction, int sideHit) {
      return this.entry.projectile.handleOtherCollision(projectile, this.weapon, this.entry, this, world, obj, hitVec, direction, sideHit);
   }
}

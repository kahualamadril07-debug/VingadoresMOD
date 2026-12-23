package com.fiskmods.fisktag.common.projectile.behavior;

import com.fiskmods.fisktag.common.game.setup.ScoreEvent;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.ProjectileEntry;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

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
      if (!entity.worldObj.isRemote) {
         this.weapon.dispatchSoundAtEntity(entity, SoundTrigger.IMPACT_ENTITY);
      }

      if (this.scoped
         && this.weapon.getScope() != null
         && this.weapon.getScope().allowHeadshots
         && FTHelper.isFiskTagActive(entity.worldObj)
         && FTHelper.isGameInProgress(entity.worldObj)
         && hitVec.yCoord > entity.posY + entity.getEyeHeight()
         && shooter instanceof Player) {
         Player player = (Player)shooter;
         if (!(entity instanceof LivingEntity) || !player.isOnSameTeam((LivingEntity)entity)) {
            ScoreEvent.HEADSHOT.add(player, 15);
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

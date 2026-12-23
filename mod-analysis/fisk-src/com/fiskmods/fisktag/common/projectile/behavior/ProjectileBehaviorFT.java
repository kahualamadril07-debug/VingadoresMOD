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
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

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
      if (!entity.field_70170_p.field_72995_K) {
         this.weapon.dispatchSoundAtEntity(entity, SoundTrigger.IMPACT_ENTITY);
      }

      if (this.scoped
         && this.weapon.getScope() != null
         && this.weapon.getScope().allowHeadshots
         && FTHelper.isFiskTagActive(entity.field_70170_p)
         && FTHelper.isGameInProgress(entity.field_70170_p)
         && hitVec.field_72448_b > entity.field_70163_u + entity.func_70047_e()
         && shooter instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)shooter;
         if (!(entity instanceof EntityLivingBase) || !player.func_142014_c((EntityLivingBase)entity)) {
            ScoreEvent.HEADSHOT.add(player, 15);
            this.headshot = true;
         }
      }

      return this.entry.projectile.handleEntityCollision(projectile, this.weapon, this.entry, this, entity, hitVec, direction, sideHit);
   }

   @Override
   public void handleBlockCollision(SimulatedProjectile projectile, World world, ProjectileTarget target, Vec3 direction) {
      this.entry.projectile.handleBlockCollision(projectile, this.weapon, this.entry, this, world, target, direction);
   }

   @Override
   public boolean handleOtherCollision(SimulatedProjectile projectile, World world, Object obj, Vec3 hitVec, Vec3 direction, int sideHit) {
      return this.entry.projectile.handleOtherCollision(projectile, this.weapon, this.entry, this, world, obj, hitVec, direction, sideHit);
   }
}

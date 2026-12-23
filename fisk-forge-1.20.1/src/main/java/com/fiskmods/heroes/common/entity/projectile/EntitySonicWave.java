package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.SHHelper;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.item.EntityItem;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.entity.projectile.EntityThrowable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public class EntitySonicWave extends ThrowableProjectile implements INonSolid {
   private DamageProfile damageProfile = DamageProfiles.SONIC_WAVES;
   private float knockback;
   private boolean breakGlass;

   public EntitySonicWave(Level world) {
      super(world);
   }

   public EntitySonicWave(Level world, LivingEntity entity, DamageProfile profile, float knockback, boolean breakGlass) {
      super(world, entity);
      this.setSize(0.25F, 0.25F);
      this.setLocationAndAngles(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ, entity.rotationYaw, entity.rotationPitch);
      this.knockback = knockback;
      this.breakGlass = breakGlass;
      this.damageProfile = profile;
      this.posY -= 0.2;
      this.ignoreFrustumCheck = true;
      this.setPosition(this.posX, this.posY, this.posZ);
      this.yOffset = 0.0F;
      float f = 0.4F;
      this.motionX = -Mth.sin(this.rotationYaw / 180.0F * (float) Math.PI)
         * Mth.cos(this.rotationPitch / 180.0F * (float) Math.PI)
         * f;
      this.motionZ = Mth.cos(this.rotationYaw / 180.0F * (float) Math.PI)
         * Mth.cos(this.rotationPitch / 180.0F * (float) Math.PI)
         * f;
      this.motionY = -Mth.sin((this.rotationPitch + this.func_70183_g()) / 180.0F * (float) Math.PI) * f;
      this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, this.func_70182_d(), 1.0F);
   }

   public EntitySonicWave(Level world, LivingEntity entity, DamageProfile profile, float knockback) {
      this(world, entity, profile, knockback, true);
   }

   public boolean isBurning() {
      return false;
   }

   protected float getGravityVelocity() {
      return 0.0F;
   }

   protected float func_70182_d() {
      return 1.0F;
   }

   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      this.knockback = nbt.getFloat("Knockback");
      this.breakGlass = nbt.getBoolean("CanBreakGlass");
      if (nbt.hasKey("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompoundTag("DamageProfile"));
      }
   }

   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setFloat("Knockback", this.knockback);
      nbt.setBoolean("CanBreakGlass", this.breakGlass);
      if (this.damageProfile != null) {
         nbt.setTag("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   public void onUpdate() {
      super.onUpdate();
      float radius = this.getRadius(0.0F);
      if (this.ticksExisted < this.getMaxTicksExisted() - 4) {
         AABB aabb = this.boundingBox.expand(radius, radius, radius);
         List<Entity> list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this.getThrower(), aabb);
         if (!this.worldObj.isRemote) {
            int minX = Mth.floor_double(aabb.minX);
            int maxX = Mth.floor_double(aabb.maxX + 1.0);
            int minY = Mth.floor_double(aabb.minY);
            int maxY = Mth.floor_double(aabb.maxY + 1.0);
            int minZ = Mth.floor_double(aabb.minZ);
            int maxZ = Mth.floor_double(aabb.maxZ + 1.0);
            if (this.worldObj.checkChunksExist(minX, minY, minZ, maxX, maxY, maxZ)) {
               for (int x = minX; x < maxX; x++) {
                  for (int y = minY; y < maxY; y++) {
                     for (int z = minZ; z < maxZ; z++) {
                        Block block = this.worldObj.getBlock(x, y, z);
                        if (block.getMaterial() == Material.glass
                           && this.breakGlass
                           && (!(this.getThrower() instanceof Player) || ((Player)this.getThrower()).canPlayerEdit(x, y, z, 0, null))
                           && GriefRules.CANARYCRY.get()
                           && this.rand.nextInt(10 * Mth.ceiling_double_int(this.getDistance(x + 0.5, y + 0.5, z + 0.5))) == 0) {
                           this.worldObj.breakBlock(x, y, z, true);
                        }
                     }
                  }
               }
            }
         }

         if (!list.isEmpty()) {
            for (Entity entity : list) {
               if (entity instanceof EntityThrownShield) {
                  EntityThrownShield shield = (EntityThrownShield)entity;
                  if (!this.worldObj.isRemote) {
                     ItemEntity entityitem = new ItemEntity(this.worldObj);
                     entityitem.setLocationAndAngles(shield.posX, shield.posY, shield.posZ, 0.0F, 0.0F);
                     entityitem.setEntityItemStack(shield.getShieldItem());
                     this.worldObj.spawnEntityInWorld(entityitem);
                  }

                  shield.setDead();
               }

               if (entity instanceof EntityIcicle) {
                  ((EntityIcicle)entity).shatter();
               }
            }

            if (!this.worldObj.isRemote) {
               for (Entity entity : list) {
                  if (!(entity instanceof EntitySonicWave)) {
                     boolean flag = false;
                     if (entity instanceof LivingEntity) {
                        if (entity != this.getThrower()) {
                           float f = 1.0F - (float)this.ticksExisted / this.getMaxTicksExisted() * 0.6F;
                           this.damageProfile.apply(entity, this.getThrower(), ModDamageSources.SOUND.apply(this.getThrower()), f, false);
                           flag = true;
                        }
                     } else {
                        flag = true;
                     }

                     if (flag) {
                        float mass = entity.width * entity.width * entity.height;
                        float f = this.knockback / Mth.sqrt_float(mass) * (1.0F - (float)this.ticksExisted / this.getMaxTicksExisted());
                        entity.motionX = entity.motionX + (this.posX - this.prevPosX) * f;
                        entity.motionY = entity.motionY + (this.posY - this.prevPosY) * f;
                        entity.motionZ = entity.motionZ + (this.posZ - this.prevPosZ) * f;
                     }
                  }
               }
            }
         }
      }

      if (this.ticksExisted >= this.getMaxTicksExisted()) {
         this.setDead();
      }
   }

   public float getRadius(float partialTicks) {
      float f = this.ticksExisted + partialTicks;
      return Math.max(f / (4.0F + f * f / 20.0F) - 0.25F, 0.125F);
   }

   public float getOpacity(float partialTicks) {
      float ticks = this.ticksExisted + partialTicks;
      int max = this.getMaxTicksExisted();
      return 0.2F * (1.0F - ticks / max);
   }

   public int getMaxTicksExisted() {
      return 15;
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.worldObj, mop)) {
         if (mop.entityHit == null) {
            this.setDead();
         }
      }
   }
}

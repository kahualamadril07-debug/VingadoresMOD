package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.SHHelper;
import java.util.List;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

public class EntitySonicWave extends ThrowableProjectile implements INonSolid {
   private DamageProfile damageProfile = DamageProfiles.SONIC_WAVES;
   private float knockback;
   private boolean breakGlass;

   public EntitySonicWave(Level world) {
      super(world);
   }

   public EntitySonicWave(Level world, LivingEntity entity, DamageProfile profile, float knockback, boolean breakGlass) {
      super(world, entity);
      this.refreshDimensions(0.25F, 0.25F);
      this.moveTo(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ(), entity.yRot, entity.xRot);
      this.knockback = knockback;
      this.breakGlass = breakGlass;
      this.damageProfile = profile;
      this.getY() -= 0.2;
      this.ignoreFrustumCheck = true;
      this.setPos(this.getX(), this.getY(), this.getZ());
      this.yOffset = 0.0F;
      float f = 0.4F;
      this.motionX = -Mth.sin(this.yRot / 180.0F * (float) Math.PI)
         * Mth.cos(this.xRot / 180.0F * (float) Math.PI)
         * f;
      this.motionZ = Mth.cos(this.yRot / 180.0F * (float) Math.PI)
         * Mth.cos(this.xRot / 180.0F * (float) Math.PI)
         * f;
      this.motionY = -Mth.sin((this.xRot + this.func_70183_g()) / 180.0F * (float) Math.PI) * f;
      this.setThrowableHeading(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z, this.func_70182_d(), 1.0F);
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

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.knockback = nbt.getFloat("Knockback");
      this.breakGlass = nbt.getBoolean("CanBreakGlass");
      if (nbt.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.getCompound("DamageProfile"));
      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putFloat("Knockback", this.knockback);
      nbt.putBoolean("CanBreakGlass", this.breakGlass);
      if (this.damageProfile != null) {
         nbt.put("DamageProfile", this.damageProfile.save(new CompoundTag()));
      }
   }

   public void onUpdate() {
      super.onUpdate();
      float radius = this.getRadius(0.0F);
      if (this.tickCount < this.getMaxTicksExisted() - 4) {
         AABB aabb = this.getBoundingBox().expand(radius, radius, radius);
         List<Entity> list = this.level.getEntities(this.getThrower(), aabb);
         if (!this.level.isClientSide) {
            int minX = Mth.floor(aabb.minX);
            int maxX = Mth.floor(aabb.maxX + 1.0);
            int minY = Mth.floor(aabb.minY);
            int maxY = Mth.floor(aabb.maxY + 1.0);
            int minZ = Mth.floor(aabb.minZ);
            int maxZ = Mth.floor(aabb.maxZ + 1.0);
            if (this.level.checkChunksExist(minX, minY, minZ, maxX, maxY, maxZ)) {
               for (int x = minX; x < maxX; x++) {
                  for (int y = minY; y < maxY; y++) {
                     for (int z = minZ; z < maxZ; z++) {
                        Block block = this.level.getBlockState(x, y, z);
                        if (block.defaultBlockState() == Material.glass
                           && this.breakGlass
                           && (!(this.getThrower() instanceof Player) || ((Player)this.getThrower()).mayBuild(x, y, z, 0, null))
                           && GriefRules.CANARYCRY.get()
                           && this.random.nextInt(10 * Mth.ceil(this.distanceTo(x + 0.5, y + 0.5, z + 0.5))) == 0) {
                           this.level.onRemove(x, y, z, true);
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
                  if (!this.level.isClientSide) {
                     ItemEntity entityitem = new ItemEntity(this.level);
                     entityitem.moveTo(shield.getX(), shield.getY(), shield.getZ(), 0.0F, 0.0F);
                     entityitem.setEntityItemStack(shield.getShieldItem());
                     this.level.addFreshEntity(entityitem);
                  }

                  shield.discard();
               }

               if (entity instanceof EntityIcicle) {
                  ((EntityIcicle)entity).shatter();
               }
            }

            if (!this.level.isClientSide) {
               for (Entity entity : list) {
                  if (!(entity instanceof EntitySonicWave)) {
                     boolean flag = false;
                     if (entity instanceof LivingEntity) {
                        if (entity != this.getThrower()) {
                           float f = 1.0F - (float)this.tickCount / this.getMaxTicksExisted() * 0.6F;
                           this.damageProfile.apply(entity, this.getThrower(), ModDamageSources.SOUND.apply(this.getThrower()), f, false);
                           flag = true;
                        }
                     } else {
                        flag = true;
                     }

                     if (flag) {
                        float mass = entity.width * entity.width * entity.height;
                        float f = this.knockback / Mth.sqrt(mass) * (1.0F - (float)this.tickCount / this.getMaxTicksExisted());
                        entity.motionX = entity.getDeltaMovement().x + (this.getX() - this.xo) * f;
                        entity.motionY = entity.getDeltaMovement().y + (this.getY() - this.yo) * f;
                        entity.motionZ = entity.getDeltaMovement().z + (this.getZ() - this.zo) * f;
                     }
                  }
               }
            }
         }
      }

      if (this.tickCount >= this.getMaxTicksExisted()) {
         this.discard();
      }
   }

   public float getRadius(float partialTicks) {
      float f = this.tickCount + partialTicks;
      return Math.max(f / (4.0F + f * f / 20.0F) - 0.25F, 0.125F);
   }

   public float getOpacity(float partialTicks) {
      float ticks = this.tickCount + partialTicks;
      int max = this.getMaxTicksExisted();
      return 0.2F * (1.0F - ticks / max);
   }

   public int getMaxTicksExisted() {
      return 15;
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.level, mop)) {
         if (mop.entityHit == null) {
            this.discard();
         }
      }
   }
}

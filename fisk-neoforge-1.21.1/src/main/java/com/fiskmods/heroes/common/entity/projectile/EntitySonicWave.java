// Port fiel de EntitySonicWave (1.7.10): onda sonora expansiva (dano/empurrão/quebra-vidro).
// NOTA (1.21.1): Material.glass vira AbstractGlassBlock; func_70186_c vira shootFromRotation.
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.SHHelper;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class EntitySonicWave extends ThrowableItemProjectile implements INonSolid {
   private DamageProfile damageProfile = DamageProfiles.SONIC_WAVES;
   private float knockback;
   private boolean breakGlass;

   public EntitySonicWave(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
      this.setNoGravity(true);
   }

   public void initWave(LivingEntity entity, DamageProfile profile, float knockback, boolean breakGlass) {
      this.setOwner(entity);
      this.setPos(entity.getX(), entity.getY() + entity.getEyeHeight() - 0.2, entity.getZ());
      this.setYRot(entity.getYRot());
      this.setXRot(entity.getXRot());
      this.knockback = knockback;
      this.breakGlass = breakGlass;
      this.damageProfile = profile;
      this.noCulling = true;
      this.setDeltaMovement(0.0, 0.0, 0.0);
      this.shootFromRotation(entity, entity.getXRot(), entity.getYRot(), 0.0F, 1.0F, 1.0F);
   }

   public void initWave(LivingEntity entity, DamageProfile profile, float knockback) {
      this.initWave(entity, profile, knockback, true);
   }

   @Override
   protected Item getDefaultItem() {
      return Items.AIR;
   }

   // NOTA (1.21.1): Entity.getGravity() e final — gravidade manual no tick (padrao F6y)
   protected float getGravityVelocity() {
      return 0.0F;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("Knockback", this.knockback);
      compound.putBoolean("CanBreakGlass", this.breakGlass);
      if (this.damageProfile != null) {
         compound.put("DamageProfile", this.damageProfile.writeToNBT(new CompoundTag()));
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.knockback = compound.getFloat("Knockback");
      this.breakGlass = compound.getBoolean("CanBreakGlass");
      if (compound.contains("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(compound.getCompound("DamageProfile"));
      }
   }

   @Override
   public void tick() {
      super.tick();
      Vec3 gravityMotion = this.getDeltaMovement();
      this.setDeltaMovement(gravityMotion.x, gravityMotion.y - this.getGravityVelocity(), gravityMotion.z);
      float radius = this.getRadius(0.0F);
      if (this.tickCount < this.getMaxTicksExisted() - 4) {
         AABB aabb = this.getBoundingBox().inflate(radius, radius, radius);
         List<Entity> list = this.level().getEntities(this.getOwner(), aabb);
         if (!this.level().isClientSide()) {
            BlockPos min = BlockPos.containing(aabb.minX, aabb.minY, aabb.minZ);
            BlockPos max = BlockPos.containing(aabb.maxX, aabb.maxY, aabb.maxZ);
            if (this.level().hasChunksAt(min, max)) {
               for (int x = min.getX(); x < max.getX(); x++) {
                  for (int y = min.getY(); y < max.getY(); y++) {
                     for (int z = min.getZ(); z < max.getZ(); z++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        BlockState block = this.level().getBlockState(pos);
                        if ((block.getBlock() instanceof net.minecraft.world.level.block.TransparentBlock && !(block.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock) && !(block.getBlock() instanceof net.minecraft.world.level.block.IceBlock))
                           && this.breakGlass
                           && (!(this.getOwner() instanceof Player player) || player.mayUseItemAt(pos, Direction.DOWN, ItemStack.EMPTY))
                           && GriefRules.CANARYCRY.get()
                           && this.getRandom().nextInt(10 * Mth.floor(Math.sqrt(this.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)))) == 0) {
                           this.level().destroyBlock(pos, true, this);
                        }
                     }
                  }
               }
            }
         }

         if (!list.isEmpty()) {
            for (Entity entity : list) {
               if (entity instanceof EntityThrownShield shield) {
                  if (!this.level().isClientSide()) {
                     ItemEntity entityitem = new ItemEntity(this.level(), shield.getX(), shield.getY(), shield.getZ(), shield.getShieldItem());
                     entityitem.setDeltaMovement(0.0, 0.0, 0.0);
                     this.level().addFreshEntity(entityitem);
                  }

                  shield.discard();
               }

               if (entity instanceof EntityIcicle icicle) {
                  icicle.shatter();
               }
            }

            if (!this.level().isClientSide()) {
               for (Entity entity : list) {
                  if (!(entity instanceof EntitySonicWave)) {
                     boolean flag = false;
                     if (entity instanceof LivingEntity) {
                        if (entity != this.getOwner()) {
                           float f = 1.0F - (float)this.tickCount / this.getMaxTicksExisted() * 0.6F;
                           this.damageProfile.apply(entity, this.getOwner(), ModDamageSources.SOUND.apply(this.getOwner()), f, false);
                           flag = true;
                        }
                     } else {
                        flag = true;
                     }

                     if (flag) {
                        float mass = entity.getBbWidth() * entity.getBbWidth() * entity.getBbHeight();
                        float f = this.knockback / (float) Math.cbrt(mass) * (1.0F - (float)this.tickCount / this.getMaxTicksExisted());
                        Vec3 delta = this.position().subtract(this.xo, this.yo, this.zo);
                        entity.push(delta.x * f, delta.y * f, delta.z * f);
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

   @Override
   protected void onHitBlock(BlockHitResult result) {
      if (!SHHelper.shouldIgnoreCollision(this.level(), result)) {
         this.discard();
      }
   }
}

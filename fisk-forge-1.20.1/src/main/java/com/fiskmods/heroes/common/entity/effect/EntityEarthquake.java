package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import io.netty.buffer.ByteBuf;
import com.fiskmods.heroes.common.command.IEntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class EntityEarthquake extends AbstractEntityCastEffect {
   private DamageProfile damageProfile = DamageProfiles.EARTHQUAKE;
   private float radius;
   private float knockback;
   private int duration;

   public EntityEarthquake(Level world) {
      super(world);
      this.noClip = true;
   }

   public EntityEarthquake(Level world, LivingEntity entity, Vec3 vec3, DamageProfile profile, float radius, float knockback, int duration) {
      super(world, entity, vec3);
      this.radius = radius;
      this.knockback = knockback;
      this.duration = duration;
      this.damageProfile = profile;
      this.noClip = true;
   }

   public void onUpdate() {
      if (this.tickCount > this.duration) {
         this.discard();
      } else if (this.tickCount % (this.random.nextInt(5) + 1) == 0) {
         int r = Mth.floor(this.radius);

         for (int i = -r; i <= r; i++) {
            for (int j = -r; j <= r; j++) {
               for (int k = -r; k <= r; k++) {
                  int x = Mth.floor(this.getX()) + i;
                  int y = Mth.floor(this.getY()) + j;
                  int z = Mth.floor(this.getZ()) + k;
                  if (!this.level.isEmptyBlock(x, y - 1, z) && this.level.isEmptyBlock(x, y, z) && this.random.nextInt(200) == 0) {
                     this.level
                        .spawnParticle(
                           "largeexplode",
                           x + this.random.nextDouble(),
                           y + this.random.nextDouble(),
                           z + this.random.nextDouble(),
                           0.0,
                           0.0,
                           0.0
                        );
                     this.level
                        .playSound(
                           x + this.random.nextDouble(),
                           y + this.random.nextDouble(),
                           z + this.random.nextDouble(),
                           "random.explode",
                           0.5F,
                           1.0F - this.random.nextFloat() * 0.5F,
                           false
                        );
                  }
               }
            }
         }

         if (!this.level.isClientSide) {
            for (LivingEntity entity : this.level
               .selectEntitiesWithinAABB(
                  LivingEntity.class,
                  AABB.getBoundingBox(
                     this.getX() - this.radius,
                     this.getY() - this.radius / 2.0F,
                     this.getZ() - this.radius,
                     this.getX() + this.radius,
                     this.getY() + this.radius / 2.0F,
                     this.getZ() + this.radius
                  ),
                  IEntitySelector.selectAnything
               )) {
               if (entity.onGround && !Modifier.EARTHQUAKE.test(entity)) {
                  entity.motionX = entity.getDeltaMovement().x + (this.random.nextDouble() - 0.5) * this.knockback;
                  entity.motionZ = entity.getDeltaMovement().z + (this.random.nextDouble() - 0.5) * this.knockback;
                  entity.motionY = entity.getDeltaMovement().y + this.random.nextDouble() * this.knockback * 0.5;
                  entity.hurtResistantTime = 0;
                  this.damageProfile.apply(entity, this.casterEntity, ModDamageSources.TREMOR.apply(this.casterEntity), false);
               }
            }
         }
      }
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      super.writeSpawnData(buf);
      buf.writeFloat(this.radius);
      buf.writeInt(this.duration);
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      super.readSpawnData(buf);
      this.radius = buf.readFloat();
      this.duration = buf.readInt();
   }
}

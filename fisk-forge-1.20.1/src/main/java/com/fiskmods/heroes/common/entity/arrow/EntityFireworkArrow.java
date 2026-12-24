package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

public class EntityFireworkArrow extends EntityTrickArrow {
   private int fireworkAge;
   private int lifetime;
   private int strength;
   private float radius;

   public EntityFireworkArrow(Level world) {
      super(world);
   }

   public EntityFireworkArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityFireworkArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityFireworkArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      this.fireworkAge++;
      if (this.fireworkAge > this.lifetime) {
         this.trigger(null);
      }
   }

   @Override
   public EntityTrickArrow setArrowItem(ItemStack stack) {
      boolean flag = stack != null && !ItemStack.areItemStackTagsEqual(stack, this.getArrowItem());
      super.setArrowItem(stack);
      if (flag) {
         CompoundTag firework = this.getFireworksTag();
         List<Integer> types = new ArrayList<>();
         boolean flicker = false;
         boolean trail = false;
         int flight = 1;
         if (firework != null) {
            flight += firework.getByte("Flight");
            if (firework.contains("Explosions", 9)) {
               ListTag explosions = firework.getList("Explosions", 10);

               for (int i = 0; i < explosions.size(); i++) {
                  CompoundTag tag = explosions.getCompound(i);
                  flicker |= tag.getBoolean("Flicker");
                  trail |= tag.getBoolean("Trail");
                  types.add(Integer.valueOf(tag.getByte("Type")));
               }
            }
         }

         this.lifetime = (10 * flight + this.random.nextInt(6) + this.random.nextInt(7)) / 2;
         this.strength = 120;
         if (flicker) {
            this.strength += 20;
         }

         if (trail) {
            this.strength += 30;
         }

         for (Integer type : types) {
            switch (type) {
               case 1:
                  this.radius = Math.max(this.radius, 8.0F);
                  break;
               case 2:
                  this.radius = Math.max(this.radius, 5.0F);
                  break;
               case 3:
               default:
                  this.radius = Math.max(this.radius, 4.0F);
                  break;
               case 4:
                  this.strength += 20;
                  this.radius = Math.max(this.radius, 3.0F);
            }
         }
      }

      return this;
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
      if (mop.entityHit != null && mop.hitVec != null) {
         double x = mop.hitVec.x;
         double y = mop.hitVec.y + mop.entityHit.height / 2.0F;
         double z = mop.hitVec.z;
         float f = 0.5F;
         this.posX = this.getX() + (x - this.getX()) * f;
         this.posY = this.getY() + (y - this.getY()) * f;
         this.posZ = this.getZ() + (z - this.getZ()) * f;
      }

      this.trigger(mop.entityHit);
   }

   @Override
   public boolean onCaught(LivingEntity entity) {
      this.trigger(entity);
      return true;
   }

   @SideOnly(Side.CLIENT)
   public void handleHealthUpdate(byte b) {
      if (b == 17 && this.level.isClientSide && this.getArrowItem() != null) {
         CompoundTag firework = this.getFireworksTag();
         if (firework != null) {
            this.level
               .makeFireworks(this.getX(), this.getY(), this.getZ(), this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z, firework);
         }
      }

      super.handleHealthUpdate(b);
   }

   public void trigger(Entity entityHit) {
      if (!this.level.isClientSide) {
         this.level.setEntityState(this, (byte)17);
         this.discard();
      }

      if (this.radius > 0.0F) {
         AABB aabb = this.getBoundingBox()
            .expand(this.radius, this.radius, this.radius)
            .contract(this.width / 2.0F, this.height / 2.0F, this.width / 2.0F);
         List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, aabb);
         LivingEntity shooter = null;
         if (this.getShooter() instanceof LivingEntity) {
            shooter = (LivingEntity)this.getShooter();
         }

         for (LivingEntity entity : list) {
            if (entity instanceof Creeper) {
               ((Creeper)entity).func_146079_cb();
            } else {
               float amount = entity == entityHit ? 1.0F : FiskMath.getScaledDistance(Vectors.centerOf(this), Vectors.centerOf(entity), this.radius);
               StatusEffect.add(entity, StatEffect.FLASHBANG, Mth.ceil(amount * this.strength), 0);
            }
         }
      }
   }

   public CompoundTag getFireworksTag() {
      CompoundTag nbttagcompound = null;
      ItemStack stack = ItemTrickArrow.getItem(this.getArrowItem());
      if (stack == null) {
         stack = new ItemStack(Items.fireworks);
         stack.setTag(new CompoundTag());
      }

      if (stack != null && stack.hasTag()) {
         nbttagcompound = stack.getTag().getCompound("Fireworks");
      }

      return nbttagcompound;
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putInt("Life", this.fireworkAge);
      compound.putInt("LifeTime", this.lifetime);
      compound.putInt("Strength", this.strength);
      compound.putFloat("Radius", this.radius);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.fireworkAge = compound.contains("Life", 3) ? compound.getInt("Life") : this.fireworkAge;
      this.lifetime = compound.contains("LifeTime", 3) ? compound.getInt("LifeTime") : this.lifetime;
      this.strength = compound.contains("Strength", 3) ? compound.getInt("Strength") : this.strength;
      this.radius = compound.contains("Radius", 5) ? compound.getFloat("Radius") : this.radius;
   }
}

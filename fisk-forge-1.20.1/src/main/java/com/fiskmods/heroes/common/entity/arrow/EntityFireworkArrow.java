package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.monster.EntityCreeper;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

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
            if (firework.hasKey("Explosions", 9)) {
               ListTag explosions = firework.getTagList("Explosions", 10);

               for (int i = 0; i < explosions.tagCount(); i++) {
                  CompoundTag tag = explosions.getCompoundTagAt(i);
                  flicker |= tag.getBoolean("Flicker");
                  trail |= tag.getBoolean("Trail");
                  types.add(Integer.valueOf(tag.getByte("Type")));
               }
            }
         }

         this.lifetime = (10 * flight + this.rand.nextInt(6) + this.rand.nextInt(7)) / 2;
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
         double x = mop.hitVec.xCoord;
         double y = mop.hitVec.yCoord + mop.entityHit.height / 2.0F;
         double z = mop.hitVec.zCoord;
         float f = 0.5F;
         this.posX = this.posX + (x - this.posX) * f;
         this.posY = this.posY + (y - this.posY) * f;
         this.posZ = this.posZ + (z - this.posZ) * f;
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
      if (b == 17 && this.worldObj.isRemote && this.getArrowItem() != null) {
         CompoundTag firework = this.getFireworksTag();
         if (firework != null) {
            this.worldObj
               .makeFireworks(this.posX, this.posY, this.posZ, this.motionX, this.motionY, this.motionZ, firework);
         }
      }

      super.handleHealthUpdate(b);
   }

   public void trigger(Entity entityHit) {
      if (!this.worldObj.isRemote) {
         this.worldObj.setEntityState(this, (byte)17);
         this.setDead();
      }

      if (this.radius > 0.0F) {
         AABB aabb = this.boundingBox
            .expand(this.radius, this.radius, this.radius)
            .contract(this.width / 2.0F, this.height / 2.0F, this.width / 2.0F);
         List<LivingEntity> list = this.worldObj.getEntitiesWithinAABB(LivingEntity.class, aabb);
         LivingEntity shooter = null;
         if (this.getShooter() instanceof LivingEntity) {
            shooter = (LivingEntity)this.getShooter();
         }

         for (LivingEntity entity : list) {
            if (entity instanceof Creeper) {
               ((Creeper)entity).func_146079_cb();
            } else {
               float amount = entity == entityHit ? 1.0F : FiskMath.getScaledDistance(Vectors.centerOf(this), Vectors.centerOf(entity), this.radius);
               StatusEffect.add(entity, StatEffect.FLASHBANG, Mth.ceiling_float_int(amount * this.strength), 0);
            }
         }
      }
   }

   public CompoundTag getFireworksTag() {
      CompoundTag nbttagcompound = null;
      ItemStack stack = ItemTrickArrow.getItem(this.getArrowItem());
      if (stack == null) {
         stack = new ItemStack(Items.fireworks);
         stack.setTagCompound(new CompoundTag());
      }

      if (stack != null && stack.hasTagCompound()) {
         nbttagcompound = stack.getTagCompound().getCompoundTag("Fireworks");
      }

      return nbttagcompound;
   }

   @Override
   public void writeEntityToNBT(CompoundTag compound) {
      super.writeEntityToNBT(compound);
      compound.setInteger("Life", this.fireworkAge);
      compound.setInteger("LifeTime", this.lifetime);
      compound.setInteger("Strength", this.strength);
      compound.setFloat("Radius", this.radius);
   }

   @Override
   public void readEntityFromNBT(CompoundTag compound) {
      super.readEntityFromNBT(compound);
      this.fireworkAge = compound.hasKey("Life", 3) ? compound.getInteger("Life") : this.fireworkAge;
      this.lifetime = compound.hasKey("LifeTime", 3) ? compound.getInteger("LifeTime") : this.lifetime;
      this.strength = compound.hasKey("Strength", 3) ? compound.getInteger("Strength") : this.strength;
      this.radius = compound.hasKey("Radius", 5) ? compound.getFloat("Radius") : this.radius;
   }
}

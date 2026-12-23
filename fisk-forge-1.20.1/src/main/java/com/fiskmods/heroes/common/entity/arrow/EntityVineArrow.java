package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.entity.EntityGrappleRope;
import com.fiskmods.heroes.common.network.MessageGrappleArrowCut;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.level.Level;

public class EntityVineArrow extends EntityGrappleArrow {
   public EntityVineArrow(Level world) {
      super(world);
   }

   public EntityVineArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityVineArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityVineArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      this.update();
      if (this.getIsSnake()) {
         for (Entity entity : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox)) {
            if (entity instanceof LivingEntity) {
               AABB aabb = entity.boundingBox.copy();
               aabb.maxY = aabb.minY + this.height;
               if (aabb.intersectsWith(this.boundingBox)) {
                  entity.attackEntityFrom(ModDamageSources.SNAKE, Rule.DMG_SNAKE.get());
               }
            }
         }
      }
   }

   @Override
   public void inEntityUpdate(LivingEntity living) {
      if (!this.getIsSnake()) {
         super.inEntityUpdate(living);
         boolean prev = this.getIsCableCut();
         this.update();
         if (this.getIsCableCut() && !prev) {
            SHNetworkManager.wrapper.sendToDimension(new MessageGrappleArrowCut(living, this), living.dimension);
         }
      } else {
         this.ticksExisted++;
         if (++this.ticksInGround == 1200) {
            this.setDead();
         }
      }
   }

   protected void update() {
      if (!this.worldObj.isRemote
         && this.ticksInGround > 0
         && !this.getIsSnake()
         && !this.getIsCableCut()
         && this.rand.nextInt(Math.max(100 - this.ticksInGround, 10)) == 0) {
         this.setIsCableCut(true);
         this.worldObj.playSoundAtEntity(this.getShooter(), SHSounds.ENTITY_ARROW_VINE_SNAP.toString(), 1.0F, 0.8F);
      }
   }

   @Override
   public EntityGrappleRope makeCable(LivingEntity living, Player player) {
      return super.makeCable(living, player).setColor(3558691, 2702363);
   }

   @Override
   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      this.setIsSnake(nbt.getBoolean("Snake"));
   }

   @Override
   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setBoolean("Snake", this.getIsSnake());
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(20, (byte)0);
   }

   public boolean getIsSnake() {
      return this.dataWatcher.getWatchableObjectByte(20) > 0;
   }

   public void setIsSnake(boolean flag) {
      this.dataWatcher.updateObject(20, (byte)(flag ? 1 : 0));
   }
}

package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.entity.EntityGrappleRope;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.monster.EntityEnderman;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.S2BPacketChangeGameState;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class EntityGrappleArrow extends EntityTrickArrow {
   public float fireSpread;

   public EntityGrappleArrow(Level world) {
      super(world);
   }

   public EntityGrappleArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityGrappleArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityGrappleArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void init(LivingEntity shooter, boolean horizontalBow) {
      super.init(shooter, horizontalBow);
      this.ignoreFrustumCheck = true;
      this.renderDistanceWeight = 20.0;
   }

   public void update(Player player, Hero hero, ItemStack heldItem) {
      if (!this.getIsCableCut()) {
         if (heldItem == null || heldItem.getItem() != ModItems.compoundBow || player.swingProgress > 0.0F) {
            this.setIsCableCut(true);
            player.worldObj.playSoundAtEntity(player, SHSounds.ENTITY_ARROW_GRAPPLE_DISCONNECT.toString(), 1.0F, 0.8F);
         }

         if (this.inGround && (!(this instanceof EntityVineArrow) || !((EntityVineArrow)this).getIsSnake())) {
            Entity e = player;
            Vec3 v = Vec3.createVectorHelper(
                  this.posX - player.posX, this.posY - player.posY, this.posZ - player.posZ
               )
               .normalize();
            double d = 0.9;
            double d1 = 0.35;
            v = Vectors.multiply(v, Math.min(this.getDistanceToEntity(player) / 4.0F, 1.0F) * d1);
            e.motionX = e.motionX * d + v.xCoord;
            e.motionY = e.motionY * d + v.yCoord;
            e.motionZ = e.motionZ * d + v.zCoord;
            if (e.motionY >= 0.0 || v.yCoord >= 0.0) {
               e.fallDistance = 0.0F;
            }
         }
      }
   }

   @Override
   public void onCollideWithPlayer(Player player) {
      if (this.getIsCableCut()) {
         super.onCollideWithPlayer(player);
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (mop.entityHit != null && mop.entityHit != this.getShooter()) {
         this.shootingEntity = this.getShooter();
         if (this.isBurning() && this.canTargetEntity(mop.entityHit)) {
            SHHelper.ignite(mop.entityHit, 5);
         }

         if (mop.entityHit instanceof LivingEntity && !(mop.entityHit instanceof EntityEnderman)) {
            this.handlePostDamageEffects((LivingEntity)mop.entityHit);
            if (this.shootingEntity instanceof ServerPlayer && mop.entityHit != this.shootingEntity && mop.entityHit instanceof Player) {
               ((ServerPlayer)this.shootingEntity).playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(6, 0.0F));
            }
         }

         this.playSound("random.bowhit", 1.0F, 1.2F / (this.rand.nextFloat() * 0.2F + 0.9F));
         if (this.canTargetEntity(mop.entityHit)) {
            this.setDead();
         }
      }
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (!this.getIsCableCut() && (this.getShooter() == null || !this.getShooter().isEntityAlive())) {
         this.setIsCableCut(true);
      }

      if (this.isBurning()) {
         if (this.fireSpread < 1.0F) {
            this.fireSpread += 0.025F;
            this.fireSpread = Mth.clamp_float(this.fireSpread, 0.0F, 1.0F);
         } else if (!this.getIsCableCut()) {
            this.setIsCableCut(true);
         }
      }
   }

   @Override
   protected int getLifespan() {
      return 6000;
   }

   public boolean isBurning() {
      return this.fireSpread > 0.0F && !this.getIsCableCut() || super.isBurning();
   }

   @Override
   public void inEntityUpdate(LivingEntity living) {
      super.inEntityUpdate(living);
      if (this.getShooter() instanceof Player) {
         Player player = (Player)this.getShooter();
         if (!this.getIsCableCut()) {
            if (player.getHeldItem() == null || player.getHeldItem().getItem() != ModItems.compoundBow || player.swingProgress > 0.0F) {
               this.setIsCableCut(true);
               player.worldObj.playSoundAtEntity(player, SHSounds.ENTITY_ARROW_GRAPPLE_DISCONNECT.toString(), 1.0F, 0.8F);
            }

            if (this.prevPosX == this.posX && this.prevPosY == this.posY && this.prevPosZ == this.posZ) {
               player.fallDistance = 0.0F;
               player.motionX = player.motionX + (this.posX - player.posX) / 60.0;
               player.motionY = player.motionY + (this.posY - player.posY) / 60.0;
               player.motionZ = player.motionZ + (this.posZ - player.posZ) / 60.0;
               if (player.getDistanceToEntity(living) > 10.0F) {
                  living.fallDistance = 0.0F;
                  living.motionX = living.motionX + (player.posX - this.posX) / 100.0;
                  living.motionY = living.motionY + (player.posY - this.posY) / 100.0;
                  living.motionZ = living.motionZ + (player.posZ - this.posZ) / 100.0;
               }
            }

            this.worldObj.spawnEntityInWorld(this.makeCable(living, player));
         }
      }
   }

   public EntityGrappleRope makeCable(LivingEntity living, Player player) {
      return new EntityGrappleRope(this.worldObj, living, player);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(19, (byte)0);
   }

   public boolean getIsCableCut() {
      return this.dataWatcher.getWatchableObjectByte(19) > 0;
   }

   public void setIsCableCut(boolean flag) {
      this.dataWatcher.updateObject(19, (byte)(flag ? 1 : 0));
   }

   @Override
   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      this.setIsCableCut(nbt.getBoolean("IsCableCut"));
      this.fireSpread = nbt.getFloat("FireSpread");
   }

   @Override
   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setBoolean("IsCableCut", this.getIsCableCut());
      nbt.setFloat("FireSpread", this.fireSpread);
   }
}

package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.entity.EntityGrappleRope;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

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
            player.level.playSound(player, SHSounds.ENTITY_ARROW_GRAPPLE_DISCONNECT.toString(), 1.0F, 0.8F);
         }

         if (this.inGround && (!(this instanceof EntityVineArrow) || !((EntityVineArrow)this).getIsSnake())) {
            Entity e = player;
            Vec3 v = Vec3.create(
                  this.getX() - player.getX(), this.getY() - player.getY(), this.getZ() - player.getZ()
               )
               .normalize();
            double d = 0.9;
            double d1 = 0.35;
            v = Vectors.multiply(v, Math.min(this.getDistanceToEntity(player) / 4.0F, 1.0F) * d1);
            e.motionX = e.getDeltaMovement().x * d + v.x;
            e.motionY = e.getDeltaMovement().y * d + v.y;
            e.motionZ = e.getDeltaMovement().z * d + v.z;
            if (e.getDeltaMovement().y >= 0.0 || v.y >= 0.0) {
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
         this.owner = this.getShooter();
         if (this.isBurning() && this.canTargetEntity(mop.entityHit)) {
            SHHelper.ignite(mop.entityHit, 5);
         }

         if (mop.entityHit instanceof LivingEntity && !(mop.entityHit instanceof EnderMan)) {
            this.handlePostDamageEffects((LivingEntity)mop.entityHit);
            if (this.owner instanceof ServerPlayer && mop.entityHit != this.owner && mop.entityHit instanceof Player) {
               ((ServerPlayer)this.owner).playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(6, 0.0F));
            }
         }

         this.playSound("random.bowhit", 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
         if (this.canTargetEntity(mop.entityHit)) {
            this.discard();
         }
      }
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (!this.getIsCableCut() && (this.getShooter() == null || !this.getShooter().isAlive())) {
         this.setIsCableCut(true);
      }

      if (this.isBurning()) {
         if (this.fireSpread < 1.0F) {
            this.fireSpread += 0.025F;
            this.fireSpread = Mth.clamp(this.fireSpread, 0.0F, 1.0F);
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
            if (player.getMainHandItem() == null || player.getMainHandItem().getItem() != ModItems.compoundBow || player.swingProgress > 0.0F) {
               this.setIsCableCut(true);
               player.level.playSound(player, SHSounds.ENTITY_ARROW_GRAPPLE_DISCONNECT.toString(), 1.0F, 0.8F);
            }

            if (this.xo == this.getX() && this.yo == this.getY() && this.zo == this.getZ()) {
               player.fallDistance = 0.0F;
               player.motionX = player.getDeltaMovement().x + (this.getX() - player.getX()) / 60.0;
               player.motionY = player.getDeltaMovement().y + (this.getY() - player.getY()) / 60.0;
               player.motionZ = player.getDeltaMovement().z + (this.getZ() - player.getZ()) / 60.0;
               if (player.getDistanceToEntity(living) > 10.0F) {
                  living.fallDistance = 0.0F;
                  living.motionX = living.getDeltaMovement().x + (player.getX() - this.getX()) / 100.0;
                  living.motionY = living.getDeltaMovement().y + (player.getY() - this.getY()) / 100.0;
                  living.motionZ = living.getDeltaMovement().z + (player.getZ() - this.getZ()) / 100.0;
               }
            }

            this.level.addFreshEntity(this.makeCable(living, player));
         }
      }
   }

   public EntityGrappleRope makeCable(LivingEntity living, Player player) {
      return new EntityGrappleRope(this.level, living, player);
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.addObject(19, (byte)0);
   }

   public boolean getIsCableCut() {
      return this.entityData.getWatchableObjectByte(19) > 0;
   }

   public void setIsCableCut(boolean flag) {
      this.entityData.updateObject(19, (byte)(flag ? 1 : 0));
   }

   @Override
   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.setIsCableCut(nbt.getBoolean("IsCableCut"));
      this.fireSpread = nbt.getFloat("FireSpread");
   }

   @Override
   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putBoolean("IsCableCut", this.getIsCableCut());
      nbt.putFloat("FireSpread", this.fireSpread);
   }
}

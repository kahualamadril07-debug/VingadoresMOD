package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.Level;

public class EntityProjectile extends EntityTrickArrow {
   public EntityProjectile(Level world) {
      super(world);
   }

   public EntityProjectile(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityProjectile(Level world, LivingEntity shooter) {
      super(world, shooter, 1.0F);
   }

   @Override
   public ItemStack getArrowItem() {
      return null;
   }

   @Override
   public EntityTrickArrow setArrowItem(ItemStack stack) {
      return this;
   }

   @Override
   public String getHero() {
      return "";
   }

   @Override
   public EntityTrickArrow setHero(String s) {
      return this;
   }

   @Override
   protected void defineSynchedData() {
   }

   public void setIsCritical(boolean flag) {
   }

   public boolean getIsCritical() {
      return false;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.ticksInGround >= this.getLifespan() && this.getDamage() > 0.0) {
         this.discard();
      }
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      int k = this.getKnockbackStrength();
      if (k > 0) {
         float f3 = Mth.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (f3 > 0.0F) {
            double knockback = k * 0.6F / f3;
            entityHit.push(this.motionX * knockback, 0.1, this.motionZ * knockback);
         }
      }

      if (this.shootingEntity instanceof LivingEntity) {
         EnchantmentHelper.func_151384_a(entityHit, this.shootingEntity);
         EnchantmentHelper.func_151385_b((LivingEntity)this.shootingEntity, entityHit);
      }
   }

   @Override
   protected void onImpactEntity(MovingObjectPosition mop) {
      if (mop.entityHit != null && !(mop.entityHit instanceof HangingEntity)) {
         this.shootingEntity = this.getShooter();
         float dmg = this.calculateDamage(mop.entityHit);
         if (dmg > 0.0F) {
            if (this.isBurningInternal() && this.canTargetEntity(mop.entityHit)) {
               SHHelper.ignite(mop.entityHit, 5);
            }

            if (mop.entityHit.hurt(this.getDamageSource(mop.entityHit), dmg)) {
               if (mop.entityHit instanceof LivingEntity) {
                  this.handlePostDamageEffects((LivingEntity)mop.entityHit);
                  if (this.shootingEntity instanceof ServerPlayer && mop.entityHit != this.shootingEntity && mop.entityHit instanceof Player) {
                     ((ServerPlayer)this.shootingEntity).playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(6, 0.0F));
                  }
               }

               if (this.canTargetEntity(mop.entityHit)) {
                  this.discard();
               }
            } else {
               this.motionX *= -0.1F;
               this.motionY *= -0.1F;
               this.motionZ *= -0.1F;
               this.yRot += 180.0F;
               this.yRotO += 180.0F;
               this.ticksInAir = 0;
            }
         }
      }
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      this.xTile = mop.blockX;
      this.yTile = mop.blockY;
      this.zTile = mop.blockZ;
      this.inTile = this.level.getBlockState(this.xTile, this.yTile, this.zTile);
      this.inData = this.level.getBlockMetadata(this.xTile, this.yTile, this.zTile);
      this.motionX = (float)(mop.hitVec.x - this.posX);
      this.motionY = (float)(mop.hitVec.y - this.posY);
      this.motionZ = (float)(mop.hitVec.z - this.posZ);
      float f2 = Mth.sqrt_double(
         this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ
      );
      this.posX = this.posX - this.motionX / f2 * 0.05F;
      this.posY = this.posY - this.motionY / f2 * 0.05F;
      this.posZ = this.posZ - this.motionZ / f2 * 0.05F;
      this.inGround = true;
      this.arrowShake = 7;
      this.setIsCritical(false);
      if (this.inTile.defaultBlockState() != Material.air) {
         this.inTile.entityInside(this.level, this.xTile, this.yTile, this.zTile, this);
      }
   }

   @Override
   public void onCollideWithPlayer(Player player) {
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      compound.putShort("xTile", (short)this.xTile);
      compound.putShort("yTile", (short)this.yTile);
      compound.putShort("zTile", (short)this.zTile);
      compound.putShort("life", (short)this.ticksInGround);
      compound.putInt("inTile", Block.getIdFromBlock(this.inTile));
      compound.putByte("inData", (byte)this.inData);
      compound.putByte("shake", (byte)this.arrowShake);
      compound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
      compound.putDouble("damage", this.getDamage());
      if ((this.shooterName == null || this.shooterName.length() == 0) && this.shootingEntity instanceof Player) {
         this.shooterName = this.shootingEntity.getName();
      }

      compound.putString("shooter", this.shooterName == null ? "" : this.shooterName);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      this.xTile = compound.getShort("xTile");
      this.yTile = compound.getShort("yTile");
      this.zTile = compound.getShort("zTile");
      this.ticksInGround = compound.getShort("life");
      this.inTile = Block.getBlockById(compound.getInt("inTile"));
      this.inData = compound.getByte("inData") & 255;
      this.arrowShake = compound.getByte("shake") & 255;
      this.inGround = compound.getByte("inGround") == 1;
      this.shooterName = compound.getString("shooter");
      this.setDamage(compound.getDouble("damage"));
      if (this.shooterName != null && this.shooterName.length() == 0) {
         this.shooterName = null;
      }
   }
}

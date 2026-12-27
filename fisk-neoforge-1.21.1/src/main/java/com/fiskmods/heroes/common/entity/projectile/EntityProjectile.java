// Port fiel de EntityProjectile (1.7.10): projétil-bala legado (Batarang/webs/ganchos).
// NOTA (1.21.1): EntityArrow -> AbstractArrow; life vira tickCount (precedente F6y);
// knockbackStrength/campos de impacto sao da base 1.7 (EntityTrickArrow original — lote
// das flechas truque completa os hooks la); thorns/arthropod sem hook moderno (NOTA F7/ASM);
// S2BPacketChangeGameState (rede F7) adiado; metadata de bloco (inData) nao existe — 0.
// O shake visual do cravamento nao tem campo no AbstractArrow — campo proprio + NBT.
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class EntityProjectile extends EntityTrickArrow {
   public int xTile;
   public int yTile;
   public int zTile;
   public int shake;
   public boolean inGround;
   public Block inTile = Blocks.AIR;
   private int knockbackStrength;
   private double damage;
   public String shooterName;

   public EntityProjectile(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   public ItemStack getArrowItem() {
      return ItemStack.EMPTY; // fiel: null original (EMPTY e o "nulo" do 1.21.1)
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
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
   }

   public void setCrit(boolean flag) {
   }

   public boolean isCrit() {
      return false;
   }

   protected int getLifespan() {
      return 1200;
   }

   // fiel: func_70240_a/getKnockbackStrength (força de knockback do projétil)
   public void setKnockbackStrength(int value) {
      this.knockbackStrength = value;
   }

   public int getKnockbackStrength() {
      return this.knockbackStrength;
   }

   // fiel: getDamage/setDamage do EntityArrow 1.7 (sem equivalente no AbstractArrow 1.21.1)
   public double getDamage() {
      return this.damage;
   }

   public void setDamage(double damage) {
      this.damage = damage;
   }

   protected DamageSource getDamageSource(Entity entity) {
      return this.level().damageSources().arrow(this, this.getShooter());
   }

   protected boolean canTargetEntity(Entity entity) {
      return !(entity instanceof net.minecraft.world.entity.monster.EnderMan);
   }

   protected boolean isBurningInternal() {
      return this.isOnFire();
   }

   protected float calculateDamage(Entity entityHit) {
      Vec3 motion = this.getDeltaMovement();
      float velocity = Mth.sqrt((float)(motion.x * motion.x + motion.y * motion.y + motion.z * motion.z));
      float dmg = (float)(velocity * this.getDamage());
      if (this.isCrit()) {
         dmg += this.getRandom().nextInt(Mth.floor(dmg) / 2 + 2);
      }

      com.fiskmods.heroes.common.arrowtype.ArrowType type = com.fiskmods.heroes.common.arrowtype.ArrowType.getArrowById(this.getArrowId());
      if (type != null) {
         dmg *= type.getDamageMultiplier();
      }

      return dmg;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.tickCount >= this.getLifespan() && this.getDamage() > 0.0) {
         this.discard();
      }
   }

   protected void handlePostDamageEffects(LivingEntity entityHit) {
      int k = this.getKnockbackStrength();
      if (k > 0) {
         Vec3 motion = this.getDeltaMovement();
         float f3 = Mth.sqrt((float)(motion.x * motion.x + motion.z * motion.z));
         if (f3 > 0.0F) {
            double knockback = k * 0.6F / f3;
            entityHit.push(motion.x * knockback, 0.1, motion.z * knockback);
         }
      }

      // NOTA: applyThornEnchantments/applyArthropodEnchantments sem hook na API 1.21.1 (lote ASM/F7)
   }

   @Override
   protected void onHitEntity(EntityHitResult result) {
      Entity entityHit = result.getEntity();
      if (entityHit != null && !(entityHit instanceof net.minecraft.world.entity.decoration.HangingEntity)) {
         float dmg = this.calculateDamage(entityHit);
         if (dmg > 0.0F) {
            if (this.isBurningInternal() && this.canTargetEntity(entityHit)) {
               SHHelper.ignite(entityHit, 5);
            }

            if (entityHit.hurt(this.getDamageSource(entityHit), dmg)) {
               if (entityHit instanceof LivingEntity living) {
                  this.handlePostDamageEffects(living);
                  // NOTA: S2BPacketChangeGameState(6) ao acertar jogador — rede F7
               }

               if (this.canTargetEntity(entityHit)) {
                  this.discard();
               }
            } else {
               Vec3 motion = this.getDeltaMovement();
               this.setDeltaMovement(motion.x * -0.1, motion.y * -0.1, motion.z * -0.1);
               this.setYRot(this.getYRot() + 180.0F);
               this.setXRot(this.getXRot() + 180.0F);
               this.inGroundTime = 0;
            }
         }
      }
   }

   @Override
   protected void onHitBlock(BlockHitResult result) {
      BlockPos pos = result.getBlockPos();
      this.xTile = pos.getX();
      this.yTile = pos.getY();
      this.zTile = pos.getZ();
      this.inTile = this.level().getBlockState(pos).getBlock();
      Vec3 hit = result.getLocation();
      Vec3 motion = new Vec3(hit.x - this.getX(), hit.y - this.getY(), hit.z - this.getZ());
      float f2 = Mth.sqrt((float)(motion.x * motion.x + motion.y * motion.y + motion.z * motion.z));
      if (f2 > 0.0F) {
         this.setPos(this.getX() - motion.x / f2 * 0.05F, this.getY() - motion.y / f2 * 0.05F, this.getZ() - motion.z / f2 * 0.05F);
      }

      this.inGround = true;
      this.shake = 7;
      super.onHitBlock(result);
      // fiel: onEntityCollidedWithBlock do bloco cravado
      this.inTile.defaultBlockState().onProjectileHit(this.level(), this.inTile.defaultBlockState(), result, this);
   }

   @Override
   public void playerTouch(Player player) {
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putShort("xTile", (short)this.xTile);
      compound.putShort("yTile", (short)this.yTile);
      compound.putShort("zTile", (short)this.zTile);
      compound.putShort("life", (short)this.tickCount);
      compound.putString("inTile", BuiltInRegistries.BLOCK.getKey(this.inTile).toString());
      compound.putByte("inData", (byte)0);
      compound.putByte("shake", (byte)this.shake);
      compound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
      compound.putDouble("damage", this.getDamage());
      if ((this.shooterName == null || this.shooterName.isEmpty()) && this.getShooter() instanceof Player shooter) {
         this.shooterName = shooter.getName().getString();
      }

      compound.putString("shooter", this.shooterName == null ? "" : this.shooterName);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.xTile = compound.getShort("xTile");
      this.yTile = compound.getShort("yTile");
      this.zTile = compound.getShort("zTile");
      this.tickCount = compound.getShort("life");
      ResourceLocation inTileId = ResourceLocation.tryParse(compound.getString("inTile"));
      this.inTile = inTileId != null ? BuiltInRegistries.BLOCK.get(inTileId) : Blocks.AIR;
      this.shake = compound.getByte("inData") & 255;
      this.shake = compound.getByte("shake") & 255;
      this.inGround = compound.getByte("inGround") == 1;
      this.shooterName = compound.getString("shooter");
      this.setDamage(compound.contains("damage") ? compound.getDouble("damage") : this.getDamage());
      if (this.shooterName != null && this.shooterName.isEmpty()) {
         this.shooterName = null;
      }
   }
}

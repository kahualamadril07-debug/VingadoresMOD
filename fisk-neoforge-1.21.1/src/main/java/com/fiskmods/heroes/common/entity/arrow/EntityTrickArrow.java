// Port integral de EntityTrickArrow (1.7.10): base de todas as flechas truque (704 linhas originais).
// NOTA (1.21.1): EntityArrow -> AbstractArrow; fisica propria do 1.7 (checkForImpact/updatePosition
// manuais) substituida pelos hooks do AbstractArrow (onHitEntity/onHitBlock) + compensacao de
// gravidade pos-tick (padrao F6y: vanilla 0.05 -> getGravityVelocity do ArrowType, x1.5 se horizontal);
// campos xTile/inTile/shake/pickup da EntityArrow 1.7 viram campos proprios (o AbstractArrow tem
// inGround/inGroundTime proprios — a contagem de vida em solo usa ticksInGround proprio);
// spawn data (shooter/arrowItem/arrowId) via SynchedEntityData + NBT; thorns/arthropod sem hook
// moderno (NOTA F7/ASM, precedente EntityProjectile); S2BPacketChangeGameState(6) adiado (rede F7);
// damage-meta do item nao existe: setArrowId sincroniza via setDamageValue (pragmatico, como no port).
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class EntityTrickArrow extends AbstractArrow {
   // fiel: DW17 string do herói (getHero/setHero originais)
   private static final EntityDataAccessor<String> HERO = SynchedEntityData.defineId(EntityTrickArrow.class, EntityDataSerializers.STRING);

   protected String shooterName = null;
   private ItemStack arrowItem;
   private int arrowId;
   private boolean noEntity;
   protected Block inTile = Blocks.AIR;
   protected int inData;
   protected int xTile = -1;
   protected int yTile = -1;
   protected int zTile = -1;
   protected int ticksInGround;
   protected int ticksInAir;
   public boolean horizontal;
   private int knockbackStrength;
   private double damage;
   protected int arrowShake;
   protected int pickupStatus;
   public float spinTime;
   public float prevSpinTime;

   protected EntityTrickArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(HERO, "");
   }

   protected void init(LivingEntity shooter, boolean horizontalBow) {
      this.setOwner(shooter);
      this.horizontal = horizontalBow;
      if (shooter instanceof Player) {
         this.pickupStatus = 1;
      }
   }

   // fiel: ctor (World, shooter, velocity, horizontal) do original — usado pelo shoot do ArrowType
   public void initTrickArrow(LivingEntity shooter, float velocity, boolean horizontalBow) {
      this.init(shooter, horizontalBow);
      this.shootFrom(shooter, velocity);
   }

   protected void shootFrom(Entity shooter, float velocity) {
      float eyeHeight = shooter instanceof LivingEntity living ? living.getEyeHeight() : 0.0F;
      this.setPos(shooter.getX(), shooter.getY() + eyeHeight, shooter.getZ());
      this.setYRot(shooter.getYRot());
      this.setXRot(shooter.getXRot());
      this.setPos(
         this.getX() - Mth.cos(shooter.getYRot() * (float)Math.PI / 180.0F) * 0.16F,
         this.getY() - 0.1,
         this.getZ() - Mth.sin(shooter.getYRot() * (float)Math.PI / 180.0F) * 0.16F
      );
      this.setDeltaMovement(0.0, 0.0, 0.0);
      Vec3 motion = new Vec3(
         -Mth.sin(shooter.getYRot() * (float)Math.PI / 180.0F) * Mth.cos(shooter.getXRot() * (float)Math.PI / 180.0F),
         -Mth.sin(shooter.getXRot() * (float)Math.PI / 180.0F),
         Mth.cos(shooter.getYRot() * (float)Math.PI / 180.0F) * Mth.cos(shooter.getXRot() * (float)Math.PI / 180.0F)
      );
      this.shootArrow(motion.x, motion.y, motion.z, velocity * this.getVelocityFactor(), this.getStrayFactor() * (this.horizontal ? 0.5F : 1.0F));
   }

   // fiel: func_70186_c (normaliza, aplica stray gaussiano, seta rotações)
   public void shootArrow(double x, double y, double z, float speed, float stray) {
      float f = Mth.sqrt((float)(x * x + y * y + z * z));
      x /= f;
      y /= f;
      z /= f;
      x += this.getRandom().nextGaussian() * (this.getRandom().nextBoolean() ? -1 : 1) * 0.0075 * stray;
      y += this.getRandom().nextGaussian() * (this.getRandom().nextBoolean() ? -1 : 1) * 0.0075 * stray;
      z += this.getRandom().nextGaussian() * (this.getRandom().nextBoolean() ? -1 : 1) * 0.0075 * stray;
      x *= speed;
      y *= speed;
      z *= speed;
      this.setDeltaMovement(x, y, z);
      float f1 = Mth.sqrt((float)(x * x + z * z));
      this.setYRot((float)(Math.atan2(x, z) * 180.0 / Math.PI));
      this.setXRot((float)(Math.atan2(y, f1) * 180.0 / Math.PI));
      this.yRotO = this.getYRot();
      this.xRotO = this.getXRot();
      this.ticksInGround = 0;
   }

   public Entity getShooter() {
      Entity owner = this.getOwner();
      if (owner == null && this.shooterName != null) {
         for (Player player : this.level().players()) {
            if (player.getName().getString().equals(this.shooterName)) {
               owner = player;
               break;
            }
         }
      }

      return owner;
   }

   public EntityTrickArrow setArrowItem(ItemStack stack) {
      this.arrowItem = stack;
      return this;
   }

   // fiel: getArrowItem (preguiçoso: flecha truque NORMAL)
   public ItemStack getArrowItem() {
      if (this.arrowItem == null) {
         this.arrowItem = ArrowTypeManager.NORMAL.makeItem();
      }

      return this.arrowItem;
   }

   public EntityTrickArrow setArrowId(int id) {
      if (this.arrowItem != null && this.arrowItem.getDamageValue() != id) {
         this.arrowItem.setDamageValue(id);
         this.setArrowItem(this.arrowItem);
      }

      this.arrowId = id;
      return this;
   }

   public int getArrowId() {
      return this.arrowId;
   }

   public String getHero() {
      return this.entityData.get(HERO);
   }

   public EntityTrickArrow setHero(String s) {
      this.entityData.set(HERO, s == null ? "" : s);
      return this;
   }

   public EntityTrickArrow setNoEntity() {
      this.noEntity = true;
      return this;
   }

   public boolean getNoEntity() {
      return this.noEntity;
   }

   // NOTA: nomes proprios (get/setPickupStatus do AbstractArrow 1.21.1 usam o enum PickupStatus)
   public int getTrickPickupStatus() {
      return this.pickupStatus;
   }

   public void setTrickPickupStatus(int status) {
      this.pickupStatus = status;
   }

   // fiel: crit da EntityArrow 1.7 -> flag crit do AbstractArrow (isCritArrow/setCritArrow)
   public boolean isCrit() {
      return this.isCritArrow();
   }

   public void setCrit(boolean flag) {
      this.setCritArrow(flag);
   }

   public int getKnockbackStrength() {
      return this.knockbackStrength;
   }

   // fiel: func_70240_a
   public void setKnockbackStrength(int value) {
      this.knockbackStrength = value;
   }

   // fiel: func_70242_d/func_70239_b (damage da EntityArrow 1.7 — campo próprio no port)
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
      return !(entity instanceof EnderMan);
   }

   public boolean canImpactEntity(Entity entity) {
      if (entity instanceof Player player) {
         if (player.isSpectator() || this.getShooter() instanceof Player shooter && !player.canHarmPlayer(shooter)) {
            return false;
         }
      }

      return true;
   }

   protected void updateAngles() {
      if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
         Vec3 motion = this.getDeltaMovement();
         float f = Mth.sqrt((float)(motion.x * motion.x + motion.z * motion.z));
         this.yRotO = this.getYRot();
         this.setYRot((float)(Math.atan2(motion.x, motion.z) * 180.0 / Math.PI));
         this.xRotO = this.getXRot();
         this.setXRot((float)(Math.atan2(motion.y, f) * 180.0 / Math.PI));
      }

      this.prevSpinTime = this.spinTime;
      if (this.spinTime == 0.0F) {
         this.spinTime = this.spinTime + this.getRandom().nextFloat() * 100.0F;
         this.prevSpinTime = this.spinTime;
      }

      if (!this.inGround) {
         Vec3 motion = this.getDeltaMovement();
         this.spinTime = this.spinTime + Mth.sqrt((float)(motion.x * motion.x + motion.y * motion.y + motion.z * motion.z));
      }
   }

   @Override
   public void tick() {
      super.tick();
      this.updateAngles();
      if (this.arrowShake > 0) {
         this.arrowShake--;
      }

      if (this.inGround) {
         this.ticksInGround++;
         if (this.ticksInGround >= this.getLifespan()) {
            this.discard();
         }
      } else {
         this.ticksInAir++;
         if (this.level().isClientSide()) {
            this.spawnTrailingParticles();
         }

         // NOTA (1.21.1): compensação de gravidade (vanilla do AbstractArrow = 0.05)
         Vec3 dm = this.getDeltaMovement();
         float gravity = this.getGravityVelocity() * (this.horizontal ? 1.5F : 1.0F);
         this.setDeltaMovement(dm.x, dm.y + (0.05F - gravity), dm.z);
      }
   }

   @Override
   public void playerTouch(Player player) {
      if (!this.level().isClientSide() && this.inGround && this.arrowShake <= 0) {
         boolean flag = this.pickupStatus == 1 || this.pickupStatus == 2 && player.isCreative();
         if (this.pickupStatus == 1 && !this.inventoryContainsArrow(player)) {
            flag = false;
         }

         if (flag) {
            this.level()
               .playSound(null, this.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, (this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.7F + 1.0F);
            player.getInventory().add(this.getArrowItem().copy());
            this.discard();
         }
      }
   }

   private boolean inventoryContainsArrow(Player player) {
      ItemStack arrowItem = this.getArrowItem();
      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack stack = player.getInventory().getItem(i);
         if (!stack.isEmpty() && stack.getItem() == arrowItem.getItem() && stack.getDamageValue() == arrowItem.getDamageValue()) {
            return true;
         }
      }

      return false;
   }

   protected int getLifespan() {
      return 1200;
   }

   public float getVelocityFactor() {
      ArrowType type = ArrowType.getArrowById(this.getArrowId());
      return type != null ? type.getVelocityFactor() : 1.5F;
   }

   public float getStrayFactor() {
      return 1.0F;
   }

   protected float getGravityVelocity() {
      ArrowType type = ArrowType.getArrowById(this.getArrowId());
      return type != null ? type.getGravityFactor() : 0.05F;
   }

   protected String getParticleName() {
      return "crit";
   }

   protected boolean shouldSpawnParticles() {
      return this.isCrit() && !this.getParticleName().isEmpty();
   }

   protected void spawnTrailingParticles() {
      if (this.shouldSpawnParticles()) {
         ParticleOptions particle = switch (this.getParticleName()) {
            case "portal" -> ParticleTypes.PORTAL;
            case "flame" -> ParticleTypes.FLAME;
            case "smoke" -> ParticleTypes.SMOKE;
            case "reddust" -> new DustParticleOptions(new Vector3f(1.0F, 0.0F, 0.0F), 1.0F);
            default -> ParticleTypes.CRIT;
         };
         Vec3 motion = this.getDeltaMovement();
         for (int i = 0; i < 4; i++) {
            this.level()
               .addParticle(
                  particle,
                  this.xo + motion.x * i / 4.0,
                  this.yo + motion.y * i / 4.0,
                  this.zo + motion.z * i / 4.0,
                  -motion.x,
                  -motion.y + 0.2,
                  -motion.z
               );
         }
      }
   }

   @Override
   protected void onHitEntity(EntityHitResult result) {
      this.onImpact(result);
   }

   @Override
   protected void onHitBlock(BlockHitResult result) {
      this.onImpact(result);
   }

   protected void onImpact(HitResult mop) {
      if (mop instanceof BlockHitResult blockHit) {
         this.onImpactBlock(blockHit);
      } else if (mop instanceof EntityHitResult entityHit) {
         this.onImpactEntity(entityHit);
      }
   }

   protected void onImpactEntity(EntityHitResult mop) {
      Entity entityHit = mop.getEntity();
      if (entityHit != null) {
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

               this.level()
                  .playSound(null, this.blockPosition(), SoundEvents.ARROW_HIT, SoundSource.PLAYERS, 1.0F, 1.2F / (this.getRandom().nextFloat() * 0.2F + 0.9F));
               if (this.canTargetEntity(entityHit)) {
                  this.discard();
               }
            } else {
               Vec3 motion = this.getDeltaMovement();
               this.setDeltaMovement(motion.x * -0.1, motion.y * -0.1, motion.z * -0.1);
               this.setYRot(this.getYRot() + 180.0F);
               this.yRotO += 180.0F;
               this.ticksInAir = 0;
            }
         }
      }
   }

   protected boolean isBurningInternal() {
      return this.isOnFire();
   }

   protected void onImpactBlock(BlockHitResult mop) {
      super.onHitBlock(mop);
      BlockPos pos = mop.getBlockPos();
      this.xTile = pos.getX();
      this.yTile = pos.getY();
      this.zTile = pos.getZ();
      this.inTile = this.level().getBlockState(pos).getBlock();
      this.arrowShake = 7;
      if (this.noEntity) {
         this.discard();
      }
   }

   protected float calculateDamage(Entity entityHit) {
      Vec3 motion = this.getDeltaMovement();
      float velocity = Mth.sqrt((float)(motion.x * motion.x + motion.y * motion.y + motion.z * motion.z));
      float dmg = (float)(velocity * this.getDamage());
      if (this.isCrit()) {
         dmg += this.getRandom().nextInt(Mth.floor(dmg) / 2 + 2);
      }

      ArrowType type = ArrowType.getArrowById(this.getArrowId());
      if (type != null) {
         dmg *= type.getDamageMultiplier();
      }

      return dmg;
   }

   protected void handlePostDamageEffects(LivingEntity entityHit) {
      if (!this.level().isClientSide()) {
         ArrowType type = ArrowType.getArrowById(this.getArrowId());
         if (type != null) {
            DataManager.addArrowToEntity(entityHit, type, this);
         }
      }

      int k = this.getKnockbackStrength();
      if (k > 0) {
         Vec3 motion = this.getDeltaMovement();
         float f3 = Mth.sqrt((float)(motion.x * motion.x + motion.z * motion.z));
         if (f3 > 0.0F) {
            double knockback = k * 0.6F / f3;
            entityHit.push(motion.x * knockback, 0.1, motion.z * knockback);
         }
      }

      if (this.getShooter() instanceof LivingEntity) {
         // NOTA: applyThornEnchantments/applyArthropodEnchantments sem hook na API 1.21.1 (lote ASM/F7)
      }
   }

   // fiel: flecha aparada (Gavião Arqueiro) — copia do item da flecha na mão principal
   public boolean onCaught(LivingEntity entity) {
      ItemStack arrowItem = this.getArrowItem().copy();
      arrowItem.setCount(1);
      entity.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, arrowItem);
      this.discard();
      return true;
   }

   public void inEntityUpdate(LivingEntity living) {
      this.tickCount++;
      if (++this.ticksInGround == 1200) {
         this.discard();
      }
   }

   @Override
   public ItemStack getDefaultPickupItem() {
      ItemStack arrowItem = this.getArrowItem();
      return arrowItem != null ? arrowItem.copy() : ItemStack.EMPTY;
   }

   @Override
   public Component getName() {
      ItemStack arrowItem = this.getArrowItem();
      if (arrowItem != null && !arrowItem.isEmpty() && arrowItem.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) {
         return Component.literal(ChatFormatting.AQUA + arrowItem.getHoverName().getString() + ChatFormatting.RESET);
      }

      return super.getName();
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putShort("xTile", (short)this.xTile);
      compound.putShort("yTile", (short)this.yTile);
      compound.putShort("zTile", (short)this.zTile);
      compound.putShort("life", (short)this.ticksInGround);
      compound.putString("inTile", BuiltInRegistries.BLOCK.getKey(this.inTile).toString());
      compound.putByte("inData", (byte)this.inData);
      compound.putByte("shake", (byte)this.arrowShake);
      compound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
      compound.putByte("pickup", (byte)this.pickupStatus);
      compound.putBoolean("horizontal", this.horizontal);
      compound.putBoolean("noEntity", this.noEntity);
      compound.putDouble("damage", this.getDamage());
      compound.putString("hero", this.getHero());
      if ((this.shooterName == null || this.shooterName.isEmpty()) && this.getShooter() instanceof Player shooter) {
         this.shooterName = shooter.getName().getString();
      }

      compound.putString("shooter", this.shooterName == null ? "" : this.shooterName);
      compound.putInt("arrowId", this.arrowId);
      net.minecraft.nbt.Tag arrowTag = new CompoundTag();
      if (this.arrowItem != null) {
         arrowTag = this.arrowItem.save(this.registryAccess());
      }

      compound.put("arrowItem", arrowTag);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.xTile = compound.getShort("xTile");
      this.yTile = compound.getShort("yTile");
      this.zTile = compound.getShort("zTile");
      this.ticksInGround = compound.getShort("life");
      ResourceLocation inTileId = ResourceLocation.tryParse(compound.getString("inTile"));
      this.inTile = inTileId != null ? BuiltInRegistries.BLOCK.get(inTileId) : Blocks.AIR;
      this.inData = compound.getByte("inData") & 255;
      this.arrowShake = compound.getByte("shake") & 255;
      this.pickupStatus = compound.getByte("pickup");
      this.arrowId = compound.getInt("arrowId");
      this.horizontal = compound.getBoolean("horizontal");
      this.noEntity = compound.getBoolean("noEntity");
      this.setDamage(compound.contains("damage") ? compound.getDouble("damage") : this.getDamage());
      this.setHero(compound.getString("hero"));
      this.shooterName = compound.getString("shooter");
      if (this.shooterName != null && this.shooterName.isEmpty()) {
         this.shooterName = null;
      }

      if (compound.contains("arrowItem", 10)) {
         ItemStack stack = ItemStack.parseOptional(this.registryAccess(), compound.getCompound("arrowItem"));
         if (!stack.isEmpty()) {
            this.arrowItem = stack;
         }
      }
   }
}

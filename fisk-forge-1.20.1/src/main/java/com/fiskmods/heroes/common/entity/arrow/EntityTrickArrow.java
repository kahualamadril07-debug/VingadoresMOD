package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.entity.projectile.IButtonActivator;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import com.fiskmods.heroes.common.compat.IEntityAdditionalSpawnData;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.common.compat.ReportedException;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.Level;

public class EntityTrickArrow extends AbstractArrow implements IEntityAdditionalSpawnData, IButtonActivator {
   protected String shooterName = null;
   private ItemStack arrowItem;
   private int arrowId;
   private boolean noEntity;
   protected Block inTile;
   protected int inData;
   protected int xTile = -1;
   protected int yTile = -1;
   protected int zTile = -1;
   protected int ticksInGround;
   protected int ticksInAir;
   public boolean inGround;
   public boolean horizontal;
   private int knockbackStrength;
   public float spinTime;
   public float prevSpinTime;

   public EntityTrickArrow(Level world) {
      super(world);
      this.yOffset = 0.0F;
      this.init(null, false);
   }

   public EntityTrickArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
      this.init(null, false);
   }

   public EntityTrickArrow(Level world, LivingEntity shooter, float velocity) {
      this(world, shooter, velocity, false);
   }

   public EntityTrickArrow(Level world, LivingEntity shooter, float velocity, boolean horizontalBow) {
      super(world);
      this.init(shooter, horizontalBow);
      this.shootFrom(shooter, velocity);
   }

   protected void init(LivingEntity shooter, boolean horizontalBow) {
      this.renderDistanceWeight = 10.0;
      this.owner = shooter;
      this.horizontal = horizontalBow;
      if (shooter instanceof Player) {
         this.canBePickedUp = 1;
      }

      this.refreshDimensions(0.2F, 0.2F);
   }

   protected void shootFrom(Entity shooter, float velocity) {
      this.moveTo(
         shooter.getX(), shooter.getY() + shooter.getEyeHeight(), shooter.getZ(), shooter.yRot, shooter.xRot
      );
      this.posX = this.getX() - Mth.cos(this.yRot / 180.0F * (float) Math.PI) * 0.16F;
      this.getY() -= 0.1;
      this.posZ = this.getZ() - Mth.sin(this.yRot / 180.0F * (float) Math.PI) * 0.16F;
      this.setPos(this.getX(), this.getY(), this.getZ());
      this.yOffset = 0.0F;
      this.motionX = -Mth.sin(this.yRot / 180.0F * (float) Math.PI)
         * Mth.cos(this.xRot / 180.0F * (float) Math.PI);
      this.motionZ = Mth.cos(this.yRot / 180.0F * (float) Math.PI)
         * Mth.cos(this.xRot / 180.0F * (float) Math.PI);
      this.motionY = -Mth.sin(this.xRot / 180.0F * (float) Math.PI);
      this.setThrowableHeading(
         this.getDeltaMovement().x,
         this.getDeltaMovement().y,
         this.getDeltaMovement().z,
         velocity * this.getVelocityFactor(),
         this.getStrayFactor() * (this.horizontal ? 0.5F : 1.0F)
      );
   }

   public void setThrowableHeading(double x, double y, double z, float speed, float stray) {
      float f = Mth.sqrt(x * x + y * y + z * z);
      x /= f;
      y /= f;
      z /= f;
      x += this.random.nextGaussian() * (this.random.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      y += this.random.nextGaussian() * (this.random.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      z += this.random.nextGaussian() * (this.random.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      x *= speed;
      y *= speed;
      z *= speed;
      this.motionX = x;
      this.motionY = y;
      this.motionZ = z;
      float f1 = Mth.sqrt(x * x + z * z);
      this.yRotO = this.yRot = (float)(Math.atan2(x, z) * 180.0 / Math.PI);
      this.xRotO = this.xRot = (float)(Math.atan2(y, f1) * 180.0 / Math.PI);
      this.ticksInGround = 0;
   }

   public Entity getShooter() {
      if (this.owner == null && this.shooterName != null) {
         this.owner = this.level.getPlayerByName(this.shooterName);
      }

      return this.owner;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.addObject(17, "");
   }

   public EntityTrickArrow setArrowItem(ItemStack stack) {
      this.arrowItem = stack;
      return this;
   }

   public ItemStack getArrowItem() {
      if (this.arrowItem == null) {
         this.arrowItem = ArrowTypeManager.NORMAL.makeItem();
      }

      return this.arrowItem;
   }

   public EntityTrickArrow setArrowId(int id) {
      if (this.arrowItem != null && this.arrowItem.getDamageValue() != id) {
         this.arrowItem.setMetadata(id);
         this.setArrowItem(this.arrowItem);
      }

      this.arrowId = id;
      return this;
   }

   public int getArrowId() {
      return this.arrowId;
   }

   public String getHero() {
      return this.entityData.getWatchableObjectString(17);
   }

   public EntityTrickArrow setHero(String s) {
      this.entityData.updateObject(17, s == null ? "" : s);
      return this;
   }

   public EntityTrickArrow setNoEntity() {
      this.noEntity = true;
      return this;
   }

   public boolean getNoEntity() {
      return this.noEntity;
   }

   public void onUpdate() {
      super.baseTick();
      this.updateAngles();
      this.checkInGround();
      if (this.arrowShake > 0) {
         this.arrowShake--;
      }

      if (this.inGround) {
         this.updateInGround();
      } else {
         this.updateInAir();
      }
   }

   @SideOnly(Side.CLIENT)
   public void setVelocity(double x, double y, double z) {
      if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
         this.ticksInGround = 0;
      }

      super.setVelocity(x, y, z);
   }

   public void onCollideWithPlayer(Player player) {
      if (!this.level.isClientSide && this.inGround && this.arrowShake <= 0) {
         boolean flag = this.canBePickedUp == 1 || this.canBePickedUp == 2 && player.getAbilities.instabuild;
         if (this.canBePickedUp == 1 && !player.getInventory().addItemStackToInventory(this.arrowItem)) {
            flag = false;
         }

         if (flag) {
            this.playSound("random.pop", 0.2F, ((this.random.nextFloat() - this.random.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            player.onItemPickup(this, 1);
            this.discard();
         }
      }
   }

   protected DamageSource getDamageSource(Entity entity) {
      return DamageSource.causeArrowDamage(this, this.owner);
   }

   protected boolean canTargetEntity(Entity entity) {
      return !(entity instanceof EnderMan);
   }

   public int getKnockbackStrength() {
      return this.knockbackStrength;
   }

   public void setKnockbackStrength(int value) {
      this.knockbackStrength = value;
   }

   protected void updateAngles() {
      if (this.xRotO == 0.0F && this.yRotO == 0.0F) {
         float f = Mth.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
         this.yRotO = this.yRot = (float)(Math.atan2(this.getDeltaMovement().x, this.getDeltaMovement().z) * 180.0 / Math.PI);
         this.xRotO = this.xRot = (float)(Math.atan2(this.getDeltaMovement().y, f) * 180.0 / Math.PI);
      }

      this.prevSpinTime = this.spinTime;
      if (this.spinTime == 0.0F) {
         this.spinTime = this.spinTime + this.random.nextFloat() * 100.0F;
         this.prevSpinTime = this.spinTime;
      }

      if (!this.inGround) {
         this.spinTime = this.spinTime
            + Mth.sqrt(
               this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
            );
      }
   }

   protected void updatePosition() {
      this.posX = this.getX() + this.getDeltaMovement().x;
      this.posY = this.getY() + this.getDeltaMovement().y;
      this.posZ = this.getZ() + this.getDeltaMovement().z;
      float f = Mth.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
      this.yRot = (float)(Math.atan2(this.getDeltaMovement().x, this.getDeltaMovement().z) * 180.0 / Math.PI);
      this.xRot = (float)(Math.atan2(this.getDeltaMovement().y, f) * 180.0 / Math.PI);

      while (this.xRot - this.xRotO < -180.0F) {
         this.xRotO -= 360.0F;
      }

      while (this.xRot - this.xRotO >= 180.0F) {
         this.xRotO += 360.0F;
      }

      while (this.yRot - this.yRotO < -180.0F) {
         this.yRotO -= 360.0F;
      }

      while (this.yRot - this.yRotO >= 180.0F) {
         this.yRotO += 360.0F;
      }

      this.xRot = this.xRotO + (this.xRot - this.xRotO) * 0.2F;
      this.yRot = this.yRotO + (this.yRot - this.yRotO) * 0.2F;
      float motionFactor = 0.99F;
      if (this.isInWater()) {
         for (int i = 0; i < 4; i++) {
            float f3 = 0.25F;
            this.level
               .spawnParticle(
                  "bubble",
                  this.getX() - this.getDeltaMovement().x * f3,
                  this.getY() - this.getDeltaMovement().y * f3,
                  this.getZ() - this.getDeltaMovement().z * f3,
                  this.getDeltaMovement().x,
                  this.getDeltaMovement().y,
                  this.getDeltaMovement().z
               );
         }

         motionFactor = 0.8F;
      }

      this.updateMotion(motionFactor, this.getGravityVelocity() * (this.horizontal ? 1.5F : 1.0F));
      this.setPos(this.getX(), this.getY(), this.getZ());
   }

   protected void updateMotion(float factor, float adjustY) {
      this.getDeltaMovement().x *= factor;
      this.getDeltaMovement().y *= factor;
      this.getDeltaMovement().z *= factor;
      this.motionY = this.getDeltaMovement().y - ASMHooks.getEntityGravity(adjustY, this);
   }

   protected void checkInGround() {
      Block block = this.level.getBlockState(this.xTile, this.yTile, this.zTile);
      if (block.defaultBlockState() != Material.air) {
         block.setBlockBoundsBasedOnState(this.level, this.xTile, this.yTile, this.zTile);
         AABB axisalignedbb = block.getCollisionShape(this.level, this.xTile, this.yTile, this.zTile);
         if (axisalignedbb != null && axisalignedbb.isVecInside(Vec3.create(this.getX(), this.getY(), this.getZ()))) {
            this.inGround = true;
         }
      }
   }

   protected void updateInGround() {
      Block block = this.level.getBlockState(this.xTile, this.yTile, this.zTile);
      int k = this.level.getBlockMetadata(this.xTile, this.yTile, this.zTile);
      if (block == this.inTile && k == this.inData) {
         this.ticksInGround++;
         if (this.ticksInGround >= this.getLifespan()) {
            this.discard();
         }
      } else {
         this.inGround = false;
         this.motionX = this.getDeltaMovement().x * (this.random.nextFloat() * 0.2F);
         this.motionY = this.getDeltaMovement().y * (this.random.nextFloat() * 0.2F);
         this.motionZ = this.getDeltaMovement().z * (this.random.nextFloat() * 0.2F);
         this.ticksInGround = 0;
         this.ticksInAir = 0;
      }
   }

   protected int getLifespan() {
      return 1200;
   }

   protected void updateInAir() {
      this.ticksInAir++;
      MovingObjectPosition mop = this.checkForImpact(this.level, this, this.getShooter(), 0.3, this.ticksInAir >= 5);
      if (mop != null) {
         this.onImpact(mop);
      }

      if (this.level.isClientSide) {
         this.spawnTrailingParticles();
      }

      this.updatePosition();
      this.doBlockCollisions();
   }

   private MovingObjectPosition checkForImpact(Level world, Entity entity, Entity shooter, double hitBox, boolean flag) {
      Vec3 vec3 = Vec3.create(entity.getX(), entity.getY(), entity.getZ());
      Vec3 vec31 = Vec3.create(
         entity.getX() + entity.getDeltaMovement().x, entity.getY() + entity.getDeltaMovement().y, entity.getZ() + entity.getDeltaMovement().z
      );
      MovingObjectPosition mop = world.rayTraceBlocks(vec3, vec31, false, true, false);
      vec3 = Vec3.create(entity.getX(), entity.getY(), entity.getZ());
      vec31 = Vec3.create(
         entity.getX() + entity.getDeltaMovement().x, entity.getY() + entity.getDeltaMovement().y, entity.getZ() + entity.getDeltaMovement().z
      );
      if (mop != null) {
         vec31 = Vec3.create(mop.hitVec.x, mop.hitVec.y, mop.hitVec.z);
      }

      List<Entity> list = world.getEntities(
         entity, entity.getBoundingBox().addCoord(entity.getDeltaMovement().x, entity.getDeltaMovement().y, entity.getDeltaMovement().z).expand(1.0, 1.0, 1.0)
      );
      Entity target = null;
      Vec3 hitVec = null;
      double d0 = 0.0;

      for (Entity entity1 : list) {
         if (entity1.canBeCollidedWith() && (entity1 != shooter || flag)) {
            AABB axisalignedbb = entity1.getBoundingBox().expand(hitBox, hitBox, hitBox);
            MovingObjectPosition mop1 = axisalignedbb.calculateIntercept(vec3, vec31);
            if (mop1 != null) {
               double d1 = vec3.distanceTo(mop1.hitVec);
               if (d1 < d0 || d0 == 0.0) {
                  target = entity1;
                  hitVec = mop1.hitVec;
                  d0 = d1;
               }
            }
         }
      }

      if (target != null) {
         mop = hitVec != null ? new MovingObjectPosition(target, hitVec) : new MovingObjectPosition(target);
         if (!this.canImpactEntity(target)) {
            return null;
         }
      }

      return mop;
   }

   public boolean canImpactEntity(Entity entity) {
      if (entity instanceof Player) {
         Player player = (Player)entity;
         if (player.getAbilities.invulnerable || this.getShooter() instanceof Player && !((Player)this.getShooter()).canAttackPlayer(player)) {
            return false;
         }
      }

      return true;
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
      return this.getIsCritical() && this.getParticleName().length() > 0;
   }

   protected void spawnTrailingParticles() {
      if (this.shouldSpawnParticles()) {
         for (int i = 0; i < 4; i++) {
            this.level
               .spawnParticle(
                  this.getParticleName(),
                  this.getX() + this.getDeltaMovement().x * i / 4.0,
                  this.getY() + this.getDeltaMovement().y * i / 4.0,
                  this.getZ() + this.getDeltaMovement().z * i / 4.0,
                  -this.getDeltaMovement().x,
                  -this.getDeltaMovement().y + 0.2,
                  -this.getDeltaMovement().z
               );
         }
      }
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (mop.typeOfHit != MovingObjectType.BLOCK) {
         this.onImpactEntity(mop);
      } else {
         this.onImpactBlock(mop);
      }
   }

   protected void onImpactEntity(MovingObjectPosition mop) {
      if (mop.entityHit != null) {
         this.owner = this.getShooter();
         float dmg = this.calculateDamage(mop.entityHit);
         if (dmg > 0.0F) {
            if (this.isBurningInternal() && this.canTargetEntity(mop.entityHit)) {
               SHHelper.ignite(mop.entityHit, 5);
            }

            DamageSource source = this.getDamageSource(mop.entityHit);
            if (source != null && mop.entityHit.hurt(source, dmg)) {
               if (mop.entityHit instanceof LivingEntity) {
                  this.handlePostDamageEffects((LivingEntity)mop.entityHit);
                  if (this.owner instanceof ServerPlayer && mop.entityHit != this.owner && mop.entityHit instanceof Player) {
                     ((ServerPlayer)this.owner).playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(6, 0.0F));
                  }
               }

               this.playSound("random.bowhit", 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
               if (this.canTargetEntity(mop.entityHit)) {
                  this.discard();
               }
            } else {
               this.getDeltaMovement().x *= -0.1F;
               this.getDeltaMovement().y *= -0.1F;
               this.getDeltaMovement().z *= -0.1F;
               this.yRot += 180.0F;
               this.yRotO += 180.0F;
               this.ticksInAir = 0;
            }
         }
      }
   }

   protected boolean isBurningInternal() {
      return this.isBurning();
   }

   protected void onImpactBlock(MovingObjectPosition mop) {
      this.xTile = mop.blockX;
      this.yTile = mop.blockY;
      this.zTile = mop.blockZ;
      this.inTile = this.level.getBlockState(this.xTile, this.yTile, this.zTile);
      this.inData = this.level.getBlockMetadata(this.xTile, this.yTile, this.zTile);
      this.motionX = (float)(mop.hitVec.x - this.getX());
      this.motionY = (float)(mop.hitVec.y - this.getY());
      this.motionZ = (float)(mop.hitVec.z - this.getZ());
      float velocity = Mth.sqrt(
         this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
      );
      this.posX = this.getX() - this.getDeltaMovement().x / velocity * 0.05F;
      this.posY = this.getY() - this.getDeltaMovement().y / velocity * 0.05F;
      this.posZ = this.getZ() - this.getDeltaMovement().z / velocity * 0.05F;
      this.playSound("random.bowhit", 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
      this.inGround = true;
      this.arrowShake = 7;
      this.setIsCritical(false);
      if (this.inTile.defaultBlockState() != Material.air) {
         this.inTile.entityInside(this.level, this.xTile, this.yTile, this.zTile, this);
      }

      if (this.noEntity) {
         this.discard();
      }
   }

   protected void doBlockCollisions() {
      int i = Mth.floor(this.getBoundingBox().minX + 0.001);
      int j = Mth.floor(this.getBoundingBox().minY + 0.001);
      int k = Mth.floor(this.getBoundingBox().minZ + 0.001);
      int l = Mth.floor(this.getBoundingBox().maxX - 0.001);
      int i1 = Mth.floor(this.getBoundingBox().maxY - 0.001);
      int j1 = Mth.floor(this.getBoundingBox().maxZ - 0.001);
      if (this.level.checkChunksExist(i, j, k, l, i1, j1)) {
         for (int k1 = i; k1 <= l; k1++) {
            for (int l1 = j; l1 <= i1; l1++) {
               for (int i2 = k; i2 <= j1; i2++) {
                  Block block = this.level.getBlockState(k1, l1, i2);

                  try {
                     block.entityInside(this.level, k1, l1, i2, this);
                  } catch (Throwable throwable) {
                     CrashReport crashreport = CrashReport.makeCrashReport(throwable, "Colliding entity with block");
                     CrashReportCategory crashreportcategory = crashreport.makeCategory("Block being collided with");
                     CrashReportCategory.addBlockInfo(crashreportcategory, k1, l1, i2, block, this.level.getBlockMetadata(k1, l1, i2));
                     throw new ReportedException(crashreport);
                  }
               }
            }
         }
      }
   }

   protected float calculateDamage(Entity entityHit) {
      float velocity = Mth.sqrt(
         this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
      );
      float dmg = (float)(velocity * this.getDamage());
      if (this.getIsCritical()) {
         dmg += this.random.nextInt(Mth.ceil(dmg) / 2 + 2);
      }

      ArrowType type = ArrowType.getArrowById(this.getArrowId());
      if (type != null) {
         dmg *= type.getDamageMultiplier();
      }

      return dmg;
   }

   protected void handlePostDamageEffects(LivingEntity entityHit) {
      if (!this.level.isClientSide) {
         ArrowType<EntityTrickArrow> type = ArrowType.getArrowById(this.getArrowId());
         if (type != null) {
            DataManager.addArrowToEntity(entityHit, type, this);
         }
      }

      int k = this.getKnockbackStrength();
      if (k > 0) {
         float f3 = Mth.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
         if (f3 > 0.0F) {
            double knockback = k * 0.6F / f3;
            entityHit.push(this.getDeltaMovement().x * knockback, 0.1, this.getDeltaMovement().z * knockback);
         }
      }

      if (this.owner instanceof LivingEntity) {
         EnchantmentHelper.func_151384_a(entityHit, this.owner);
         EnchantmentHelper.func_151385_b((LivingEntity)this.owner, entityHit);
      }
   }

   public boolean onCaught(LivingEntity entity) {
      ItemStack arrowItem = ItemStack.copyItemStack(this.getArrowItem());
      if (arrowItem != null) {
         arrowItem.stackSize = 1;
         entity.setItemSlot(0, arrowItem);
      }

      this.discard();
      return true;
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      compound.putShort("xTile", (short)this.xTile);
      compound.putShort("yTile", (short)this.yTile);
      compound.putShort("zTile", (short)this.zTile);
      compound.putShort("life", (short)this.ticksInGround);
      compound.putInt("inTile", Block.getIdFromBlock(this.inTile));
      compound.putByte("inData", (byte)this.inData);
      compound.putByte("shake", (byte)this.arrowShake);
      compound.putByte("inGround", (byte)(this.inGround ? 1 : 0));
      compound.putByte("pickup", (byte)this.canBePickedUp);
      compound.putBoolean("horizontal", this.horizontal);
      compound.putBoolean("noEntity", this.noEntity);
      compound.putDouble("damage", this.getDamage());
      compound.putString("hero", this.getHero());
      if ((this.shooterName == null || this.shooterName.length() == 0) && this.owner instanceof Player) {
         this.shooterName = this.owner.getName().getString();
      }

      compound.putString("shooter", this.shooterName == null ? "" : this.shooterName);
      compound.putInt("arrowId", this.arrowId);
      CompoundTag nbttagcompound = new CompoundTag();
      if (this.arrowItem != null) {
         this.arrowItem.save(nbttagcompound);
      }

      compound.put("arrowItem", nbttagcompound);
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      this.xTile = compound.getShort("xTile");
      this.yTile = compound.getShort("yTile");
      this.zTile = compound.getShort("zTile");
      this.ticksInGround = compound.getShort("life");
      this.inTile = Block.getBlockById(compound.getInt("inTile"));
      this.inData = compound.getByte("inData") & 255;
      this.arrowShake = compound.getByte("shake") & 255;
      this.inGround = compound.getByte("inGround") == 1;
      this.canBePickedUp = compound.getByte("pickup");
      this.shooterName = compound.getString("shooter");
      this.arrowId = compound.getInt("arrowId");
      this.horizontal = compound.getBoolean("horizontal");
      this.noEntity = compound.getBoolean("noEntity");
      this.setDamage(compound.getDouble("damage"));
      this.setHero(compound.getString("hero"));
      if (this.shooterName != null && this.shooterName.length() == 0) {
         this.shooterName = null;
      }

      ItemStack stack = ItemStack.loadItemStackFromNBT(compound.getCompound("arrowItem"));
      if (stack != null) {
         this.arrowItem = stack;
      }
   }

   public void writeSpawnData(ByteBuf buffer) {
      buffer.writeInt(this.owner != null ? this.owner.getId() : -1);
      ByteBufUtils.writeItemStack(buffer, this.getArrowItem());
      buffer.writeInt(this.getArrowId());
   }

   public void readSpawnData(ByteBuf buffer) {
      Entity shooter = this.level.getEntityByID(buffer.readInt());
      if (shooter instanceof LivingEntity) {
         this.owner = shooter;
      }

      this.setArrowItem(ByteBufUtils.readItemStack(buffer));
      this.setArrowId(buffer.readInt());
   }

   public void inEntityUpdate(LivingEntity living) {
      this.tickCount++;
      if (++this.ticksInGround == 1200) {
         this.discard();
      }
   }

   public String getCommandSenderName() {
      if (this.getArrowItem() != null) {
         return this.getArrowItem().hasCustomHoverName()
            ? String.format("%s[%s]%s", EnumChatFormatting.AQUA, this.getArrowItem().getHoverName(), EnumChatFormatting.RESET)
            : this.getArrowItem().getItem().getItemStackDisplayName(this.getArrowItem());
      } else {
         return super.getName().getString();
      }
   }
}

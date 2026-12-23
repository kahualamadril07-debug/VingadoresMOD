package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.data.type.DataManager;
import com.fiskmods.heroes.common.entity.projectile.IButtonActivator;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import net.minecraftforge.registries.IEntityAdditionalSpawnData;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.monster.EntityEnderman;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.entity.projectile.EntityArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.S2BPacketChangeGameState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.util.ReportedException;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.level.Level;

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
      this.shootingEntity = shooter;
      this.horizontal = horizontalBow;
      if (shooter instanceof Player) {
         this.canBePickedUp = 1;
      }

      this.setSize(0.2F, 0.2F);
   }

   protected void shootFrom(Entity shooter, float velocity) {
      this.setLocationAndAngles(
         shooter.posX, shooter.posY + shooter.getEyeHeight(), shooter.posZ, shooter.rotationYaw, shooter.rotationPitch
      );
      this.posX = this.posX - Mth.cos(this.rotationYaw / 180.0F * (float) Math.PI) * 0.16F;
      this.posY -= 0.1;
      this.posZ = this.posZ - Mth.sin(this.rotationYaw / 180.0F * (float) Math.PI) * 0.16F;
      this.setPosition(this.posX, this.posY, this.posZ);
      this.yOffset = 0.0F;
      this.motionX = -Mth.sin(this.rotationYaw / 180.0F * (float) Math.PI)
         * Mth.cos(this.rotationPitch / 180.0F * (float) Math.PI);
      this.motionZ = Mth.cos(this.rotationYaw / 180.0F * (float) Math.PI)
         * Mth.cos(this.rotationPitch / 180.0F * (float) Math.PI);
      this.motionY = -Mth.sin(this.rotationPitch / 180.0F * (float) Math.PI);
      this.setThrowableHeading(
         this.motionX,
         this.motionY,
         this.motionZ,
         velocity * this.getVelocityFactor(),
         this.getStrayFactor() * (this.horizontal ? 0.5F : 1.0F)
      );
   }

   public void setThrowableHeading(double x, double y, double z, float speed, float stray) {
      float f = Mth.sqrt_double(x * x + y * y + z * z);
      x /= f;
      y /= f;
      z /= f;
      x += this.rand.nextGaussian() * (this.rand.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      y += this.rand.nextGaussian() * (this.rand.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      z += this.rand.nextGaussian() * (this.rand.nextBoolean() ? -1 : 1) * 0.0075 * stray;
      x *= speed;
      y *= speed;
      z *= speed;
      this.motionX = x;
      this.motionY = y;
      this.motionZ = z;
      float f1 = Mth.sqrt_double(x * x + z * z);
      this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(x, z) * 180.0 / Math.PI);
      this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(y, f1) * 180.0 / Math.PI);
      this.ticksInGround = 0;
   }

   public Entity getShooter() {
      if (this.shootingEntity == null && this.shooterName != null) {
         this.shootingEntity = this.worldObj.getPlayerEntityByName(this.shooterName);
      }

      return this.shootingEntity;
   }

   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(17, "");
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
      if (this.arrowItem != null && this.arrowItem.getMetadata() != id) {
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
      return this.dataWatcher.getWatchableObjectString(17);
   }

   public EntityTrickArrow setHero(String s) {
      this.dataWatcher.updateObject(17, s == null ? "" : s);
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
      super.onEntityUpdate();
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
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         this.ticksInGround = 0;
      }

      super.setVelocity(x, y, z);
   }

   public void onCollideWithPlayer(Player player) {
      if (!this.worldObj.isRemote && this.inGround && this.arrowShake <= 0) {
         boolean flag = this.canBePickedUp == 1 || this.canBePickedUp == 2 && player.capabilities.isCreativeMode;
         if (this.canBePickedUp == 1 && !player.inventory.addItemStackToInventory(this.arrowItem)) {
            flag = false;
         }

         if (flag) {
            this.playSound("random.pop", 0.2F, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.7F + 1.0F) * 2.0F);
            player.onItemPickup(this, 1);
            this.setDead();
         }
      }
   }

   protected DamageSource getDamageSource(Entity entity) {
      return DamageSource.causeArrowDamage(this, this.shootingEntity);
   }

   protected boolean canTargetEntity(Entity entity) {
      return !(entity instanceof EntityEnderman);
   }

   public int getKnockbackStrength() {
      return this.knockbackStrength;
   }

   public void setKnockbackStrength(int value) {
      this.knockbackStrength = value;
   }

   protected void updateAngles() {
      if (this.prevRotationPitch == 0.0F && this.prevRotationYaw == 0.0F) {
         float f = Mth.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);
         this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(this.motionY, f) * 180.0 / Math.PI);
      }

      this.prevSpinTime = this.spinTime;
      if (this.spinTime == 0.0F) {
         this.spinTime = this.spinTime + this.rand.nextFloat() * 100.0F;
         this.prevSpinTime = this.spinTime;
      }

      if (!this.inGround) {
         this.spinTime = this.spinTime
            + Mth.sqrt_double(
               this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ
            );
      }
   }

   protected void updatePosition() {
      this.posX = this.posX + this.motionX;
      this.posY = this.posY + this.motionY;
      this.posZ = this.posZ + this.motionZ;
      float f = Mth.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);
      this.rotationPitch = (float)(Math.atan2(this.motionY, f) * 180.0 / Math.PI);

      while (this.rotationPitch - this.prevRotationPitch < -180.0F) {
         this.prevRotationPitch -= 360.0F;
      }

      while (this.rotationPitch - this.prevRotationPitch >= 180.0F) {
         this.prevRotationPitch += 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw < -180.0F) {
         this.prevRotationYaw -= 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw >= 180.0F) {
         this.prevRotationYaw += 360.0F;
      }

      this.rotationPitch = this.prevRotationPitch + (this.rotationPitch - this.prevRotationPitch) * 0.2F;
      this.rotationYaw = this.prevRotationYaw + (this.rotationYaw - this.prevRotationYaw) * 0.2F;
      float motionFactor = 0.99F;
      if (this.isInWater()) {
         for (int i = 0; i < 4; i++) {
            float f3 = 0.25F;
            this.worldObj
               .spawnParticle(
                  "bubble",
                  this.posX - this.motionX * f3,
                  this.posY - this.motionY * f3,
                  this.posZ - this.motionZ * f3,
                  this.motionX,
                  this.motionY,
                  this.motionZ
               );
         }

         motionFactor = 0.8F;
      }

      this.updateMotion(motionFactor, this.getGravityVelocity() * (this.horizontal ? 1.5F : 1.0F));
      this.setPosition(this.posX, this.posY, this.posZ);
   }

   protected void updateMotion(float factor, float adjustY) {
      this.motionX *= factor;
      this.motionY *= factor;
      this.motionZ *= factor;
      this.motionY = this.motionY - ASMHooks.getEntityGravity(adjustY, this);
   }

   protected void checkInGround() {
      Block block = this.worldObj.getBlock(this.xTile, this.yTile, this.zTile);
      if (block.getMaterial() != Material.air) {
         block.setBlockBoundsBasedOnState(this.worldObj, this.xTile, this.yTile, this.zTile);
         AABB axisalignedbb = block.getCollisionBoundingBoxFromPool(this.worldObj, this.xTile, this.yTile, this.zTile);
         if (axisalignedbb != null && axisalignedbb.isVecInside(Vec3.createVectorHelper(this.posX, this.posY, this.posZ))) {
            this.inGround = true;
         }
      }
   }

   protected void updateInGround() {
      Block block = this.worldObj.getBlock(this.xTile, this.yTile, this.zTile);
      int k = this.worldObj.getBlockMetadata(this.xTile, this.yTile, this.zTile);
      if (block == this.inTile && k == this.inData) {
         this.ticksInGround++;
         if (this.ticksInGround >= this.getLifespan()) {
            this.setDead();
         }
      } else {
         this.inGround = false;
         this.motionX = this.motionX * (this.rand.nextFloat() * 0.2F);
         this.motionY = this.motionY * (this.rand.nextFloat() * 0.2F);
         this.motionZ = this.motionZ * (this.rand.nextFloat() * 0.2F);
         this.ticksInGround = 0;
         this.ticksInAir = 0;
      }
   }

   protected int getLifespan() {
      return 1200;
   }

   protected void updateInAir() {
      this.ticksInAir++;
      MovingObjectPosition mop = this.checkForImpact(this.worldObj, this, this.getShooter(), 0.3, this.ticksInAir >= 5);
      if (mop != null) {
         this.onImpact(mop);
      }

      if (this.worldObj.isRemote) {
         this.spawnTrailingParticles();
      }

      this.updatePosition();
      this.doBlockCollisions();
   }

   private MovingObjectPosition checkForImpact(Level world, Entity entity, Entity shooter, double hitBox, boolean flag) {
      Vec3 vec3 = Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ);
      Vec3 vec31 = Vec3.createVectorHelper(
         entity.posX + entity.motionX, entity.posY + entity.motionY, entity.posZ + entity.motionZ
      );
      MovingObjectPosition mop = world.rayTraceBlocks(vec3, vec31, false, true, false);
      vec3 = Vec3.createVectorHelper(entity.posX, entity.posY, entity.posZ);
      vec31 = Vec3.createVectorHelper(
         entity.posX + entity.motionX, entity.posY + entity.motionY, entity.posZ + entity.motionZ
      );
      if (mop != null) {
         vec31 = Vec3.createVectorHelper(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
      }

      List<Entity> list = world.getEntitiesWithinAABBExcludingEntity(
         entity, entity.boundingBox.addCoord(entity.motionX, entity.motionY, entity.motionZ).expand(1.0, 1.0, 1.0)
      );
      Entity target = null;
      Vec3 hitVec = null;
      double d0 = 0.0;

      for (Entity entity1 : list) {
         if (entity1.canBeCollidedWith() && (entity1 != shooter || flag)) {
            AABB axisalignedbb = entity1.boundingBox.expand(hitBox, hitBox, hitBox);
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
         if (player.capabilities.disableDamage || this.getShooter() instanceof Player && !((Player)this.getShooter()).canAttackPlayer(player)) {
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
            this.worldObj
               .spawnParticle(
                  this.getParticleName(),
                  this.posX + this.motionX * i / 4.0,
                  this.posY + this.motionY * i / 4.0,
                  this.posZ + this.motionZ * i / 4.0,
                  -this.motionX,
                  -this.motionY + 0.2,
                  -this.motionZ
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
         this.shootingEntity = this.getShooter();
         float dmg = this.calculateDamage(mop.entityHit);
         if (dmg > 0.0F) {
            if (this.isBurningInternal() && this.canTargetEntity(mop.entityHit)) {
               SHHelper.ignite(mop.entityHit, 5);
            }

            DamageSource source = this.getDamageSource(mop.entityHit);
            if (source != null && mop.entityHit.attackEntityFrom(source, dmg)) {
               if (mop.entityHit instanceof LivingEntity) {
                  this.handlePostDamageEffects((LivingEntity)mop.entityHit);
                  if (this.shootingEntity instanceof ServerPlayer && mop.entityHit != this.shootingEntity && mop.entityHit instanceof Player) {
                     ((ServerPlayer)this.shootingEntity).playerNetServerHandler.sendPacket(new S2BPacketChangeGameState(6, 0.0F));
                  }
               }

               this.playSound("random.bowhit", 1.0F, 1.2F / (this.rand.nextFloat() * 0.2F + 0.9F));
               if (this.canTargetEntity(mop.entityHit)) {
                  this.setDead();
               }
            } else {
               this.motionX *= -0.1F;
               this.motionY *= -0.1F;
               this.motionZ *= -0.1F;
               this.rotationYaw += 180.0F;
               this.prevRotationYaw += 180.0F;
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
      this.inTile = this.worldObj.getBlock(this.xTile, this.yTile, this.zTile);
      this.inData = this.worldObj.getBlockMetadata(this.xTile, this.yTile, this.zTile);
      this.motionX = (float)(mop.hitVec.xCoord - this.posX);
      this.motionY = (float)(mop.hitVec.yCoord - this.posY);
      this.motionZ = (float)(mop.hitVec.zCoord - this.posZ);
      float velocity = Mth.sqrt_double(
         this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ
      );
      this.posX = this.posX - this.motionX / velocity * 0.05F;
      this.posY = this.posY - this.motionY / velocity * 0.05F;
      this.posZ = this.posZ - this.motionZ / velocity * 0.05F;
      this.playSound("random.bowhit", 1.0F, 1.2F / (this.rand.nextFloat() * 0.2F + 0.9F));
      this.inGround = true;
      this.arrowShake = 7;
      this.setIsCritical(false);
      if (this.inTile.getMaterial() != Material.air) {
         this.inTile.onEntityCollidedWithBlock(this.worldObj, this.xTile, this.yTile, this.zTile, this);
      }

      if (this.noEntity) {
         this.setDead();
      }
   }

   protected void doBlockCollisions() {
      int i = Mth.floor_double(this.boundingBox.minX + 0.001);
      int j = Mth.floor_double(this.boundingBox.minY + 0.001);
      int k = Mth.floor_double(this.boundingBox.minZ + 0.001);
      int l = Mth.floor_double(this.boundingBox.maxX - 0.001);
      int i1 = Mth.floor_double(this.boundingBox.maxY - 0.001);
      int j1 = Mth.floor_double(this.boundingBox.maxZ - 0.001);
      if (this.worldObj.checkChunksExist(i, j, k, l, i1, j1)) {
         for (int k1 = i; k1 <= l; k1++) {
            for (int l1 = j; l1 <= i1; l1++) {
               for (int i2 = k; i2 <= j1; i2++) {
                  Block block = this.worldObj.getBlock(k1, l1, i2);

                  try {
                     block.onEntityCollidedWithBlock(this.worldObj, k1, l1, i2, this);
                  } catch (Throwable throwable) {
                     CrashReport crashreport = CrashReport.makeCrashReport(throwable, "Colliding entity with block");
                     CrashReportCategory crashreportcategory = crashreport.makeCategory("Block being collided with");
                     CrashReportCategory.addBlockInfo(crashreportcategory, k1, l1, i2, block, this.worldObj.getBlockMetadata(k1, l1, i2));
                     throw new ReportedException(crashreport);
                  }
               }
            }
         }
      }
   }

   protected float calculateDamage(Entity entityHit) {
      float velocity = Mth.sqrt_double(
         this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ
      );
      float dmg = (float)(velocity * this.getDamage());
      if (this.getIsCritical()) {
         dmg += this.rand.nextInt(Mth.ceiling_double_int(dmg) / 2 + 2);
      }

      ArrowType type = ArrowType.getArrowById(this.getArrowId());
      if (type != null) {
         dmg *= type.getDamageMultiplier();
      }

      return dmg;
   }

   protected void handlePostDamageEffects(LivingEntity entityHit) {
      if (!this.worldObj.isRemote) {
         ArrowType<EntityTrickArrow> type = ArrowType.getArrowById(this.getArrowId());
         if (type != null) {
            DataManager.addArrowToEntity(entityHit, type, this);
         }
      }

      int k = this.getKnockbackStrength();
      if (k > 0) {
         float f3 = Mth.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (f3 > 0.0F) {
            double knockback = k * 0.6F / f3;
            entityHit.addVelocity(this.motionX * knockback, 0.1, this.motionZ * knockback);
         }
      }

      if (this.shootingEntity instanceof LivingEntity) {
         EnchantmentHelper.func_151384_a(entityHit, this.shootingEntity);
         EnchantmentHelper.func_151385_b((LivingEntity)this.shootingEntity, entityHit);
      }
   }

   public boolean onCaught(LivingEntity entity) {
      ItemStack arrowItem = ItemStack.copyItemStack(this.getArrowItem());
      if (arrowItem != null) {
         arrowItem.stackSize = 1;
         entity.setCurrentItemOrArmor(0, arrowItem);
      }

      this.setDead();
      return true;
   }

   public void writeEntityToNBT(CompoundTag compound) {
      compound.setShort("xTile", (short)this.xTile);
      compound.setShort("yTile", (short)this.yTile);
      compound.setShort("zTile", (short)this.zTile);
      compound.setShort("life", (short)this.ticksInGround);
      compound.setInteger("inTile", Block.getIdFromBlock(this.inTile));
      compound.setByte("inData", (byte)this.inData);
      compound.setByte("shake", (byte)this.arrowShake);
      compound.setByte("inGround", (byte)(this.inGround ? 1 : 0));
      compound.setByte("pickup", (byte)this.canBePickedUp);
      compound.setBoolean("horizontal", this.horizontal);
      compound.setBoolean("noEntity", this.noEntity);
      compound.setDouble("damage", this.getDamage());
      compound.setString("hero", this.getHero());
      if ((this.shooterName == null || this.shooterName.length() == 0) && this.shootingEntity instanceof Player) {
         this.shooterName = this.shootingEntity.getCommandSenderName();
      }

      compound.setString("shooter", this.shooterName == null ? "" : this.shooterName);
      compound.setInteger("arrowId", this.arrowId);
      CompoundTag nbttagcompound = new CompoundTag();
      if (this.arrowItem != null) {
         this.arrowItem.writeToNBT(nbttagcompound);
      }

      compound.setTag("arrowItem", nbttagcompound);
   }

   public void readEntityFromNBT(CompoundTag compound) {
      this.xTile = compound.getShort("xTile");
      this.yTile = compound.getShort("yTile");
      this.zTile = compound.getShort("zTile");
      this.ticksInGround = compound.getShort("life");
      this.inTile = Block.getBlockById(compound.getInteger("inTile"));
      this.inData = compound.getByte("inData") & 255;
      this.arrowShake = compound.getByte("shake") & 255;
      this.inGround = compound.getByte("inGround") == 1;
      this.canBePickedUp = compound.getByte("pickup");
      this.shooterName = compound.getString("shooter");
      this.arrowId = compound.getInteger("arrowId");
      this.horizontal = compound.getBoolean("horizontal");
      this.noEntity = compound.getBoolean("noEntity");
      this.setDamage(compound.getDouble("damage"));
      this.setHero(compound.getString("hero"));
      if (this.shooterName != null && this.shooterName.length() == 0) {
         this.shooterName = null;
      }

      ItemStack stack = ItemStack.loadItemStackFromNBT(compound.getCompoundTag("arrowItem"));
      if (stack != null) {
         this.arrowItem = stack;
      }
   }

   public void writeSpawnData(ByteBuf buffer) {
      buffer.writeInt(this.shootingEntity != null ? this.shootingEntity.getEntityId() : -1);
      ByteBufUtils.writeItemStack(buffer, this.getArrowItem());
      buffer.writeInt(this.getArrowId());
   }

   public void readSpawnData(ByteBuf buffer) {
      Entity shooter = this.worldObj.getEntityByID(buffer.readInt());
      if (shooter instanceof LivingEntity) {
         this.shootingEntity = shooter;
      }

      this.setArrowItem(ByteBufUtils.readItemStack(buffer));
      this.setArrowId(buffer.readInt());
   }

   public void inEntityUpdate(LivingEntity living) {
      this.ticksExisted++;
      if (++this.ticksInGround == 1200) {
         this.setDead();
      }
   }

   public String getCommandSenderName() {
      if (this.getArrowItem() != null) {
         return this.getArrowItem().hasDisplayName()
            ? String.format("%s[%s]%s", EnumChatFormatting.AQUA, this.getArrowItem().getDisplayName(), EnumChatFormatting.RESET)
            : this.getArrowItem().getItem().getItemStackDisplayName(this.getArrowItem());
      } else {
         return super.getCommandSenderName();
      }
   }
}

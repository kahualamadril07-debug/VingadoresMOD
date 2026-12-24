package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.weapon.ItemCapsShield;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import com.fiskmods.heroes.common.compat.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class EntityThrownShield extends ThrowableProjectile implements IEntityAdditionalSpawnData {
   private LivingEntity thrower;
   private String throwerName;
   private ItemStack shieldItem;
   private boolean electroMagnetic;
   private boolean canDoGriefing;
   public float spinTime;
   public float prevSpinTime;
   private HeroIteration shooterSuit;

   public EntityThrownShield(Level world) {
      super(world);
      this.refreshDimensions(0.8F, 0.09375F);
   }

   public EntityThrownShield(Level world, LivingEntity entity, HeroIteration iter, ItemStack stack, boolean griefing) {
      super(world, entity);
      this.thrower = entity;
      this.shooterSuit = iter;
      this.canDoGriefing = griefing;
      this.refreshDimensions(0.8F, 0.09375F);
      this.setShieldItem(stack);
      this.motionX = this.getDeltaMovement().x + entity.getDeltaMovement().x / 2.0;
      this.motionY = this.getDeltaMovement().y + entity.getDeltaMovement().y / 2.0;
      this.motionZ = this.getDeltaMovement().z + entity.getDeltaMovement().z / 2.0;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.addObject(2, (byte)0);
   }

   public boolean getShouldReturn() {
      return this.entityData.getWatchableObjectByte(2) > 0;
   }

   public void setShouldReturn(boolean flag) {
      this.entityData.updateObject(2, (byte)(flag ? 1 : 0));
   }

   public ItemStack getShieldItem() {
      return this.shieldItem;
   }

   public void setShieldItem(ItemStack stack) {
      this.shieldItem = stack;
      this.electroMagnetic = ItemCapsShield.isElectromagnetic(this.shieldItem);
   }

   public void setInPortal() {
   }

   protected float getGravityVelocity() {
      return 0.03F;
   }

   protected float func_70182_d() {
      return 2.5F;
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putBoolean("ShouldReturn", this.getShouldReturn());
      nbt.putBoolean("CanDoGriefing", this.canDoGriefing);
      if (this.shieldItem != null) {
         nbt.put("ShieldItem", this.shieldItem.save(new CompoundTag()));
      }

      if ((this.throwerName == null || this.throwerName.length() == 0) && this.thrower != null && this.thrower instanceof Player) {
         this.throwerName = this.thrower.getName().getString();
      }

      nbt.putString("ThrowerName", this.throwerName == null ? "" : this.throwerName);
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.setShouldReturn(nbt.getBoolean("ShouldReturn"));
      this.electroMagnetic = nbt.getBoolean("ElectroMagnetic");
      this.canDoGriefing = nbt.getBoolean("CanDoGriefing");
      if (nbt.contains("ShieldItem", 10)) {
         this.setShieldItem(ItemStack.loadItemStackFromNBT(nbt.getCompound("ShieldItem")));
      }

      this.throwerName = nbt.getString("ThrowerName");
      if (this.throwerName != null && this.throwerName.length() == 0) {
         this.throwerName = null;
      }
   }

   public void onUpdate() {
      if (!this.level.isClientSide && (this.getThrower() == null || !this.getThrower().isAlive())) {
         this.discard();
      }

      float velocity;
      if (this.isAlive() && this.getShouldReturn() && this.getThrower() instanceof Player) {
         Player player = (Player)this.getThrower();
         double dist = this.getDistanceToEntity(player);
         if (this.electroMagnetic && this.tickCount > 50) {
            Vec3 vec3 = Vec3.create(
                  player.getX() - this.getX(),
                  player.getBoundingBox().minY - this.getY() + player.height * 0.6,
                  player.getZ() - this.getZ()
               )
               .normalize();
            double d = 0.2 + this.tickCount / 15.0F;
            this.motionX = vec3.x * d;
            this.motionY = vec3.y * d;
            this.motionZ = vec3.z * d;
            this.noClip = true;
         }

         velocity = Mth.sqrt(
            this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
         );
         if (!this.level.isClientSide && dist <= Mth.clamp(velocity * 3.0F, 1.0, 5.0)) {
            if (player.getInventory().getMainHandItem() == null) {
               player.setItemSlot(0, this.shieldItem);
               this.shieldItem = null;
            } else if (player.getInventory().addItemStackToInventory(this.shieldItem)) {
               this.shieldItem = null;
            }

            this.discard();
         }
      } else {
         velocity = Mth.sqrt(
            this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
         );
      }

      this.prevSpinTime = this.spinTime;
      if (this.spinTime == 0.0F) {
         this.spinTime = this.random.nextFloat() * 100.0F;
         this.prevSpinTime = this.spinTime;
      }

      this.spinTime += velocity;
      if (!this.getShouldReturn()) {
         super.onUpdate();
      } else {
         super.baseTick();
         Vec3 pos = Vec3.create(this.getX(), this.getY(), this.getZ());
         Vec3 nextPos = Vec3.create(
            this.getX() + this.getDeltaMovement().x, this.getY() + this.getDeltaMovement().y, this.getZ() + this.getDeltaMovement().z
         );
         MovingObjectPosition mop = this.level.rayTraceBlocks(pos, nextPos);
         pos = Vec3.create(this.getX(), this.getY(), this.getZ());
         nextPos = Vec3.create(this.getX() + this.getDeltaMovement().x, this.getY() + this.getDeltaMovement().y, this.getZ() + this.getDeltaMovement().z);
         if (mop != null) {
            nextPos = Vec3.create(mop.hitVec.x, mop.hitVec.y, mop.hitVec.z);
         }

         if (!this.level.isClientSide) {
            Entity entity = null;
            List<Entity> list = this.level
               .getEntities(this, this.getBoundingBox().addCoord(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z).expand(1.0, 1.0, 1.0));
            double minDist = 0.0;

            for (Entity entity1 : list) {
               if (entity1.canBeCollidedWith() && (entity1 != this.getThrower() || this.tickCount >= 5)) {
                  AABB aabb = entity1.getBoundingBox().expand(0.3F, 0.3F, 0.3F);
                  MovingObjectPosition mop1 = aabb.calculateIntercept(pos, nextPos);
                  if (mop1 != null) {
                     double dist = pos.distanceTo(mop1.hitVec);
                     if (dist < minDist || minDist == 0.0) {
                        entity = entity1;
                        minDist = dist;
                     }
                  }
               }
            }

            if (entity != null) {
               mop = new MovingObjectPosition(entity);
            }
         }

         if (mop != null) {
            this.onImpact(mop);
         }

         float motion = Mth.sqrt(this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().z * this.getDeltaMovement().z);
         this.yRot = (float)(Math.atan2(this.getDeltaMovement().x, this.getDeltaMovement().z) * 180.0 / Math.PI);
         this.xRot = (float)(Math.atan2(this.getDeltaMovement().y, motion) * 180.0 / Math.PI);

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
         this.posX = this.getX() + this.getDeltaMovement().x;
         this.posY = this.getY() + this.getDeltaMovement().y;
         this.posZ = this.getZ() + this.getDeltaMovement().z;
         float f = 0.99F;
         float f1 = this.getGravityVelocity();
         if (this.isInWater()) {
            for (int i = 0; i < 4; i++) {
               float f2 = 0.25F;
               this.level
                  .spawnParticle(
                     "bubble",
                     this.getX() - this.getDeltaMovement().x * f2,
                     this.getY() - this.getDeltaMovement().y * f2,
                     this.getZ() - this.getDeltaMovement().z * f2,
                     this.getDeltaMovement().x,
                     this.getDeltaMovement().y,
                     this.getDeltaMovement().z
                  );
            }

            f = 0.8F;
         }

         this.getDeltaMovement().x *= f;
         this.getDeltaMovement().y *= f;
         this.getDeltaMovement().z *= f;
         this.getDeltaMovement().y -= f1;
         this.setPos(this.getX(), this.getY(), this.getZ());
      }
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         int x = mop.blockX;
         int y = mop.blockY;
         int z = mop.blockZ;
         Block block = this.level.getBlockState(x, y, z);
         if (!this.level.isClientSide
            && this.canDoGriefing
            && block.defaultBlockState() == Material.glass
            && block.defaultDestroyTime(this.level, x, y, z) >= 0.0F
            && GriefRules.THROWNSHIELD.get()) {
            ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
            ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
            int r = 1;

            for (int i = -r; i <= r; i++) {
               for (int j = -r; j <= r; j++) {
                  int x1 = x + (dir.ordinal() >= 2 && rot.offsetX == 0 ? 0 : i);
                  int y1 = y + (dir.ordinal() > 1 && rot.offsetY == 0 ? j : 0);
                  int z1 = z + (dir.ordinal() < 2 ? j : (rot.offsetZ != 0 ? i : 0));
                  Block block1 = this.level.getBlockState(x1, y1, z1);
                  if (block1.defaultBlockState() == Material.glass && block.defaultDestroyTime(this.level, x1, y1, z1) >= 0.0F) {
                     this.level.onRemove(x1, y1, z1, true);
                  }
               }
            }
         } else if (block.getCollisionShape(this.level, x, y, z) == null) {
            if (!this.level.isClientSide
               && this.canDoGriefing
               && (block == Blocks.vine || block == Blocks.double_plant)
               && GriefRules.THROWNSHIELD.get()) {
               if (block == Blocks.double_plant) {
                  int metadata = this.level.getBlockMetadata(x, y, z);
                  int i = BlockDoublePlant.func_149890_d(metadata);
                  if (BlockDoublePlant.func_149887_c(metadata) && (i == 0 || i == 2)) {
                     this.level.onRemove(x, y, z, true);
                     this.level.setBlock(x, y - 1, z, Blocks.tallgrass, i == 0 ? 1 : 2, 2);
                     return;
                  }
               }

               this.level.onRemove(x, y, z, true);
            }

            return;
         }
      }

      if (this.getThrower() != null && mop.entityHit != this.getThrower()) {
         float velocity = Mth.sqrt(
            this.getDeltaMovement().x * this.getDeltaMovement().x + this.getDeltaMovement().y * this.getDeltaMovement().y + this.getDeltaMovement().z * this.getDeltaMovement().z
         );
         float f = 0.75F;
         if (mop.entityHit != null) {
            DamageSource source = ModDamageSources.causeShieldDamage(this, this.getThrower());
            Hero hero = HeroTracker.get(this.getThrower());
            float damage = 7.0F;
            damage = SHHelper.calculateItemDamage(this.getThrower(), hero, mop.entityHit, this.shieldItem, damage, true) * 1.5F;
            if (mop.entityHit.hurt(source, Mth.clamp(damage * velocity, 0.0F, damage))) {
               SHHelper.ignite(mop.entityHit, EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, this.shieldItem) * 2);
               if (!this.level.isClientSide && this.shieldItem != null) {
                  this.shieldItem.damageItem(1, this.getThrower());
               }
            }

            Vec3 motion = Vectors.multiply(Vectors.centerOf(this).subtract(Vectors.centerOf(this.getThrower())), velocity * f / 10.0F);
            this.motionX = motion.x;
            this.motionY = motion.y + 0.175;
            this.motionZ = motion.z;
         } else {
            int x = Mth.floor(this.getX());
            int y = Mth.floor(this.getY() + this.getEyeHeight());
            int z = Mth.floor(this.getZ());
            if (velocity < 0.75F && this.electroMagnetic && this.tickCount < 50) {
               this.tickCount = 50;
            } else if (!this.level.isEmptyBlock(x, y, z) && this.level.getBlockState(x, y, z).canOcclude()) {
               if (this.electroMagnetic) {
                  if (this.tickCount < 50) {
                     this.tickCount = 50;
                  }
               } else {
                  this.discard();
               }
            } else if (velocity > 0.5F) {
               ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
               Block block = this.level.getBlockState(mop.blockX, mop.blockY, mop.blockZ);
               if (block.defaultBlockState() != Material.air) {
                  block.entityInside(this.level, mop.blockX, mop.blockY, mop.blockZ, this);
               }

               if (block.getCollisionShape(this.level, mop.blockX, mop.blockY, mop.blockZ) != null
                  && this.level.isEmptyBlock(mop.blockX + dir.offsetX, mop.blockY + dir.offsetY, mop.blockZ + dir.offsetZ)) {
                  this.motionX = this.getDeltaMovement().x * ((1 - Math.abs(dir.offsetX) * 2) * f);
                  this.motionY = this.getDeltaMovement().y * ((1 - Math.abs(dir.offsetY) * 2) * f);
                  this.motionZ = this.getDeltaMovement().z * ((1 - Math.abs(dir.offsetZ) * 2) * f);
               }
            } else if (this.electroMagnetic) {
               if (this.tickCount < 50) {
                  this.tickCount = 50;
               }
            } else {
               this.discard();
            }
         }

         this.level.playSound(this, SHSounds.ITEM_SHIELD_HIT.toString(), 1.0F, 1.0F + (this.random.nextFloat() - 0.5F) * 0.2F);
         this.setShouldReturn(true);
      }
   }

   public void discard() {
      if (!this.level.isClientSide && this.shieldItem != null && !this.isDead) {
         if (this.getThrower() instanceof Player) {
            Player player = (Player)this.getThrower();
            if (this.getDistanceToEntity(player) <= 5.0F) {
               if (player.getInventory().getMainHandItem() == null) {
                  player.setItemSlot(0, this.shieldItem);
                  this.shieldItem = null;
               } else if (player.getInventory().addItemStackToInventory(this.shieldItem)) {
                  this.shieldItem = null;
               }
            }
         }

         if (this.shieldItem != null) {
            ItemEntity entityitem = new ItemEntity(this.level);
            entityitem.moveTo(this.getX(), this.getY(), this.getZ(), 0.0F, 0.0F);
            entityitem.setEntityItemStack(this.shieldItem);
            this.level.addFreshEntity(entityitem);
         }
      }

      super.discard();
   }

   public HeroIteration getShooterSuit() {
      return this.shooterSuit;
   }

   public LivingEntity getThrower() {
      if (this.thrower == null && this.throwerName != null && this.throwerName.length() > 0) {
         this.thrower = this.level.getPlayerByName(this.throwerName);
      }

      return this.thrower;
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.level.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.thrower = (LivingEntity)entity;
      }

      if (buf.readBoolean()) {
         this.setShieldItem(ByteBufUtils.readItemStack(buf));
      }

      String s = ByteBufUtils.readUTF8String(buf);
      this.shooterSuit = s.isEmpty() ? null : HeroIteration.get(s);
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.thrower != null ? this.thrower.getId() : -1);
      buf.writeBoolean(this.shieldItem != null);
      if (this.shieldItem != null) {
         ByteBufUtils.writeItemStack(buf, this.shieldItem);
      }

      ByteBufUtils.writeUTF8String(buf, this.shooterSuit != null ? this.shooterSuit.getName() : "");
   }
}

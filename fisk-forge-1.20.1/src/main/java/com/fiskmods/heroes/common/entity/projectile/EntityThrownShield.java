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
import net.minecraftforge.registries.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockDoublePlant;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.item.EntityItem;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.entity.projectile.EntityThrowable;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.level.Level;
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
      this.setSize(0.8F, 0.09375F);
   }

   public EntityThrownShield(Level world, LivingEntity entity, HeroIteration iter, ItemStack stack, boolean griefing) {
      super(world, entity);
      this.thrower = entity;
      this.shooterSuit = iter;
      this.canDoGriefing = griefing;
      this.setSize(0.8F, 0.09375F);
      this.setShieldItem(stack);
      this.motionX = this.motionX + entity.motionX / 2.0;
      this.motionY = this.motionY + entity.motionY / 2.0;
      this.motionZ = this.motionZ + entity.motionZ / 2.0;
   }

   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(2, (byte)0);
   }

   public boolean getShouldReturn() {
      return this.dataWatcher.getWatchableObjectByte(2) > 0;
   }

   public void setShouldReturn(boolean flag) {
      this.dataWatcher.updateObject(2, (byte)(flag ? 1 : 0));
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

   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setBoolean("ShouldReturn", this.getShouldReturn());
      nbt.setBoolean("CanDoGriefing", this.canDoGriefing);
      if (this.shieldItem != null) {
         nbt.setTag("ShieldItem", this.shieldItem.writeToNBT(new CompoundTag()));
      }

      if ((this.throwerName == null || this.throwerName.length() == 0) && this.thrower != null && this.thrower instanceof Player) {
         this.throwerName = this.thrower.getCommandSenderName();
      }

      nbt.setString("ThrowerName", this.throwerName == null ? "" : this.throwerName);
   }

   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      this.setShouldReturn(nbt.getBoolean("ShouldReturn"));
      this.electroMagnetic = nbt.getBoolean("ElectroMagnetic");
      this.canDoGriefing = nbt.getBoolean("CanDoGriefing");
      if (nbt.hasKey("ShieldItem", 10)) {
         this.setShieldItem(ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("ShieldItem")));
      }

      this.throwerName = nbt.getString("ThrowerName");
      if (this.throwerName != null && this.throwerName.length() == 0) {
         this.throwerName = null;
      }
   }

   public void onUpdate() {
      if (!this.worldObj.isRemote && (this.getThrower() == null || !this.getThrower().isEntityAlive())) {
         this.setDead();
      }

      float velocity;
      if (this.isEntityAlive() && this.getShouldReturn() && this.getThrower() instanceof Player) {
         Player player = (Player)this.getThrower();
         double dist = this.getDistanceToEntity(player);
         if (this.electroMagnetic && this.ticksExisted > 50) {
            Vec3 vec3 = Vec3.createVectorHelper(
                  player.posX - this.posX,
                  player.boundingBox.minY - this.posY + player.height * 0.6,
                  player.posZ - this.posZ
               )
               .normalize();
            double d = 0.2 + this.ticksExisted / 15.0F;
            this.motionX = vec3.xCoord * d;
            this.motionY = vec3.yCoord * d;
            this.motionZ = vec3.zCoord * d;
            this.noClip = true;
         }

         velocity = Mth.sqrt_double(
            this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ
         );
         if (!this.worldObj.isRemote && dist <= Mth.clamp_double(velocity * 3.0F, 1.0, 5.0)) {
            if (player.inventory.getCurrentItem() == null) {
               player.setCurrentItemOrArmor(0, this.shieldItem);
               this.shieldItem = null;
            } else if (player.inventory.addItemStackToInventory(this.shieldItem)) {
               this.shieldItem = null;
            }

            this.setDead();
         }
      } else {
         velocity = Mth.sqrt_double(
            this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ
         );
      }

      this.prevSpinTime = this.spinTime;
      if (this.spinTime == 0.0F) {
         this.spinTime = this.rand.nextFloat() * 100.0F;
         this.prevSpinTime = this.spinTime;
      }

      this.spinTime += velocity;
      if (!this.getShouldReturn()) {
         super.onUpdate();
      } else {
         super.onEntityUpdate();
         Vec3 pos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
         Vec3 nextPos = Vec3.createVectorHelper(
            this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ
         );
         MovingObjectPosition mop = this.worldObj.rayTraceBlocks(pos, nextPos);
         pos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
         nextPos = Vec3.createVectorHelper(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         if (mop != null) {
            nextPos = Vec3.createVectorHelper(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
         }

         if (!this.worldObj.isRemote) {
            Entity entity = null;
            List<Entity> list = this.worldObj
               .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.addCoord(this.motionX, this.motionY, this.motionZ).expand(1.0, 1.0, 1.0));
            double minDist = 0.0;

            for (Entity entity1 : list) {
               if (entity1.canBeCollidedWith() && (entity1 != this.getThrower() || this.ticksExisted >= 5)) {
                  AABB aabb = entity1.boundingBox.expand(0.3F, 0.3F, 0.3F);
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

         float motion = Mth.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);
         this.rotationPitch = (float)(Math.atan2(this.motionY, motion) * 180.0 / Math.PI);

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
         this.posX = this.posX + this.motionX;
         this.posY = this.posY + this.motionY;
         this.posZ = this.posZ + this.motionZ;
         float f = 0.99F;
         float f1 = this.getGravityVelocity();
         if (this.isInWater()) {
            for (int i = 0; i < 4; i++) {
               float f2 = 0.25F;
               this.worldObj
                  .spawnParticle(
                     "bubble",
                     this.posX - this.motionX * f2,
                     this.posY - this.motionY * f2,
                     this.posZ - this.motionZ * f2,
                     this.motionX,
                     this.motionY,
                     this.motionZ
                  );
            }

            f = 0.8F;
         }

         this.motionX *= f;
         this.motionY *= f;
         this.motionZ *= f;
         this.motionY -= f1;
         this.setPosition(this.posX, this.posY, this.posZ);
      }
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         int x = mop.blockX;
         int y = mop.blockY;
         int z = mop.blockZ;
         Block block = this.worldObj.getBlock(x, y, z);
         if (!this.worldObj.isRemote
            && this.canDoGriefing
            && block.getMaterial() == Material.glass
            && block.getBlockHardness(this.worldObj, x, y, z) >= 0.0F
            && GriefRules.THROWNSHIELD.get()) {
            ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
            ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
            int r = 1;

            for (int i = -r; i <= r; i++) {
               for (int j = -r; j <= r; j++) {
                  int x1 = x + (dir.ordinal() >= 2 && rot.offsetX == 0 ? 0 : i);
                  int y1 = y + (dir.ordinal() > 1 && rot.offsetY == 0 ? j : 0);
                  int z1 = z + (dir.ordinal() < 2 ? j : (rot.offsetZ != 0 ? i : 0));
                  Block block1 = this.worldObj.getBlock(x1, y1, z1);
                  if (block1.getMaterial() == Material.glass && block.getBlockHardness(this.worldObj, x1, y1, z1) >= 0.0F) {
                     this.worldObj.breakBlock(x1, y1, z1, true);
                  }
               }
            }
         } else if (block.getCollisionBoundingBoxFromPool(this.worldObj, x, y, z) == null) {
            if (!this.worldObj.isRemote
               && this.canDoGriefing
               && (block == Blocks.vine || block == Blocks.double_plant)
               && GriefRules.THROWNSHIELD.get()) {
               if (block == Blocks.double_plant) {
                  int metadata = this.worldObj.getBlockMetadata(x, y, z);
                  int i = BlockDoublePlant.func_149890_d(metadata);
                  if (BlockDoublePlant.func_149887_c(metadata) && (i == 0 || i == 2)) {
                     this.worldObj.breakBlock(x, y, z, true);
                     this.worldObj.setBlock(x, y - 1, z, Blocks.tallgrass, i == 0 ? 1 : 2, 2);
                     return;
                  }
               }

               this.worldObj.breakBlock(x, y, z, true);
            }

            return;
         }
      }

      if (this.getThrower() != null && mop.entityHit != this.getThrower()) {
         float velocity = Mth.sqrt_double(
            this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ
         );
         float f = 0.75F;
         if (mop.entityHit != null) {
            DamageSource source = ModDamageSources.causeShieldDamage(this, this.getThrower());
            Hero hero = HeroTracker.get(this.getThrower());
            float damage = 7.0F;
            damage = SHHelper.calculateItemDamage(this.getThrower(), hero, mop.entityHit, this.shieldItem, damage, true) * 1.5F;
            if (mop.entityHit.attackEntityFrom(source, Mth.clamp_float(damage * velocity, 0.0F, damage))) {
               SHHelper.ignite(mop.entityHit, EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, this.shieldItem) * 2);
               if (!this.worldObj.isRemote && this.shieldItem != null) {
                  this.shieldItem.damageItem(1, this.getThrower());
               }
            }

            Vec3 motion = Vectors.multiply(Vectors.centerOf(this).subtract(Vectors.centerOf(this.getThrower())), velocity * f / 10.0F);
            this.motionX = motion.xCoord;
            this.motionY = motion.yCoord + 0.175;
            this.motionZ = motion.zCoord;
         } else {
            int x = Mth.floor_double(this.posX);
            int y = Mth.floor_double(this.posY + this.getEyeHeight());
            int z = Mth.floor_double(this.posZ);
            if (velocity < 0.75F && this.electroMagnetic && this.ticksExisted < 50) {
               this.ticksExisted = 50;
            } else if (!this.worldObj.isAirBlock(x, y, z) && this.worldObj.getBlock(x, y, z).isOpaqueCube()) {
               if (this.electroMagnetic) {
                  if (this.ticksExisted < 50) {
                     this.ticksExisted = 50;
                  }
               } else {
                  this.setDead();
               }
            } else if (velocity > 0.5F) {
               ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
               Block block = this.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ);
               if (block.getMaterial() != Material.air) {
                  block.onEntityCollidedWithBlock(this.worldObj, mop.blockX, mop.blockY, mop.blockZ, this);
               }

               if (block.getCollisionBoundingBoxFromPool(this.worldObj, mop.blockX, mop.blockY, mop.blockZ) != null
                  && this.worldObj.isAirBlock(mop.blockX + dir.offsetX, mop.blockY + dir.offsetY, mop.blockZ + dir.offsetZ)) {
                  this.motionX = this.motionX * ((1 - Math.abs(dir.offsetX) * 2) * f);
                  this.motionY = this.motionY * ((1 - Math.abs(dir.offsetY) * 2) * f);
                  this.motionZ = this.motionZ * ((1 - Math.abs(dir.offsetZ) * 2) * f);
               }
            } else if (this.electroMagnetic) {
               if (this.ticksExisted < 50) {
                  this.ticksExisted = 50;
               }
            } else {
               this.setDead();
            }
         }

         this.worldObj.playSoundAtEntity(this, SHSounds.ITEM_SHIELD_HIT.toString(), 1.0F, 1.0F + (this.rand.nextFloat() - 0.5F) * 0.2F);
         this.setShouldReturn(true);
      }
   }

   public void setDead() {
      if (!this.worldObj.isRemote && this.shieldItem != null && !this.isDead) {
         if (this.getThrower() instanceof Player) {
            Player player = (Player)this.getThrower();
            if (this.getDistanceToEntity(player) <= 5.0F) {
               if (player.inventory.getCurrentItem() == null) {
                  player.setCurrentItemOrArmor(0, this.shieldItem);
                  this.shieldItem = null;
               } else if (player.inventory.addItemStackToInventory(this.shieldItem)) {
                  this.shieldItem = null;
               }
            }
         }

         if (this.shieldItem != null) {
            ItemEntity entityitem = new ItemEntity(this.worldObj);
            entityitem.setLocationAndAngles(this.posX, this.posY, this.posZ, 0.0F, 0.0F);
            entityitem.setEntityItemStack(this.shieldItem);
            this.worldObj.spawnEntityInWorld(entityitem);
         }
      }

      super.setDead();
   }

   public HeroIteration getShooterSuit() {
      return this.shooterSuit;
   }

   public LivingEntity getThrower() {
      if (this.thrower == null && this.throwerName != null && this.throwerName.length() > 0) {
         this.thrower = this.worldObj.getPlayerEntityByName(this.throwerName);
      }

      return this.thrower;
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.worldObj.getEntityByID(buf.readInt());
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
      buf.writeInt(this.thrower != null ? this.thrower.getEntityId() : -1);
      buf.writeBoolean(this.shieldItem != null);
      if (this.shieldItem != null) {
         ByteBufUtils.writeItemStack(buf, this.shieldItem);
      }

      ByteBufUtils.writeUTF8String(buf, this.shooterSuit != null ? this.shooterSuit.getName() : "");
   }
}

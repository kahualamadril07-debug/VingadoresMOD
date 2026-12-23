package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraftforge.registries.IEntityAdditionalSpawnData;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.monster.EntityCreeper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class EntityEarthCrack extends Entity implements IEntityAdditionalSpawnData {
   public LivingEntity caster;
   public LivingEntity target;
   private DamageProfile damageProfile = DamageProfiles.EARTH_CRACK;

   public EntityEarthCrack(Level world) {
      super(world);
      this.noClip = true;
      this.renderDistanceWeight = 10.0;
      this.ignoreFrustumCheck = true;
      this.preventEntitySpawning = false;
      this.setSize(0.1F, 0.1F);
   }

   public EntityEarthCrack(Level world, LivingEntity caster, LivingEntity target, DamageProfile profile) {
      this(world);
      this.caster = caster;
      this.target = target;
      int x = Mth.floor_double(target.posX);
      int y = Mth.floor_double(target.posY) - 1;
      int z = Mth.floor_double(target.posZ);
      Block block = null;

      while (
         y > 0
            && (
               (block = this.worldObj.getBlock(x, y, z)).isAir(this.worldObj, x, y, z)
                  || !block.isSideSolid(this.worldObj, x, y, z, ForgeDirection.UP)
            )
      ) {
         y--;
      }

      if (block != null) {
         y = (int)(y + block.getBlockBoundsMaxY());
      }

      this.setPosition(x + 0.5, y, z + 0.5);
      this.damageProfile = profile;
   }

   public void onUpdate() {
      if (this.target != null) {
         int ticks = 60;
         this.target.motionX = this.target.motionZ = 0.0;
         if (this.ticksExisted < ticks / 2.5F) {
            this.target.motionY = this.target.motionY + (0.075 + 0.04 * FiskMath.curveCrests(Math.min(this.ticksExisted * 2.5F / ticks, 1.0F)));
         } else if (this.ticksExisted < ticks - 5) {
            this.target.motionY *= 0.9;
            this.target.motionY += 0.075;
         } else {
            this.target.motionY -= 0.65;
            this.target.fallDistance = 0.0F;
         }
      }

      if (this.ticksExisted > 60 || this.target != null && this.target.isDead) {
         if (this.target != null && !this.target.isDead && !this.worldObj.isRemote) {
            if (this.target instanceof Creeper) {
               SHReflection.creeperExplode((Creeper)this.target);
            } else {
               this.target.hurtResistantTime = 0;
               this.damageProfile.apply(this.target, SHHelper.filterDuplicate(this.caster), ModDamageSources.EARTH_CRACK, false);
               this.playSound("random.fizz", 2.0F, 1.5F);
            }
         }

         this.setDead();
      }
   }

   @SideOnly(Side.CLIENT)
   public float getShadowSize() {
      return 0.0F;
   }

   public boolean isBurning() {
      return false;
   }

   public boolean shouldRenderInPass(int pass) {
      return pass == 1;
   }

   public boolean writeToNBTOptional(CompoundTag nbttagcompound) {
      return false;
   }

   public void readEntityFromNBT(CompoundTag nbttagcompound) {
   }

   public void writeEntityToNBT(CompoundTag nbttagcompound) {
   }

   protected void entityInit() {
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.caster != null ? this.caster.getEntityId() : -1);
      buf.writeInt(this.target != null ? this.target.getEntityId() : -1);
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.worldObj.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.caster = (LivingEntity)entity;
      }

      entity = this.worldObj.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.target = (LivingEntity)entity;
      }
   }
}

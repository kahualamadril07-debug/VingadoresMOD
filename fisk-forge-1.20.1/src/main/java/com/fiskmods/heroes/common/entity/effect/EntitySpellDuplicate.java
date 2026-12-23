package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.Vec3Container;
import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataHolderProxy;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.entity.INonBreathing;
import com.fiskmods.heroes.common.entity.projectile.INonSolid;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.FiskMath;
import net.minecraftforge.registries.IEntityAdditionalSpawnData;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.IEntityOwnable;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.scores.Team;
import net.minecraft.server.players.PreYggdrasilConverter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;

public class EntitySpellDuplicate
   extends LivingEntity
   implements IEntityOwnable,
   IDataHolder,
   DataHolderProxy.Interface,
   IHeroTrackedEntity,
   IEntityAdditionalSpawnData,
   INonSolid,
   INonBreathing {
   public final DataContainer data = new DataHolderProxy(DataSyncer.NONE, this);
   private float spreadTimer;
   private float prevSpreadTimer;
   private Vec3Container rotationCenter;
   private LivingEntity ownerEntity;
   private LivingEntity target;

   public EntitySpellDuplicate(Level world) {
      super(world);
      this.entityCollisionReduction = 1.0F;
   }

   public EntitySpellDuplicate(LivingEntity owner, LivingEntity target, float offset) {
      this(owner.worldObj);
      this.setOwner(owner.getUniqueID().toString());
      this.setTarget(target);
      this.setSize(owner.width, owner.height);
      this.setPositionAndRotation(owner.posX, owner.posY, owner.posZ, owner.rotationYaw, owner.rotationPitch);
      this.setRotationOffset(offset);
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(Attributes.attackDamage).setBaseValue(1.0);
      this.getEntityAttribute(Attributes.maxHealth).setBaseValue(20.0);
   }

   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public DataContainer getData() {
      return this.data;
   }

   public int getMaxInPortalTime() {
      return 80;
   }

   public int getPortalCooldown() {
      return 10;
   }

   protected String getSwimSound() {
      return "game.player.swim";
   }

   protected String getSplashSound() {
      return "game.player.swim.splash";
   }

   protected String getHurtSound() {
      return "game.player.hurt";
   }

   protected String getDeathSound() {
      return "game.player.die";
   }

   public void onUpdate() {
      this.newPosRotationIncrements = 0;
      super.onUpdate();
      float rotation = Math.abs(this.getRotationOffset());
      this.prevSpreadTimer = this.spreadTimer;
      if (this.spreadTimer < rotation) {
         this.spreadTimer += 10.0F;
      }

      LivingEntity owner = this.getOwner();
      this.fallDistance = 0.0F;
      if (owner != null && this.rotationCenter != null) {
         float offset = this.getMirroredRotation(1.0F);
         float rot = (float)Math.toRadians(offset);
         float f1 = Mth.cos(rot);
         float f2 = Mth.sin(rot);
         double cx = this.rotationCenter.getX();
         double cz = this.rotationCenter.getZ();
         double d0 = (owner.posX - cx) * f1 + (owner.posZ - cz) * f2 + cx;
         double d2 = (owner.posZ - cz) * f1 - (owner.posX - cx) * f2 + cz;
         this.rotationPitch = owner.rotationPitch;
         this.rotationYaw = owner.rotationYaw - offset;
         this.rotationYawHead = owner.rotationYawHead - offset;
         this.renderYawOffset = owner.renderYawOffset - offset;
         this.isSwingInProgress = owner.isSwingInProgress;
         this.swingProgress = owner.swingProgress;
         this.setSneaking(owner.isSneaking());
         this.setSprinting(owner.isSprinting());
         this.setPosition(d0, owner.boundingBox.minY, d2);
         if (this.target == null) {
            this.setDead();
         } else if (this.target.isDead || owner.isDead || this.getDistanceToEntity(this.target) > 32.0F || !Modifier.SPELLCASTING.test(owner)) {
            this.setHealth(0.0F);
         }
      }

      this.spreadTimer = Mth.clamp_float(this.spreadTimer, 0.0F, rotation);
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (source != DamageSource.starve
         && source != DamageSource.drown
         && source != DamageSource.inWall
         && source != DamageSource.lava
         && source != DamageSource.cactus
         && source != DamageSource.inFire
         && source != DamageSource.fall
         && super.attackEntityFrom(source, amount)) {
         this.setHealth(0.0F);
         return true;
      } else {
         return false;
      }
   }

   protected void onDeathUpdate() {
      if (++this.deathTime == 4) {
         this.setDead();
      }
   }

   public String getCommandSenderName() {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getCommandSenderName() : super.getCommandSenderName();
   }

   public AABB getCollisionBox(Entity entity) {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getCollisionBox(entity) : super.getCollisionBox(entity);
   }

   public AABB getBoundingBox() {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getBoundingBox() : super.getBoundingBox();
   }

   public void applyEntityCollision(Entity entity) {
      if (!this.isOwner(entity)) {
         super.applyEntityCollision(entity);
      }
   }

   protected void collideWithEntity(Entity entity) {
      if (!this.isOwner(entity)) {
         super.collideWithEntity(entity);
      }
   }

   @Override
   public <T> void set(DataVar<T> data, T value) {
   }

   @Override
   public <T> T get(DataVar<T> data) {
      LivingEntity owner = this.getOwner();
      return owner != null ? data.get(owner) : data.getDefault();
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, "");
      this.dataWatcher.addObject(17, 0.0F);
   }

   public String func_152113_b() {
      return this.dataWatcher.getWatchableObjectString(16);
   }

   public void setOwner(String owner) {
      this.dataWatcher.updateObject(16, owner);
   }

   public float getRotationOffset() {
      return this.dataWatcher.getWatchableObjectFloat(17);
   }

   public void setRotationOffset(float offset) {
      this.dataWatcher.updateObject(17, Mth.wrapAngleTo180_float(offset));
   }

   public float getMirroredRotation(float partialTicks) {
      float rot = this.getRotationOffset();
      return FiskMath.curve((rot < 0.0F ? -1 : 1) * FiskMath.lerp(this.prevSpreadTimer, this.spreadTimer, partialTicks) / rot) * rot;
   }

   public void setTarget(LivingEntity entity) {
      if (entity == null) {
         this.rotationCenter = new Vec3Container(() -> 0.0, () -> 0.0, () -> 0.0);
      } else {
         this.rotationCenter = Vec3Container.wrap(entity);
      }

      this.target = entity;
   }

   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      this.setRotationOffset(nbt.getFloat("RotationOffset"));
      String s = "";
      if (nbt.hasKey("OwnerUUID", 8)) {
         s = nbt.getString("OwnerUUID");
      } else {
         s = PreYggdrasilConverter.func_152719_a(nbt.getString("Owner"));
      }

      if (s.length() > 0) {
         this.setOwner(s);
      }

      this.setTarget(null);
      this.setDead();
   }

   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setFloat("RotationOffset", this.getRotationOffset());
      if (this.func_152113_b() == null) {
         nbt.setString("OwnerUUID", "");
      } else {
         nbt.setString("OwnerUUID", this.func_152113_b());
      }
   }

   public LivingEntity getOwner() {
      if (this.ownerEntity != null) {
         return this.ownerEntity;
      }

      try {
         UUID uuid = UUID.fromString(this.func_152113_b());
         return this.ownerEntity = uuid == null ? null : this.worldObj.getPlayerEntityByUUID(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public boolean isOwner(Entity entity) {
      return entity == this.getOwner();
   }

   public Team getTeam() {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getTeam() : super.getTeam();
   }

   public boolean isOnSameTeam(LivingEntity entity) {
      LivingEntity owner = this.getOwner();
      if (entity == owner) {
         return true;
      } else {
         return owner != null ? owner.isOnSameTeam(entity) : super.isOnSameTeam(entity);
      }
   }

   public ItemStack getHeldItem() {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getHeldItem() : null;
   }

   public ItemStack getEquipmentInSlot(int slot) {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getEquipmentInSlot(slot) : null;
   }

   public void setCurrentItemOrArmor(int slot, ItemStack stack) {
   }

   public ItemStack[] getInventory() {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getInventory() : new ItemStack[0];
   }

   @SideOnly(Side.CLIENT)
   public boolean isInvisibleToPlayer(Player player) {
      LivingEntity owner = this.getOwner();
      return owner != player && (owner != null ? owner.isInvisibleToPlayer(player) : super.isInvisibleToPlayer(player));
   }

   @SideOnly(Side.CLIENT)
   public boolean getAlwaysRenderNameTagForRender() {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getAlwaysRenderNameTagForRender() : super.getAlwaysRenderNameTagForRender();
   }

   @SideOnly(Side.CLIENT)
   public IIcon getItemIcon(ItemStack stack, int ticksUsing) {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getItemIcon(stack, ticksUsing) : super.getItemIcon(stack, ticksUsing);
   }

   public boolean isInvisible() {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.isInvisible() : super.isInvisible();
   }

   public boolean isPushedByWater() {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.isPushedByWater() : super.isPushedByWater();
   }

   public float getAIMoveSpeed() {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getAIMoveSpeed() : super.getAIMoveSpeed();
   }

   @Override
   public HeroIteration getWornSuit() {
      LivingEntity owner = this.getOwner();
      return owner != null ? HeroTracker.iter(owner) : null;
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.worldObj.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.setTarget((LivingEntity)entity);
      }
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.target != null ? this.target.getEntityId() : -1);
   }
}

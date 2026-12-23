package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.ai.EntityAIFollowOwner2;
import com.fiskmods.heroes.common.entity.ai.EntityAIIronManAttack;
import com.fiskmods.heroes.common.entity.ai.EntityAIOwnerHurtByTarget2;
import com.fiskmods.heroes.common.entity.ai.EntityAIOwnerHurtTarget2;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.interaction.InteractionRepulsor;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.registries.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.EntityCreature;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.IEntityLivingData;
import net.minecraft.world.level.entity.IEntityOwnable;
import net.minecraft.world.level.entity.IRangedAttackMob;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.ai.EntityAIAttackOnCollide;
import net.minecraft.world.level.entity.ai.EntityAIHurtByTarget;
import net.minecraft.world.level.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.world.level.entity.ai.EntityAISwimming;
import net.minecraft.world.level.entity.monster.IMob;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.scores.Team;
import net.minecraft.server.players.PreYggdrasilConverter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;

public class EntityIronMan
   extends PathfinderMob
   implements IEntityOwnable,
   IDataHolder,
   IHeroTrackedEntity,
   IRangedAttackMob,
   INonBreathing,
   IEntityAdditionalSpawnData {
   public final DataContainer data = new DataContainer(DataSyncer.PLAYER);
   private HeroIteration wornSuit;
   private int aggroTimer;
   public int exitTimer;

   public EntityIronMan(Level world) {
      super(world);
      this.getNavigator().setAvoidsWater(true);
      this.tasks.addTask(1, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAIIronManAttack(this, 1.0, 30, 40, 30.0F));
      this.tasks.addTask(3, new EntityAIAttackOnCollide(this, 1.0, true));
      this.tasks.addTask(4, new EntityAIFollowOwner2(this, 1.0, 8.0F, 2.0F));
      this.targetTasks.addTask(1, new EntityAIOwnerHurtByTarget2(this));
      this.targetTasks.addTask(2, new EntityAIOwnerHurtTarget2(this));
      this.targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
      this.targetTasks.addTask(4, new EntityAINearestAttackableTarget(this, IMob.class, 0, true));
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(Attributes.attackDamage).setBaseValue(1.0);
      this.getAttributeMap().registerAttribute(ArmorAttribute.STEP_HEIGHT);
      this.getEntityAttribute(Attributes.maxHealth).setBaseValue(20.0);
      this.getEntityAttribute(Attributes.movementSpeed).setBaseValue(0.275);
   }

   public boolean isAIEnabled() {
      return true;
   }

   @Override
   public DataContainer getData() {
      return this.data;
   }

   protected String getHurtSound() {
      return SHSounds.MOB_IRONMAN_HURT.toString();
   }

   protected String getDeathSound() {
      return SHSounds.MOB_IRONMAN_HURT.toString();
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   public void updateWornSuit() {
      this.wornSuit = HeroTracker.getHeroIter(SHHelper.getEquipment(this), null);
   }

   public void onUpdate() {
      if (this.isEntityAlive()) {
         this.updateWornSuit();
         FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.START);
      }

      super.onUpdate();
      if (this.isEntityAlive()) {
         LivingEntity owner = this.getOwner();
         this.data.onUpdate(this);
         if (this.exitTimer > 0 && --this.exitTimer == 0) {
            Vars.SUIT_OPEN.set(this, false);
         }

         if (!this.worldObj.isRemote) {
            if (this.getActivePotionEffects().size() > 0) {
               this.clearActivePotions();
            }

            if (Vars.SUIT_OPEN.get(this)) {
               if (this.exitTimer == 0 && owner instanceof Player) {
                  double dist = 0.25;
                  AABB aabb = this.boundingBox.expand(dist, dist, dist);
                  Player player = (Player)owner;
                  if (player.isEntityAlive() && FiskMath.containsAABB(aabb, player.boundingBox)) {
                     for (int i = 1; i <= 4; i++) {
                        if (this.getEquipmentInSlot(i) != null) {
                           if (player.getEquipmentInSlot(i) != null && !player.inventory.addItemStackToInventory(player.getEquipmentInSlot(i))) {
                              player.entityDropItem(player.getEquipmentInSlot(i), 0.0F);
                           }

                           player.setCurrentItemOrArmor(i, this.getEquipmentInSlot(i));
                        }
                     }

                     ModifierEntry e;
                     if (this.wornSuit != null && (e = this.wornSuit.hero.getEnabledModifier(this, Modifier.SENTRY_MODE)) != null) {
                        e.dispatchSoundAtEntity(player, SoundTrigger.ENTER);
                     }

                     SHPlayerData.getData(player).updateWornSuit();
                     Vars.SUIT_OPEN_TIMER.set(player, (byte)7).sync();
                     Vars.MASK_OPEN_TIMER.set(player, (byte)0).sync();
                     Vars.MASK_OPEN_TIMER2.set(player, 0.0F).sync();
                     Vars.MASK_OPEN.set(player, false).sync();
                     this.setDead();
                  }
               }

               if (owner != null) {
                  this.newRotationYaw = this.rotationYaw = this.renderYawOffset = this.rotationYawHead = owner.renderYawOffset;
               }
            }

            if (this.getAttackTarget() != null) {
               this.aggroTimer = 30;
            } else if (this.aggroTimer > 0) {
               this.aggroTimer--;
            }

            Vars.AIMING.set(this, this.aggroTimer > 0 && !Vars.SUIT_OPEN.get(this)).sync();
            if (Vars.FLYING.get(this) && this.onGround) {
               Vars.FLYING.set(this, false).sync();
            }
         }

         if (Vars.SUIT_OPEN.get(this) && !this.getNavigator().noPath()) {
            this.getNavigator().setPath(null, 0.0);
         }

         if (owner != null && Vars.FLYING.get(this) && Vars.SUIT_OPEN.get(this)) {
            double d = 1.0
               - Mth.clamp_double(2.0 - this.getDistance(owner.posX, owner.boundingBox.minY, owner.posZ) * 0.75, 0.0, 1.0);
            this.motionY *= d;
         }

         FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.END);
      }
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (source == DamageSource.magic
         || source == DamageSource.starve
         || source == DamageSource.cactus
         || source == DamageSource.drown) {
         return false;
      }

      if (super.attackEntityFrom(source, amount) && SHHelper.canArmorBlock(this, source)) {
         for (int i = 4; i > 0; i--) {
            ItemStack stack = this.getEquipmentInSlot(i);
            if (stack != null) {
               stack.damageItem((int)Math.max(amount / 4.0F, 1.0F), this);
               if (stack.stackSize <= 0) {
                  this.setCurrentItemOrArmor(i, null);
                  this.hurtResistantTime = 0;
                  super.attackEntityFrom(source, Float.MAX_VALUE);
                  break;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   protected void fall(float distance) {
   }

   protected boolean interact(Player player) {
      if (this.isOwner(player)) {
         if (player.isSneaking()) {
            if (!Vars.FLYING.get(this) && this.onGround) {
               this.motionY += 0.7;
            }

            Vars.FLYING.set(this, !Vars.FLYING.get(this)).sync();
            return true;
         }

         int i = Vars.SUIT_OPEN_TIMER.get(this);
         if (i == 0 || i == 5) {
            Vars.SUIT_OPEN.set(this, !Vars.SUIT_OPEN.get(this)).sync();
         }
      }

      return true;
   }

   public String getCommandSenderName() {
      Hero hero;
      return this.hasCustomNameTag() ? this.getCustomNameTag() : ((hero = HeroTracker.get(this)) != null ? hero.getLocalizedName() : super.getCommandSenderName());
   }

   public AABB getCollisionBox(Entity entity) {
      return null;
   }

   public AABB getBoundingBox() {
      if (this.ticksExisted > 10 && Vars.SUIT_OPEN.get(this)) {
         AABB aabb = this.boundingBox.copy().contract(this.width / 5.0F, 0.0, this.width / 5.0F);
         aabb.maxY = aabb.minY;
         return aabb;
      } else {
         return null;
      }
   }

   public void applyEntityCollision(Entity entity) {
      if (this.ticksExisted > 10 && (!Vars.SUIT_OPEN.get(this) || entity != this.getOwner())) {
         super.applyEntityCollision(entity);
      }
   }

   protected void collideWithEntity(Entity entity) {
      if (this.ticksExisted > 10 && (!Vars.SUIT_OPEN.get(this) || entity != this.getOwner())) {
         super.collideWithEntity(entity);
      }
   }

   public boolean canBePushed() {
      return true;
   }

   protected boolean canDespawn() {
      return false;
   }

   public IEntityLivingData onSpawnWithEgg(IEntityLivingData entityData) {
      this.setCanPickUpLoot(false);
      Vars.SUIT_OPEN.set(this, true);
      Vars.SUIT_OPEN_TIMER.set(this, (byte)5);

      for (int i = 0; i <= 4; i++) {
         this.equipmentDropChances[i] = 0.0F;
      }

      return entityData;
   }

   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, "");
   }

   public String func_152113_b() {
      return this.dataWatcher.getWatchableObjectString(16);
   }

   public void setOwner(String owner) {
      this.dataWatcher.updateObject(16, owner);
   }

   public void readEntityFromNBT(CompoundTag nbt) {
      super.readEntityFromNBT(nbt);
      this.data.readFromNBT(nbt.getCompoundTag("Data"));
      String s = "";
      if (nbt.hasKey("OwnerUUID", 8)) {
         s = nbt.getString("OwnerUUID");
      } else {
         s = PreYggdrasilConverter.func_152719_a(nbt.getString("Owner"));
      }

      if (s.length() > 0) {
         this.setOwner(s);
      }
   }

   public void writeEntityToNBT(CompoundTag nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setTag("Data", this.data.writeToNBT(new CompoundTag()));
      if (this.func_152113_b() == null) {
         nbt.setString("OwnerUUID", "");
      } else {
         nbt.setString("OwnerUUID", this.func_152113_b());
      }
   }

   public LivingEntity getOwner() {
      try {
         UUID uuid = UUID.fromString(this.func_152113_b());
         return uuid == null ? null : this.worldObj.getPlayerEntityByUUID(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public boolean isOwner(LivingEntity entity) {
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

   public void attackEntityWithRangedAttack(LivingEntity target, float f) {
      double d0 = target.posX - this.posX;
      double d1 = target.boundingBox.minY + target.height * 0.75F - (this.posY + this.getEyeHeight() - 0.1);
      double d2 = target.posZ - this.posZ;
      double d3 = Mth.sqrt_double(d0 * d0 + d2 * d2);
      if (d3 >= 1.0E-7) {
         float f2 = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
         float f3 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
         this.rotationYaw = f2;
         this.rotationPitch = f3;
      }

      if (!this.worldObj.isRemote) {
         InteractionRepulsor.shoot(this);
      }
   }

   public void readSpawnData(ByteBuf buf) {
      this.exitTimer = buf.readByte();
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeByte(this.exitTimer);
   }
}

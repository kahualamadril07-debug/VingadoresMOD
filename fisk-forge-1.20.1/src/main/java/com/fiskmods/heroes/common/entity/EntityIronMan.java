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
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import com.fiskmods.heroes.common.compat.IEntityAdditionalSpawnData;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.LivingEntity;
import com.fiskmods.heroes.common.compat.IEntityLivingData;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.scores.Team;
import com.fiskmods.heroes.common.compat.PreYggdrasilConverter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

public class EntityIronMan
   extends PathfinderMob
   implements OwnableEntity,
   IDataHolder,
   IHeroTrackedEntity,
   RangedAttackMob,
   INonBreathing,
   IEntityAdditionalSpawnData {
   public final DataContainer data = new DataContainer(DataSyncer.PLAYER);
   private HeroIteration wornSuit;
   private int aggroTimer;
   public int exitTimer;

   public EntityIronMan(Level world) {
      super(world);
      this.getNavigation().setAvoidsWater(true);
      this.tasks.addGoal(1, new FloatGoal(this));
      this.tasks.addGoal(2, new EntityAIIronManAttack(this, 1.0, 30, 40, 30.0F));
      this.tasks.addGoal(3, new MeleeAttackGoal(this, 1.0, true));
      this.tasks.addGoal(4, new EntityAIFollowOwner2(this, 1.0, 8.0F, 2.0F));
      this.targetTasks.addGoal(1, new EntityAIOwnerHurtByTarget2(this));
      this.targetTasks.addGoal(2, new EntityAIOwnerHurtTarget2(this));
      this.targetTasks.addGoal(3, new HurtByTargetGoal(this, false));
      this.targetTasks.addGoal(4, new NearestAttackableTargetGoal(this, Enemy.class, 0, true));
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributes().registerAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(1.0);
      this.getAttributes().registerAttribute(ArmorAttribute.STEP_HEIGHT);
      this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0);
      this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.275);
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
      if (this.isAlive()) {
         this.updateWornSuit();
         FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.START);
      }

      super.onUpdate();
      if (this.isAlive()) {
         LivingEntity owner = this.getOwner();
         this.data.onUpdate(this);
         if (this.exitTimer > 0 && --this.exitTimer == 0) {
            Vars.SUIT_OPEN.set(this, false);
         }

         if (!this.level.isClientSide) {
            if (this.getActivePotionEffects().size() > 0) {
               this.clearActivePotions();
            }

            if (Vars.SUIT_OPEN.get(this)) {
               if (this.exitTimer == 0 && owner instanceof Player) {
                  double dist = 0.25;
                  AABB aabb = this.getBoundingBox().expand(dist, dist, dist);
                  Player player = (Player)owner;
                  if (player.isAlive() && FiskMath.containsAABB(aabb, player.getBoundingBox())) {
                     for (int i = 1; i <= 4; i++) {
                        if (this.getItemBySlot(i) != null) {
                           if (player.getItemBySlot(i) != null && !player.getInventory().addItemStackToInventory(player.getItemBySlot(i))) {
                              player.entityDropItem(player.getItemBySlot(i), 0.0F);
                           }

                           player.setItemSlot(i, this.getItemBySlot(i));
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
                     this.discard();
                  }
               }

               if (owner != null) {
                  this.newRotationYaw = this.yRot = this.renderYawOffset = this.rotationYawHead = owner.renderYawOffset;
               }
            }

            if (this.getTarget() != null) {
               this.aggroTimer = 30;
            } else if (this.aggroTimer > 0) {
               this.aggroTimer--;
            }

            Vars.AIMING.set(this, this.aggroTimer > 0 && !Vars.SUIT_OPEN.get(this)).sync();
            if (Vars.FLYING.get(this) && this.onGround) {
               Vars.FLYING.set(this, false).sync();
            }
         }

         if (Vars.SUIT_OPEN.get(this) && !this.getNavigation().noPath()) {
            this.getNavigation().setPath(null, 0.0);
         }

         if (owner != null && Vars.FLYING.get(this) && Vars.SUIT_OPEN.get(this)) {
            double d = 1.0
               - Mth.clamp(2.0 - this.distanceTo(owner.getX(), owner.getBoundingBox().minY, owner.getZ()) * 0.75, 0.0, 1.0);
            this.getDeltaMovement().y *= d;
         }

         FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.END);
      }
   }

   public boolean hurt(DamageSource source, float amount) {
      if (source == DamageSource.magic
         || source == DamageSource.starve
         || source == DamageSource.cactus
         || source == DamageSource.drown) {
         return false;
      }

      if (super.hurt(source, amount) && SHHelper.canArmorBlock(this, source)) {
         for (int i = 4; i > 0; i--) {
            ItemStack stack = this.getItemBySlot(i);
            if (stack != null) {
               stack.damageItem((int)Math.max(amount / 4.0F, 1.0F), this);
               if (stack.stackSize <= 0) {
                  this.setItemSlot(i, null);
                  this.hurtResistantTime = 0;
                  super.hurt(source, Float.MAX_VALUE);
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
         if (player.isShiftKeyDown()) {
            if (!Vars.FLYING.get(this) && this.onGround) {
               this.getDeltaMovement().y += 0.7;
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
      return this.hasCustomName() ? this.getName() : ((hero = HeroTracker.get(this)) != null ? hero.getLocalizedName() : super.getName().getString());
   }

   public AABB getCollisionBox(Entity entity) {
      return null;
   }

   public AABB getBoundingBox() {
      if (this.tickCount > 10 && Vars.SUIT_OPEN.get(this)) {
         AABB aabb = this.getBoundingBox().copy().contract(this.width / 5.0F, 0.0, this.width / 5.0F);
         aabb.maxY = aabb.minY;
         return aabb;
      } else {
         return null;
      }
   }

   public void applyEntityCollision(Entity entity) {
      if (this.tickCount > 10 && (!Vars.SUIT_OPEN.get(this) || entity != this.getOwner())) {
         super.applyEntityCollision(entity);
      }
   }

   protected void collideWithEntity(Entity entity) {
      if (this.tickCount > 10 && (!Vars.SUIT_OPEN.get(this) || entity != this.getOwner())) {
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

   public void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.addObject(16, "");
   }

   public String func_152113_b() {
      return this.entityData.getWatchableObjectString(16);
   }

   public void setOwner(String owner) {
      this.entityData.updateObject(16, owner);
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.data.readFromNBT(nbt.getCompound("Data"));
      String s = "";
      if (nbt.contains("OwnerUUID", 8)) {
         s = nbt.getString("OwnerUUID");
      } else {
         s = PreYggdrasilConverter.func_152719_a(nbt.getString("Owner"));
      }

      if (s.length() > 0) {
         this.setOwner(s);
      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.put("Data", this.data.save(new CompoundTag()));
      if (this.func_152113_b() == null) {
         nbt.putString("OwnerUUID", "");
      } else {
         nbt.putString("OwnerUUID", this.func_152113_b());
      }
   }

   public LivingEntity getOwner() {
      try {
         UUID uuid = UUID.fromString(this.func_152113_b());
         return uuid == null ? null : this.level.getPlayerByUUID(uuid);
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
      double d0 = target.getX() - this.getX();
      double d1 = target.getBoundingBox().minY + target.height * 0.75F - (this.getY() + this.getEyeHeight() - 0.1);
      double d2 = target.getZ() - this.getZ();
      double d3 = Mth.sqrt(d0 * d0 + d2 * d2);
      if (d3 >= 1.0E-7) {
         float f2 = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
         float f3 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
         this.yRot = f2;
         this.xRot = f3;
      }

      if (!this.level.isClientSide) {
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

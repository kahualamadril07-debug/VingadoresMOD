package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.js.hero.Phase;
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
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.interaction.InteractionRepulsor;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;

// fiel: EntityIronMan original (1.7.10) integral — suit vazia sentry: segue o dono, ataca à distância, abre (SUIT_OPEN) devolvendo a armadura ao dono e some; dano vai para as peças (quebra = morte)
// NOTA (1.21.1): dono via SynchedData (índice 16 do DataWatcher 1.7); spawn data exitTimer adiada à F7 (pacote de spawn); atributos via SHEntityAttributes (ArmorAttribute.STEP_HEIGHT do original era atributo vanilla-side — aqui Attributes.STEP_HEIGHT).
// NOTA (1.21.1): canDespawn=false -> isPersistenceRequired; func_70069_a vazio -> causeFallDamage false; func_70114_g null -> canCollideWith false; func_70046_E (caixa de seleção) e func_82167_n (loop de colisão) sem hook moderno — omitidos (guard em push cobre applyEntityCollision); conversão legada Owner->UUID (PreYggdrasilConverter) omitida.
public class EntityIronMan extends PathfinderMob implements IDataHolder, IHeroTrackedEntity, INonBreathing, RangedAttackMob {
   private static final EntityDataAccessor<String> OWNER = SynchedEntityData.defineId(EntityIronMan.class, EntityDataSerializers.STRING);
   // fiel: índices de armadura 1..4 do 1.7 (botas, calças, peitoral, capacete)
   private static final EquipmentSlot[] ARMOR_SLOTS = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

   public final DataContainer data = new DataContainer(DataSyncer.PLAYER);
   private HeroIteration wornSuit;
   private int aggroTimer;
   public int exitTimer;

   public EntityIronMan(EntityType<? extends PathfinderMob> type, Level level) {
      super(type, level);
      if (this.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation groundNavigation) {
         groundNavigation.setCanFloat(true);
      }
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(1, new FloatGoal(this));
      this.goalSelector.addGoal(2, new EntityAIIronManAttack(this, 1.0, 30, 40, 30.0F));
      this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0, true));
      this.goalSelector.addGoal(4, new EntityAIFollowOwner2(this, 1.0, 8.0F, 2.0F));
      this.targetSelector.addGoal(1, new EntityAIOwnerHurtByTarget2(this));
      this.targetSelector.addGoal(2, new EntityAIOwnerHurtTarget2(this));
      this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
      this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 0, true, false, entity -> entity instanceof Enemy));
   }

   // fiel: func_110147_ax (applyEntityAttributes) original — via evento (SHEntityAttributes)
   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.ATTACK_DAMAGE, 1.0)
         .add(Attributes.MAX_HEALTH, 20.0)
         .add(Attributes.MOVEMENT_SPEED, 0.275)
         .add(Attributes.STEP_HEIGHT, 0.6);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(OWNER, "");
   }

   @Override
   public DataContainer getData() {
      return this.data;
   }

   @Override
   public SoundEvent getAmbientSound() {
      return SHSounds.MOB_IRONMAN_HURT.getEvent();
   }

   @Override
   public SoundEvent getHurtSound(DamageSource source) {
      return SHSounds.MOB_IRONMAN_HURT.getEvent();
   }

   @Override
   public HeroIteration getWornSuit() {
      return this.wornSuit;
   }

   public void updateWornSuit() {
      this.wornSuit = HeroTracker.getHeroIter(SHHelper.getEquipment(this), null);
   }

   // fiel: func_70071_h_ (onLivingUpdate) original — ticks do traje via proxy (START/END)
   @Override
   public void tick() {
      if (this.isAlive()) {
         this.updateWornSuit();
         FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.START);
      }

      super.tick();
      if (this.isAlive()) {
         LivingEntity owner = this.getOwner();
         this.data.onUpdate(this);
         if (this.exitTimer > 0 && --this.exitTimer == 0) {
            Vars.SUIT_OPEN.set(this, false);
         }

         if (!this.level().isClientSide()) {
            if (!this.getActiveEffects().isEmpty()) {
               this.removeAllEffects();
            }

            if (Vars.SUIT_OPEN.get(this)) {
               if (this.exitTimer == 0 && owner instanceof Player player) {
                  AABB aabb = this.getBoundingBox().inflate(0.25, 0.25, 0.25);
                  if (player.isAlive() && FiskMath.containsAABB(aabb, player.getBoundingBox())) {
                     for (EquipmentSlot slot : ARMOR_SLOTS) {
                        ItemStack suitStack = this.getItemBySlot(slot);
                        if (!suitStack.isEmpty()) {
                           ItemStack playerStack = player.getItemBySlot(slot);
                           if (!playerStack.isEmpty() && !player.getInventory().add(playerStack)) {
                              player.drop(playerStack, false);
                           }

                           player.setItemSlot(slot, suitStack);
                        }
                     }

                     ModifierEntry e;
                     if (this.wornSuit != null && (e = this.wornSuit.hero.getEnabledModifier(this, Modifier.SENTRY_MODE)) != null) {
                        e.getDispatcher().dispatchAtEntity(player, SoundTrigger.ENTER, e, false);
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
                  this.setYRot(owner.yHeadRot);
                  this.yBodyRot = owner.yHeadRot;
                  this.yHeadRot = owner.yHeadRot;
                  this.yHeadRotO = owner.yHeadRot;
               }
            }

            if (this.getTarget() != null) {
               this.aggroTimer = 30;
            } else if (this.aggroTimer > 0) {
               this.aggroTimer--;
            }

            Vars.AIMING.set(this, this.aggroTimer > 0 && !Vars.SUIT_OPEN.get(this)).sync();
            if (Vars.FLYING.get(this) && this.onGround()) {
               Vars.FLYING.set(this, false).sync();
            }
         }

         if (Vars.SUIT_OPEN.get(this) && this.getNavigation().getPath() != null) {
            this.getNavigation().stop();
         }

         if (owner != null && Vars.FLYING.get(this) && Vars.SUIT_OPEN.get(this)) {
            double d = 1.0 - Mth.clamp(2.0 - Math.sqrt(this.distanceToSqr(owner.getX(), owner.getBoundingBox().minY, owner.getZ())) * 0.75, 0.0, 1.0);
            Vec3 dm = this.getDeltaMovement();
            this.setDeltaMovement(dm.x, dm.y * d, dm.z);
         }

         FiskHeroes.proxy.tickSuitEntity(this, this.getWornSuit(), Phase.END);
      }
   }

   // fiel: func_70097_a (attackEntityFrom) original — imune a magia/fome/cacto/afogamento; dano nas peças da armadura (quebrar uma mata a sentry)
   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (source.is(DamageTypes.MAGIC) || source.is(DamageTypes.STARVE) || source.is(DamageTypes.CACTUS) || source.is(DamageTypes.DROWN)) {
         return false;
      }

      if (super.hurt(source, amount) && SHHelper.canArmorBlock(this, source)) {
         for (int i = ARMOR_SLOTS.length - 1; i >= 0; i--) {
            ItemStack stack = this.getItemBySlot(ARMOR_SLOTS[i]);
            if (!stack.isEmpty()) {
               stack.hurtAndBreak((int)Math.max(amount / 4.0F, 1.0F), this, ARMOR_SLOTS[i]);
               if (stack.isEmpty()) {
                  this.setItemSlot(ARMOR_SLOTS[i], ItemStack.EMPTY);
                  this.invulnerableTime = 0;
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

   // fiel: func_70069_a (onFall) vazio original — sem dano de queda
   @Override
   public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
      return false;
   }

   // fiel: func_70085_c (interactFirst) original — dono: agachar = voar, usar = abrir/fechar a suit
   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (this.isOwner(player)) {
         if (player.isShiftKeyDown()) {
            if (!Vars.FLYING.get(this) && this.onGround()) {
               Vec3 dm = this.getDeltaMovement();
               this.setDeltaMovement(dm.x, dm.y + 0.7, dm.z);
            }

            Vars.FLYING.set(this, !Vars.FLYING.get(this)).sync();
            return InteractionResult.SUCCESS;
         }

         int i = Vars.SUIT_OPEN_TIMER.get(this);
         if (i == 0 || i == 5) {
            Vars.SUIT_OPEN.set(this, !Vars.SUIT_OPEN.get(this)).sync();
         }
      }

      return InteractionResult.SUCCESS;
   }

   // fiel: func_70005_c_ (getEntityName) original — nome customizado ou nome localizado do traje
   @Override
   public Component getName() {
      if (this.hasCustomName()) {
         return super.getName();
      }

      return this.wornSuit != null ? Component.literal(this.wornSuit.hero.getLocalizedName()) : super.getName();
   }

   // fiel: func_70114_g (getCollisionBoundingBox) null original — sem caixa de colisão p/ os outros
   @Override
   public boolean canCollideWith(Entity entity) {
      return false;
   }

   // fiel: func_70108_f (applyEntityCollision) original — com a suit aberta, o dono não empurra nem é empurrado
   @Override
   public void push(Entity entity) {
      if (this.tickCount > 10 && (!Vars.SUIT_OPEN.get(this) || entity != this.getOwner())) {
         super.push(entity);
      }
   }

   // fiel: func_70104_M (isNonBoss) true original — sem equivalente moderno (barra de boss); canDespawn=false abaixo cobre a persistência
   // fiel: func_70692_ba (canDespawn) false original — nunca some sozinha
   @Override
   public boolean isPersistenceRequired() {
      return true;
   }

   // fiel: func_110161_a (onSpawnWithData) original — nasce aberta, sem pegar loot, sem dropar o equipamento
   @Override
   public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnReason, SpawnGroupData spawnData) {
      this.setCanPickUpLoot(false);
      Vars.SUIT_OPEN.set(this, true);
      Vars.SUIT_OPEN_TIMER.set(this, (byte)5);
      for (EquipmentSlot slot : EquipmentSlot.values()) {
         this.setDropChance(slot, 0.0F);
      }

      return super.finalizeSpawn(level, difficulty, spawnReason, spawnData);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.data.readFromNBT(nbt.getCompound("Data"));
      if (nbt.contains("OwnerUUID", 8)) {
         String owner = nbt.getString("OwnerUUID");
         if (!owner.isEmpty()) {
            this.setOwnerId(owner);
         }
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.put("Data", this.data.writeToNBT(new CompoundTag()));
      nbt.putString("OwnerUUID", this.getOwnerId() == null ? "" : this.getOwnerId());
   }

   public LivingEntity getOwner() {
      try {
         UUID uuid = UUID.fromString(this.getOwnerId());
         return uuid == null ? null : this.level().getPlayerByUUID(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public boolean isOwner(LivingEntity entity) {
      return entity == this.getOwner();
   }

   public String getOwnerId() {
      return this.entityData.get(OWNER);
   }

   public void setOwnerId(String owner) {
      this.entityData.set(OWNER, owner);
   }

   // fiel: func_96124_cp (getTeam) original — time do dono
   @Override
   public PlayerTeam getTeam() {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getTeam() : super.getTeam();
   }

   // fiel: func_142014_c (isOnSameTeam) original — mesmo time do dono
   @Override
   public boolean isAlliedTo(Entity entity) {
      if (entity == this.getOwner()) {
         return true;
      }

      LivingEntity owner = this.getOwner();
      return owner != null ? owner.isAlliedTo(entity) : super.isAlliedTo(entity);
   }

   // fiel: func_82196_d (attackEntityWithRangedAttack) original — mira no alvo e dispara o repulsor
   @Override
   public void performRangedAttack(LivingEntity target, float distance) {
      double d0 = target.getX() - this.getX();
      double d1 = target.getBoundingBox().minY + target.getBbHeight() * 0.75F - (this.getY() + this.getEyeHeight() - 0.1);
      double d2 = target.getZ() - this.getZ();
      double d3 = Math.sqrt(d0 * d0 + d2 * d2);
      if (d3 >= 1.0E-7) {
         float f2 = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
         float f3 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
         this.setYRot(f2);
         this.setXRot(f3);
      }

      if (!this.level().isClientSide()) {
         InteractionRepulsor.shoot(this);
      }
   }
}

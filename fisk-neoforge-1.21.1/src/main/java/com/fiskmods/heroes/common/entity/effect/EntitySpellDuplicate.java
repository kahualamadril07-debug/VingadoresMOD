package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.Vec3Container;
import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.data.var.DataContainer;
import com.fiskmods.heroes.common.data.var.DataHolderProxy;
import com.fiskmods.heroes.common.data.var.DataSyncer;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.entity.IHeroTrackedEntity;
import com.fiskmods.heroes.common.entity.INonBreathing;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.entity.projectile.INonSolid;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHReflection;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;

// fiel: EntitySpellDuplicate original (1.7.10) integral — duplicata mágica espelhada no dono: a cada tick copia rotação, pose e equipamento do dono, girando em torno do alvo (spread por getMirroredRotation); morre no primeiro dano válido ou se o alvo sai de alcance
// NOTA (1.21.1): dono via SynchedData (DW 16/17 originais); spawn-data do alvo adiada à F7 (pacote de spawn); atributos via SHEntityAttributes; tamanho via SHReflection.setSize no ctor do dono.
// NOTA (1.21.1): omitidos sem equivalente moderno — entityCollisionReduction (push guardado por isOwner), newPosRotationIncrements, caixas de colisão delegadas ao dono (AABB moderna derivada da posição), getInventory, getItemIcon, getAIMoveSpeed, getAlwaysRenderNameTagForRender, isPushedByWater, portais 80/10, isAIEnabled, conversão legada Owner para UUID e o loop func_82167_n (push cobre).
public class EntitySpellDuplicate extends LivingEntity implements IDataHolder, DataHolderProxy.Interface, IHeroTrackedEntity, INonSolid, INonBreathing {
   private static final EntityDataAccessor<String> OWNER = SynchedEntityData.defineId(EntitySpellDuplicate.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Float> ROTATION_OFFSET = SynchedEntityData.defineId(EntitySpellDuplicate.class, EntityDataSerializers.FLOAT);

   public final DataContainer data = new DataHolderProxy(DataSyncer.NONE, this);
   private float spreadTimer;
   private float prevSpreadTimer;
   private Vec3Container rotationCenter;
   private LivingEntity ownerEntity;
   private LivingEntity target;

   public EntitySpellDuplicate(EntityType<? extends LivingEntity> type, Level level) {
      super(type, level);
   }

   public EntitySpellDuplicate(LivingEntity owner, LivingEntity target, float offset) {
      this(SHEntities.SPELL_DUPLICATE.get(), owner.level());
      this.setOwner(owner.getUUID().toString());
      this.setTarget(target);
      SHReflection.setSize(this, owner.getBbWidth(), owner.getBbHeight());
      this.absMoveTo(owner.getX(), owner.getY(), owner.getZ(), owner.getYRot(), owner.getXRot());
      this.setRotationOffset(offset);
   }

   // fiel: func_110147_ax (applyEntityAttributes) original — via evento (SHEntityAttributes)
   public static AttributeSupplier.Builder createAttributes() {
      return Monster.createMonsterAttributes()
         .add(Attributes.ATTACK_DAMAGE, 1.0)
         .add(Attributes.MAX_HEALTH, 20.0);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(OWNER, "");
      builder.define(ROTATION_OFFSET, 0.0F);
   }

   @Override
   public DataContainer getData() {
      return this.data;
   }

   // fiel: DataHolderProxy.Interface original — get delega ao dono; set é no-op
   @Override
   public <T> void set(DataVar<T> data, T value) {
   }

   @Override
   public <T> T get(DataVar<T> data) {
      LivingEntity owner = this.getOwner();
      return owner != null ? data.get(owner) : data.getDefault();
   }

   @Override
   public SoundEvent getSwimSound() {
      return SoundEvents.PLAYER_SWIM;
   }

   @Override
   public SoundEvent getSwimSplashSound() {
      return SoundEvents.PLAYER_SPLASH;
   }

   @Override
   public SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.PLAYER_HURT;
   }

   @Override
   public SoundEvent getDeathSound() {
      // fiel: "game.player.die" original — 1.21.1 sem constante dedicada (via registro)
      return net.minecraft.core.registries.BuiltInRegistries.SOUND_EVENT.get(
         net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "entity.player.die")
      );
   }

   // fiel: func_70071_h_ (onLivingUpdate) original — espelha o dono girando em torno do alvo
   @Override
   public void tick() {
      super.tick();
      float rotation = Math.abs(this.getRotationOffset());
      this.prevSpreadTimer = this.spreadTimer;
      if (this.spreadTimer < rotation) {
         this.spreadTimer += 10.0F;
      }

      LivingEntity owner = this.getOwner();
      this.resetFallDistance();
      if (owner != null && this.rotationCenter != null) {
         float offset = this.getMirroredRotation(1.0F);
         float rot = (float)Math.toRadians(offset);
         float f1 = Mth.sin(rot);
         float f2 = Mth.cos(rot);
         double cx = this.rotationCenter.getX();
         double cz = this.rotationCenter.getZ();
         double d0 = (owner.getX() - cx) * f1 + (owner.getZ() - cz) * f2 + cx;
         double d2 = (owner.getZ() - cz) * f1 - (owner.getX() - cx) * f2 + cz;
         this.setXRot(owner.getXRot());
         this.setYRot(owner.getYRot() - offset);
         this.yHeadRot = owner.yHeadRot - offset;
         this.yBodyRot = owner.yBodyRot;
         this.swinging = owner.swinging;
         this.swingTime = SHReflection.getSwingProgressInt(owner);
         this.setShiftKeyDown(owner.isShiftKeyDown());
         this.setSprinting(owner.isSprinting());
         this.setPos(d0, owner.getBoundingBox().minY, d2);
         if (this.target == null) {
            this.discard();
         } else if (this.target.isRemoved() || owner.isRemoved() || this.distanceTo(this.target) > 32.0F || !Modifier.SPELLCASTING.test(owner)) {
            this.setHealth(0.0F);
         }
      }

      this.spreadTimer = Mth.clamp(this.spreadTimer, 0.0F, rotation);
      if (this.getHealth() <= 0.0F && ++this.deathTime == 4) {
         this.discard();
      }
   }

   // fiel: func_70097_a (attackEntityFrom) original — imune a fome/afogamento/parede/lava/cacto/fogo/queda; qualquer outro dano mata
   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!source.is(DamageTypes.STARVE)
         && !source.is(DamageTypes.DROWN)
         && !source.is(DamageTypes.IN_WALL)
         && !source.is(DamageTypes.LAVA)
         && !source.is(DamageTypes.CACTUS)
         && !source.is(DamageTypes.IN_FIRE)
         && !source.is(DamageTypes.FALL)
         && super.hurt(source, amount)) {
         this.setHealth(0.0F);
         return true;
      }

      return false;
   }

   // fiel: func_70005_c_ (getEntityName) original — nome do dono
   @Override
   public Component getName() {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getName() : super.getName();
   }

   // fiel: func_70108_f (applyEntityCollision) original — o dono não empurra a duplicata
   @Override
   public void push(Entity entity) {
      if (!this.isOwner(entity)) {
         super.push(entity);
      }
   }

   // fiel: func_70037_a (readEntityFromNBT) original — carrega e remove (sem alvo persistido)
   @Override
   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.setRotationOffset(nbt.getFloat("RotationOffset"));
      if (nbt.contains("OwnerUUID", 8)) {
         String owner = nbt.getString("OwnerUUID");
         if (!owner.isEmpty()) {
            this.setOwner(owner);
         }
      }

      this.setTarget(null);
      this.discard();
   }

   // fiel: func_70014_b (writeEntityToNBT) original
   @Override
   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putFloat("RotationOffset", this.getRotationOffset());
      nbt.putString("OwnerUUID", this.getOwnerId() == null ? "" : this.getOwnerId());
   }

   public LivingEntity getOwner() {
      if (this.ownerEntity != null) {
         return this.ownerEntity;
      }

      try {
         UUID uuid = UUID.fromString(this.getOwnerId());
         return this.ownerEntity = this.level().getPlayerByUUID(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public boolean isOwner(Entity entity) {
      return entity == this.getOwner();
   }

   public String getOwnerId() {
      return this.entityData.get(OWNER);
   }

   public void setOwner(String owner) {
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

   // fiel: func_71124_b (getEquipmentInSlot) original — equipamento do dono (slots modernos)
   @Override
   public ItemStack getItemBySlot(EquipmentSlot slot) {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getItemBySlot(slot) : ItemStack.EMPTY;
   }

   // fiel: func_70062_b (setInventorySlotContents) original — vazio (a duplicata não segura itens)
   @Override
   public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
   }

   @Override
   public Iterable<ItemStack> getArmorSlots() {
      return List.of(
         this.getItemBySlot(EquipmentSlot.FEET),
         this.getItemBySlot(EquipmentSlot.LEGS),
         this.getItemBySlot(EquipmentSlot.CHEST),
         this.getItemBySlot(EquipmentSlot.HEAD)
      );
   }

   // fiel: func_98034_c (isInvisibleToPlayer) original
   @Override
   public boolean isInvisibleTo(Player player) {
      LivingEntity owner = this.getOwner();
      return owner != player && (owner != null ? owner.isInvisibleTo(player) : super.isInvisibleTo(player));
   }

   // fiel: func_82150_aj (isInvisible) original — visibilidade do dono
   @Override
   public boolean isInvisible() {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.isInvisible() : super.isInvisible();
   }

   // abstrato exigido pelo LivingEntity 1.21.1 — braço principal do dono
   @Override
   public HumanoidArm getMainArm() {
      LivingEntity owner = this.getOwner();
      return owner != null ? owner.getMainArm() : HumanoidArm.RIGHT;
   }

   @Override
   public HeroIteration getWornSuit() {
      LivingEntity owner = this.getOwner();
      return owner != null ? HeroTracker.iter(owner) : null;
   }

   public float getRotationOffset() {
      return this.entityData.get(ROTATION_OFFSET);
   }

   public void setRotationOffset(float offset) {
      this.entityData.set(ROTATION_OFFSET, Mth.wrapDegrees(offset));
   }

   // fiel: getMirroredRotation original (curva sobre spreadTimer interpolado)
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
}

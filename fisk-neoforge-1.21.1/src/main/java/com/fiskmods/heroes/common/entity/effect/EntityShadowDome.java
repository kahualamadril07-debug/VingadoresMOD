package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.data.world.ShadowDome;
import com.fiskmods.heroes.common.event.ClientEventHandler;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.level.Level;

// fiel: EntityShadowDome original (1.7.10) integral — cupula de sombra do ModifierShadowDome:
// castTimer sobe/dissolve a 0.5/raio por tick, servidor dissolve ao expirar o caster/duracao,
// cliente alimenta o ShadowDome de luz via ClientEventHandler; NBT CastTimer/Dissolving/
// OwnerUUID/ModifierEntry como no original.
// NOTA (1.21.1): DW2 castTimer (float), DW3 byte dissolving, DW4 string casterUUID e DW TEXTURE
// (textura do renderer, default fiel a shadow_dome.png); o IEntityAdditionalSpawnData 1.7
// (casterId/entry/radius/duration) vira DWs RADIUS/DURATION sincronizados (o renderer le o raio
// no cliente) — modifierEntry segue so no servidor via NBT; setDead (func_70106_y) vira
// remove(RemovalReason) com o mesmo cleanup (LIGHTSOUT_ID -1 / removeShadow); o dispatch do som
// DISSOLVE entra via modifierEntry no setDissolving (molde do original); brightness com
// preserveLightValues (ASMHooksClient) e o eyeHeight 0 @SideOnly adiados ao lote render/ASM
// (sem equivalente limpo — o renderer usa o ShadowDome de luz); func_70039_c (so salva com caster
// jogador) sem equivalente moderno limpo, omitido.
public class EntityShadowDome extends Entity {
   private static final EntityDataAccessor<Float> CAST_TIMER = SynchedEntityData.defineId(EntityShadowDome.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Byte> DISSOLVING = SynchedEntityData.defineId(EntityShadowDome.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<String> CASTER_UUID = SynchedEntityData.defineId(EntityShadowDome.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(EntityShadowDome.class, EntityDataSerializers.STRING);
   private static final EntityDataAccessor<Float> RADIUS = SynchedEntityData.defineId(EntityShadowDome.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(EntityShadowDome.class, EntityDataSerializers.INT);

   private LivingEntity casterEntity;
   public ModifierEntry modifierEntry;
   private ShadowDome dome;
   private float prevCastTimer;

   public EntityShadowDome(EntityType<?> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   public EntityShadowDome(Level level, EntityType<?> type, LivingEntity entity, ModifierEntry entry) {
      this(type, level);
      this.setCaster(entity.getUUID().toString());
      this.modifierEntry = entry;
      this.entityData.set(RADIUS, entry.get(PowerProperty.RADIUS));
      this.entityData.set(DURATION, entry.get(PowerProperty.DURATION));
      this.moveTo(entity.getX(), entity.getBoundingBox().minY, entity.getZ(), entity.getYRot(), entity.getXRot());
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(CAST_TIMER, 0.0F);
      builder.define(DISSOLVING, (byte)0);
      builder.define(CASTER_UUID, "");
      builder.define(TEXTURE, shadowDomeTexture().toString());
      builder.define(RADIUS, 0.0F);
      builder.define(DURATION, 0);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
      this.setCastTimer(tag.getFloat("CastTimer"));
      this.setDissolving(tag.getBoolean("Dissolving"));
      if (tag.contains("OwnerUUID", CompoundTag.TAG_STRING) && tag.getString("OwnerUUID").length() > 0) {
         this.setCaster(tag.getString("OwnerUUID"));
      }

      if (tag.contains("ModifierEntry", CompoundTag.TAG_COMPOUND)) {
         this.modifierEntry = ModifierEntry.readFromNBT(tag.getCompound("ModifierEntry"));
         if (this.modifierEntry != null) {
            this.entityData.set(RADIUS, this.modifierEntry.get(PowerProperty.RADIUS));
            this.entityData.set(DURATION, this.modifierEntry.get(PowerProperty.DURATION));
         }
      }
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putFloat("CastTimer", this.getCastTimer());
      tag.putBoolean("Dissolving", this.isDissolving());
      if (this.getCasterUUID() != null) {
         tag.putString("OwnerUUID", this.getCasterUUID());
      }

      if (this.modifierEntry != null) {
         tag.put("ModifierEntry", this.modifierEntry.writeToNBT(new CompoundTag()));
      }
   }

   public String getCasterUUID() {
      return this.entityData.get(CASTER_UUID);
   }

   public void setCaster(String owner) {
      this.entityData.set(CASTER_UUID, owner);
   }

   public LivingEntity getCaster() {
      if (this.casterEntity != null) {
         return this.casterEntity;
      }

      try {
         UUID uuid = UUID.fromString(this.getCasterUUID());
         if (uuid == null) {
            return null;
         }
         if (this.level() instanceof ServerLevel serverLevel) {
            Entity found = serverLevel.getEntity(uuid);
            return this.casterEntity = found instanceof LivingEntity living ? living : null;
         }
         return this.casterEntity = this.level().players().stream().filter(p -> uuid.equals(p.getUUID())).findFirst().orElse(null);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public void setCastTimer(float f) {
      this.entityData.set(CAST_TIMER, f);
   }

   public float getCastTimer() {
      return this.entityData.get(CAST_TIMER);
   }

   public void setDissolving(boolean dissolving) {
      boolean flag1 = dissolving && !this.isDissolving();
      this.entityData.set(DISSOLVING, (byte)(dissolving ? 1 : 0));
      if (flag1 && !this.level().isClientSide() && this.modifierEntry != null) {
         this.modifierEntry.dispatchSoundAtEntity(this, SoundTrigger.DISSOLVE);
      }
   }

   public boolean isDissolving() {
      return this.entityData.get(DISSOLVING) > 0;
   }

   public float getCastTimer(float partialTicks) {
      return com.fiskmods.heroes.util.FiskMath.lerp(this.prevCastTimer, this.getCastTimer(), partialTicks);
   }

   public float getRadius() {
      return this.entityData.get(RADIUS);
   }

   public int getDuration() {
      return this.entityData.get(DURATION);
   }

   // fiel: func_70071_h_ (onUpdate) — castTimer sobe/dissolve e o dome de luz do cliente acompanha
   @Override
   public void tick() {
      super.tick();
      this.prevCastTimer = this.getCastTimer();
      if (this.isDissolving()) {
         if (this.prevCastTimer == 0.0F) {
            this.remove(RemovalReason.KILLED);
            return;
         }

         if (this.prevCastTimer > 0.0F) {
            float f = 0.5F / this.getRadius();
            this.setCastTimer(Math.max(this.prevCastTimer - f, 0.0F));
         }
      } else if (this.prevCastTimer < 1.0F) {
         float f = 0.5F / this.getRadius();
         this.setCastTimer(Math.min(this.prevCastTimer + f, 1.0F));
      }

      if (!this.level().isClientSide()) {
         LivingEntity caster = this.getCaster();
         if (this.tickCount > this.getDuration() || caster == null || !caster.isAlive() || !Modifier.SHADOWDOME.test(caster)) {
            this.setDissolving(true);
         }
      } else if (this.getRadius() > 0.0F) {
         if (this.dome == null) {
            this.dome = new ShadowDome(this.getX(), this.getY(), this.getZ(), 0.0F, 0.0F);
         }

         float f = Math.min(this.getCastTimer() * 2.0F, 1.0F);
         float f1 = f * (this.getRadius() + 1.0F);
         if (this.dome.radius != f1 || this.dome.lightLevel != f) {
            ClientEventHandler.INSTANCE.removeShadow(this.level(), this.dome);
         }

         this.dome.radius = f1;
         this.dome.lightLevel = f;
         ClientEventHandler.INSTANCE.addShadow(this.level(), this.dome);
      }
   }

   // fiel: func_70106_y (setDead) — cleanup ao sair (servidor: LIGHTSOUT_ID -1; cliente: dome)
   @Override
   public void remove(RemovalReason reason) {
      super.remove(reason);
      if (!this.level().isClientSide()) {
         if (this.getCaster() != null) {
            Vars.LIGHTSOUT_ID.set(this.getCaster(), -1).sync();
         }
      } else if (this.dome != null) {
         ClientEventHandler.INSTANCE.removeShadow(this.level(), this.dome);
      }
   }

   // fiel: func_70027_ad (canBeCollidedWith) = false; func_70112_a @SideOnly(CLIENT) (render sempre)
   @Override
   public boolean canBeCollidedWith() {
      return false;
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double distance) {
      return true;
   }

   public ResourceLocation getTexture() {
      return ResourceLocation.parse(this.entityData.get(TEXTURE));
   }

   public void setTexture(ResourceLocation texture) {
      this.entityData.set(TEXTURE, texture.toString());
   }

   private static ResourceLocation shadowDomeTexture() {
      return ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/entity/shadow_dome.png");
   }
}

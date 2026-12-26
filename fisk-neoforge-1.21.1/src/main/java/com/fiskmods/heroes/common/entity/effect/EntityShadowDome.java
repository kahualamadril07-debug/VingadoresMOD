package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntityShadowDome (1.7.10): cupula de sombra (256 linhas
 * originais; tick completo no lote entity).
 * NOTA (1.21.1/lote entity): DW2 castTimer (float), DW3 byte dissolving,
 * DW4 string casterUUID e DW TEXTURE (textura do renderer, default fiel a
 * shadow_dome.png); o dispatch do som DISSOLVE e o brightness com
 * preserveLightValues entram no lote power/ASMHooksClient real.
 */
public class EntityShadowDome extends Entity {
   private static final EntityDataAccessor<Float> CAST_TIMER = SynchedEntityData.defineId(EntityShadowDome.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Byte> DISSOLVING = SynchedEntityData.defineId(EntityShadowDome.class, EntityDataSerializers.BYTE);
   private static final EntityDataAccessor<String> CASTER_UUID = SynchedEntityData.defineId(EntityShadowDome.class, EntityDataSerializers.STRING);
   public static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(EntityShadowDome.class, EntityDataSerializers.STRING);

   private LivingEntity casterEntity;
   public ModifierEntry modifierEntry;
   private float prevCastTimer;
   private float radius;
   private int duration;

   public EntityShadowDome(EntityType<?> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   public EntityShadowDome(Level level, EntityType<?> type, LivingEntity entity, ModifierEntry entry) {
      this(type, level);
      this.setCaster(entity.getUUID().toString());
      this.modifierEntry = entry;
      this.radius = entry.get(PowerProperty.RADIUS);
      this.duration = entry.get(PowerProperty.DURATION);
      this.moveTo(entity.getX(), entity.getBoundingBox().minY, entity.getZ(), entity.getYRot(), entity.getXRot());
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(CAST_TIMER, 0.0F);
      builder.define(DISSOLVING, (byte)0);
      builder.define(CASTER_UUID, "");
      builder.define(TEXTURE, shadowDomeTexture().toString());
   }

   @Override
   protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
   }

   @Override
   protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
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

   public float getCastTimer(float partialTicks) {
      return com.fiskmods.heroes.util.FiskMath.lerp(this.prevCastTimer, this.getCastTimer(), partialTicks);
   }

   public void setDissolving(boolean dissolving) {
      boolean flag1 = dissolving && !this.isDissolving();
      this.entityData.set(DISSOLVING, (byte)(dissolving ? 1 : 0));
      // NOTA: dispatch do som SoundTrigger.DISSOLVE (lote power) quando flag1
   }

   public boolean isDissolving() {
      return this.entityData.get(DISSOLVING) > 0;
   }

   public float getRadius() {
      return this.radius;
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

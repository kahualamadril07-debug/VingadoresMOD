package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.asm.ASMHooksClient;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.data.world.ShadowDome;
import com.fiskmods.heroes.common.event.ClientEventHandler;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.common.compat.IEntityAdditionalSpawnData;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.common.compat.EnumSkyBlock;
import net.minecraft.world.level.Level;

public class EntityShadowDome extends Entity implements IEntityAdditionalSpawnData {
   private LivingEntity casterEntity;
   public ModifierEntry modifierEntry;
   private ShadowDome dome;
   private float prevCastTimer;
   private float radius;
   private int duration;

   public EntityShadowDome(Level world) {
      super(world);
      this.noClip = true;
      this.renderDistanceWeight = 64.0;
      this.ignoreFrustumCheck = true;
      this.preventEntitySpawning = false;
      this.refreshDimensions(1.0F, 1.0F);
   }

   public EntityShadowDome(Level world, LivingEntity entity, ModifierEntry entry) {
      this(world);
      this.setCaster(entity.getUUID().toString());
      this.modifierEntry = entry;
      this.radius = entry.get(PowerProperty.RADIUS);
      this.duration = entry.get(PowerProperty.DURATION);
      this.moveTo(entity.getX(), entity.getBoundingBox().minY, entity.getZ(), entity.yRot, entity.xRot);
   }

   @SideOnly(Side.CLIENT)
   public float getShadowSize() {
      return 0.0F;
   }

   public boolean isBurning() {
      return false;
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distSq) {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(float partialTicks) {
      int x = Mth.floor(this.getX());
      int z = Mth.floor(this.getZ());
      if (this.level.hasChunkAt(x, 0, z)) {
         ASMHooksClient.preserveLightValues = true;
         int y = Mth.floor(this.getBoundingBox().minY);
         int i = this.level.getSkyBlockTypeBrightness(EnumSkyBlock.Sky, x, y, z);
         ASMHooksClient.preserveLightValues = false;
         return Mth.ceil(FiskMath.lerp(i, Math.min(i, 2), Math.min(this.getCastTimer(partialTicks) * 2.0F, 1.0F))) << 20;
      } else {
         return 0;
      }
   }

   public float getBrightness(float partialTicks) {
      float f = super.getBrightness(partialTicks);
      return FiskMath.lerp(f, Math.min(f, 0.133F), Math.min(this.getCastTimer(partialTicks) * 2.0F, 1.0F));
   }

   protected void defineSynchedData() {
      this.entityData.addObject(2, 0.0F);
      this.entityData.addObject(3, (byte)0);
      this.entityData.addObject(4, "");
   }

   public String getCasterUUID() {
      return this.entityData.getWatchableObjectString(4);
   }

   public void setCaster(String owner) {
      this.entityData.updateObject(4, owner);
   }

   public LivingEntity getCaster() {
      if (this.casterEntity != null) {
         return this.casterEntity;
      }

      try {
         UUID uuid = UUID.fromString(this.getCasterUUID());
         return this.casterEntity = uuid == null ? null : this.level.getPlayerByUUID(uuid);
      } catch (IllegalArgumentException e) {
         return null;
      }
   }

   public void setCastTimer(float f) {
      this.entityData.updateObject(2, f);
   }

   public float getCastTimer() {
      return this.entityData.getWatchableObjectFloat(2);
   }

   public void setDissolving(boolean flag) {
      boolean flag1 = flag && !this.isDissolving();
      this.entityData.updateObject(3, (byte)(flag ? 1 : 0));
      if (flag1 && !this.level.isClientSide && this.modifierEntry != null) {
         this.modifierEntry.dispatchSoundAtEntity(this, SoundTrigger.DISSOLVE);
      }
   }

   public boolean isDissolving() {
      return this.entityData.getWatchableObjectByte(3) > 0;
   }

   public float getCastTimer(float partialTicks) {
      return FiskMath.lerp(this.prevCastTimer, this.getCastTimer(), partialTicks);
   }

   public float getRadius() {
      return this.radius;
   }

   public int getDuration() {
      return this.duration;
   }

   public void onUpdate() {
      super.onUpdate();
      this.prevCastTimer = this.getCastTimer();
      if (this.isDissolving()) {
         if (this.prevCastTimer == 0.0F) {
            this.discard();
            return;
         }

         if (this.prevCastTimer > 0.0F) {
            float f = 0.5F / this.radius;
            this.setCastTimer(Math.max(this.prevCastTimer - f, 0.0F));
         }
      } else if (this.prevCastTimer < 1.0F) {
         float f = 0.5F / this.radius;
         this.setCastTimer(Math.min(this.prevCastTimer + f, 1.0F));
      }

      if (!this.level.isClientSide) {
         LivingEntity caster = this.getCaster();
         if (this.tickCount > this.duration || caster == null || !caster.isAlive() || !Modifier.SHADOWDOME.test(caster)) {
            this.setDissolving(true);
         }
      } else if (this.radius > 0.0F) {
         if (this.dome == null) {
            this.dome = new ShadowDome(this.getX(), this.getY(), this.getZ(), 0.0F, 0.0F);
         }

         float f = Math.min(this.getCastTimer() * 2.0F, 1.0F);
         float f1 = f * (this.radius + 1.0F);
         if (this.dome.radius != f1 || this.dome.lightLevel != f) {
            ClientEventHandler.INSTANCE.removeShadow(this.level, this.dome);
         }

         this.dome.radius = f1;
         this.dome.lightLevel = f;
         ClientEventHandler.INSTANCE.addShadow(this.level, this.dome);
      }
   }

   public void discard() {
      super.discard();
      if (!this.level.isClientSide) {
         if (this.getCaster() != null) {
            Vars.LIGHTSOUT_ID.set(this.getCaster(), -1).sync();
         }
      } else if (this.dome != null) {
         ClientEventHandler.INSTANCE.removeShadow(this.level, this.dome);
      }
   }

   public boolean writeToNBTOptional(CompoundTag nbt) {
      return this.getCaster() instanceof Player && super.writeToNBTOptional(nbt);
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
      this.setCastTimer(nbt.getFloat("CastTimer"));
      this.setDissolving(nbt.getBoolean("Dissolving"));
      if (nbt.contains("OwnerUUID", 8)) {
         String s = nbt.getString("OwnerUUID");
         if (s.length() > 0) {
            this.setCaster(s);
         }
      }

      if (nbt.contains("ModifierEntry", 10)) {
         this.modifierEntry = ModifierEntry.readFromNBT(nbt.getCompound("ModifierEntry"));
         if (this.modifierEntry != null) {
            this.radius = this.modifierEntry.get(PowerProperty.RADIUS);
            this.duration = this.modifierEntry.get(PowerProperty.DURATION);
         }
      }
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
      nbt.putFloat("CastTimer", this.getCastTimer());
      nbt.putBoolean("Dissolving", this.isDissolving());
      if (this.getCasterUUID() != null) {
         nbt.putString("OwnerUUID", this.getCasterUUID());
      }

      if (this.modifierEntry != null) {
         nbt.put("ModifierEntry", this.modifierEntry.save(new CompoundTag()));
      }
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.casterEntity != null ? this.casterEntity.getId() : -1);
      if (this.modifierEntry != null) {
         buf.writeBoolean(true);
         this.modifierEntry.toBytes(buf);
      } else {
         buf.writeBoolean(false);
      }

      buf.writeFloat(this.radius);
      buf.writeInt(this.duration);
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.level.getEntityByID(buf.readInt());
      if (entity instanceof LivingEntity) {
         this.casterEntity = (LivingEntity)entity;
      }

      if (buf.readBoolean()) {
         this.modifierEntry = ModifierEntry.fromBytes(buf);
      }

      this.radius = buf.readFloat();
      this.duration = buf.readInt();
   }
}

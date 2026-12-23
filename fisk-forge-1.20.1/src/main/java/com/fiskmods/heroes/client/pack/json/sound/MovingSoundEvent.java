package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.heroes.client.sound.IDistantSound;
import com.fiskmods.heroes.client.sound.ISoundManagerSH;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.MovingSound;
import net.minecraft.client.resources.sounds.SoundInstance.Attenuation;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

@SideOnly(Side.CLIENT)
public class MovingSoundEvent extends MovingSound implements IDistantSound {
   public final Entity theEntity;
   public final JsonSound event;
   public final float soundRange;
   public final boolean isBeam;
   public final boolean isStatic;
   private final Object context;
   public int ticks;
   public int fade;
   private float volumeF = 1.0F;
   private float pitchF = 1.0F;
   private float soundRangeF = 1.0F;
   private String soundUUID;

   public MovingSoundEvent(Entity entity, JsonSound sound, Object context, float range, boolean isStatic, boolean beam) {
      super(new ResourceLocation(sound.sound));
      this.theEntity = entity;
      this.event = sound;
      this.repeat = sound.loop;
      this.volume = 1.0F;
      this.pitch = -1.0F;
      this.soundRange = range;
      this.isBeam = beam;
      this.context = context;
      this.isStatic = isStatic;
      if (Float.isInfinite(range)) {
         this.attenuationType = AttenuationType.NONE;
      }
   }

   public MovingSoundEvent(double x, double y, double z, JsonSound sound, Object context, float range) {
      this(null, sound, context, range, true, false);
      this.xPosF = (float)x;
      this.yPosF = (float)y;
      this.zPosF = (float)z;
   }

   @Override
   public float getSoundRange() {
      return this.soundRange;
   }

   public void setVolume(float volume) {
      this.volumeF = volume;
   }

   public void setPitch(float pitch) {
      this.pitchF = pitch;
   }

   public void setRange(float range) {
      if (!Float.isInfinite(this.soundRange)) {
         this.soundRangeF = range;
      }
   }

   public float getRange() {
      return this.soundRangeF;
   }

   public float getFadeProgress() {
      return this.fade > 0
         ? (this.fade + 1 - ClientRenderHandler.renderTick) / this.event.fadeOut.intValue()
         : (this.ticks < this.event.fadeIn ? (this.ticks - 1 + ClientRenderHandler.renderTick) / this.event.fadeIn.intValue() : 1.0F);
   }

   public void setUUID(String uuid) {
      this.soundUUID = uuid;
   }

   private boolean isAlive() {
      return this.isStatic || this.theEntity == null || !this.theEntity.isDead;
   }

   private boolean skipEntityChecks() {
      return this.context != null && this.isStatic ? false : this.theEntity == null || this.theEntity.isDead && this.isStatic;
   }

   public Object getContext() {
      return this.context;
   }

   public void update() {
      if (!this.donePlaying && (!this.isAlive() || HeroPackLoader.loaded().get(this::checkIsDonePlaying).orElse(true))) {
         this.donePlaying = true;
      }
   }

   private boolean checkIsDonePlaying() {
      this.ticks++;
      float prevRange = this.soundRangeF;
      boolean flag = (this.event.override == null || this.skipEntityChecks() || this.event.override.continuePlaying(this.theEntity, this))
         && this.fade == 0
         && (this.ticks <= 1 || this.skipEntityChecks() || this.event.condition.shouldContinue(this.theEntity, this.context));
      if (!flag) {
         if (this.event.fadeOut == 0) {
            return true;
         }

         if (this.fade == 0) {
            this.fade = this.event.fadeOut;
         }
      }

      if (this.fade > 0 && --this.fade == 0) {
         return true;
      }

      if (this.event.override == null && !this.skipEntityChecks()) {
         this.volumeF = this.event.volume.get(this.theEntity, this.context, 1.0F);
         if (this.repeat || this.pitch < 0.0F) {
            this.pitchF = this.event.pitch.get(this.theEntity, this.context, 1.0F);
         }
      }

      this.volume = this.volumeF * this.getFadeProgress();
      this.pitch = this.pitchF * TickrateHandler.clientTickrate / 20.0F;
      if (this.theEntity != null && !this.skipEntityChecks()) {
         this.updatePosFromEntity();
      }

      if (prevRange != this.soundRangeF) {
         ISoundManagerSH.get().getSoundSystemSH().setDistOrRoll(this.soundUUID, this.soundRangeF * this.soundRange);
      }

      return false;
   }

   private void updatePosFromEntity() {
      if (this.theEntity != Minecraft.getMinecraft().thePlayer) {
         if (this.event.scale && !Float.isInfinite(this.soundRange)) {
            float scale = Vars.SCALE.get(this.theEntity);
            this.soundRangeF = scale < 1.0F ? (float)Math.pow(scale, 0.6666666666666666) : scale;
         }

         if (this.isBeam) {
            Vec3 look = this.theEntity.getLookVec();
            if (look != null) {
               Vec3 src = Vectors.getPosition(this.theEntity, 1.0F);
               Vec3 dst = Vectors.add(src, Vectors.multiply(look, Vars.HEAT_VISION_LENGTH.get(this.theEntity)));
               Vec3 v = Vectors.nearestPointOnLine(src, dst, Minecraft.getMinecraft().thePlayer.getPosition(1.0F));
               this.xPosF = (float)v.xCoord;
               this.yPosF = (float)v.yCoord;
               this.zPosF = (float)v.zCoord;
               return;
            }
         }
      }

      this.xPosF = (float)this.theEntity.posX;
      this.yPosF = (float)this.theEntity.posY;
      this.zPosF = (float)this.theEntity.posZ;
   }
}

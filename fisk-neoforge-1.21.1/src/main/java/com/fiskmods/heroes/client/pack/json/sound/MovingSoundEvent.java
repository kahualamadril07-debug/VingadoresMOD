package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.heroes.client.sound.IDistantSound;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

// fiel: MovingSoundEvent original (1.7.10) integral — instancia de som de pack tickada por frame: fade in/out, volume/pitch por FloatData, escala por Vars.SCALE, beam de heat vision posicionado na linha de visao, override JS e condicao de continuacao
// NOTA (1.21.1): MovingSound vira AbstractTickableSoundInstance (padrao MovingSoundColdGun: donePlaying vira stop() com guarda propria); o gancho ISoundManagerSH.setDistOrRoll (paulscode SoundSystem, removido no 1.21.1) e omitido — distancia custom fora do alcance vanilla; Entity.isDead (field_70128_L) vira isRemoved; getPosition do jogador via Vectors.getPosition; sons de pack via createVariableRangeEvent (registro de SoundEvents de packs so na F7).
@OnlyIn(Dist.CLIENT)
public class MovingSoundEvent extends AbstractTickableSoundInstance implements IDistantSound {
   private static final RandomSource RANDOM = RandomSource.create();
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
   private boolean donePlaying;

   public MovingSoundEvent(Entity entity, JsonSound sound, Object context, float range, boolean isStatic, boolean beam) {
      super(SoundEvent.createVariableRangeEvent(ResourceLocation.parse(sound.sound)), SoundSource.PLAYERS, RANDOM);
      this.theEntity = entity;
      this.event = sound;
      this.looping = sound.loop;
      this.volume = 1.0F;
      this.pitch = -1.0F;
      this.soundRange = range;
      this.isBeam = beam;
      this.context = context;
      this.isStatic = isStatic;
      if (Float.isInfinite(range)) {
         this.attenuation = net.minecraft.client.resources.sounds.SoundInstance.Attenuation.NONE;
      }
   }

   public MovingSoundEvent(double x, double y, double z, JsonSound sound, Object context, float range) {
      this(null, sound, context, range, true, false);
      this.x = x;
      this.y = y;
      this.z = z;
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
      return this.isStatic || this.theEntity == null || !this.theEntity.isRemoved();
   }

   private boolean skipEntityChecks() {
      return this.context != null && this.isStatic ? false : this.theEntity == null || this.theEntity.isRemoved() && this.isStatic;
   }

   public Object getContext() {
      return this.context;
   }

   // fiel: func_73660_a (update) original — so ticka enquanto nao terminou
   @Override
   public void tick() {
      if (!this.donePlaying && (!this.isAlive() || HeroPackLoader.loaded().get(this::checkIsDonePlaying).orElse(true))) {
         this.donePlaying = true;
         this.stop();
      }
   }

   private boolean checkIsDonePlaying() {
      this.ticks++;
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
         if (this.looping || this.pitch < 0.0F) {
            this.pitchF = this.event.pitch.get(this.theEntity, this.context, 1.0F);
         }
      }

      this.volume = this.volumeF * this.getFadeProgress();
      this.pitch = this.pitchF * TickrateHandler.clientTickrate / 20.0F;
      if (this.theEntity != null && !this.skipEntityChecks()) {
         this.updatePosFromEntity();
      }

      // NOTA: original chamava ISoundManagerSH.setDistOrRoll(uuid, range) ao mudar a escala — paulscode removido no 1.21.1, gancho omitido

      return false;
   }

   private void updatePosFromEntity() {
      if (this.theEntity != Minecraft.getInstance().player) {
         if (this.event.scale && !Float.isInfinite(this.soundRange)) {
            float scale = Vars.SCALE.get(this.theEntity);
            this.soundRangeF = scale < 1.0F ? (float)Math.pow(scale, 0.6666666666666666) : scale;
         }

         if (this.isBeam) {
            Vec3 look = this.theEntity.getLookAngle();
            if (look != null) {
               Vec3 src = Vectors.getPosition(this.theEntity, 1.0F);
               Vec3 dst = Vectors.add(src, Vectors.multiply(look, Vars.HEAT_VISION_LENGTH.get(this.theEntity)));
               Vec3 v = Vectors.nearestPointOnLine(src, dst, Vectors.getPosition(Minecraft.getInstance().player, 1.0F));
               this.x = v.x;
               this.y = v.y;
               this.z = v.z;
               return;
            }
         }
      }

      this.x = this.theEntity.getX();
      this.y = this.theEntity.getY();
      this.z = this.theEntity.getZ();
   }
}

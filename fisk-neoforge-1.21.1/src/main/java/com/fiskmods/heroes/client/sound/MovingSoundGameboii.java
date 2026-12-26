// Port fiel do original 1.7.10 (Fase 5f) - som do gameboii.
package com.fiskmods.heroes.client.sound;

import com.fiskmods.gameboii.sound.ISoundInstance;
import com.fiskmods.gameboii.sound.Sound;
import com.fiskmods.heroes.client.gui.GuiGameboii;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port fiel de MovingSoundGameboii (1.7.10): som do jogo, posicionado no
 * jogador que segura o gameboii (com a tela aberta se for o jogador local).
 *
 * <p>NOTA (1.21.1): MovingSound vira AbstractTickableSoundInstance (mesmo
 * regime de MovingSoundColdGun); o ResourceLocation bruto vira SoundEvent
 * variavel ad-hoc — os .ogg do batfish nao estavam na analise e entram com
 * o lote de assets (sons mudos ate la).
 */
@OnlyIn(Dist.CLIENT)
public class MovingSoundGameboii extends AbstractTickableSoundInstance {
   public final LivingEntity entity;
   public final Sound.Category category;
   // NOTA (1.21.1): o stop() do AbstractTickableSoundInstance e final —
   // o ISoundInstance da engine vira wrapper no MCGameboiiSystem; o stop
   // externo apenas sinaliza e o tick para (mesmo regime do original)
   public boolean stopRequested;
   private final float defVolume;
   private final float defPitch;

   public MovingSoundGameboii(ResourceLocation location, LivingEntity entity, Sound.Category category, float volume, float pitch) {
      super(SoundEvent.createVariableRangeEvent(location), SoundSource.PLAYERS, RandomSource.create());
      this.entity = entity;
      this.category = category;
      this.defPitch = this.pitch = pitch;
      this.defVolume = this.volume = volume;
   }

   @Override
   public void setVolume(float volume) {
   }

   @Override
   public void tick() {
      Minecraft mc = Minecraft.getInstance();
      if (!this.stopRequested
         && !this.entity.isRemoved()
         && this.entity.getMainHandItem().getItem() == ModItems.gameboii
         && (this.entity != mc.player || mc.screen instanceof GuiGameboii)) {
         this.x = this.entity.getX();
         this.y = this.entity.getY();
         this.z = this.entity.getZ();
         this.volume = this.defVolume * this.category.getVolume();
         this.pitch = this.defPitch * TickrateHandler.clientTickrate / 20.0F;
      } else {
         this.stop();
      }
   }
}

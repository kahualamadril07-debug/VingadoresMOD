package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.event.TickrateHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ITickableSound;
import net.minecraft.client.audio.ISound.AttenuationType;
import net.minecraft.util.ResourceLocation;

public class PositionedSoundSarcastic extends SoundSH implements ITickableSound {
   private final float pitch;

   public PositionedSoundSarcastic(
      ResourceLocation location, float volume, float pitch, boolean loop, int i, AttenuationType attenuationType, float x, float y, float z
   ) {
      super(location, volume, pitch, loop, i, attenuationType, x, y, z);
      this.pitch = pitch;
   }

   public boolean func_147667_k() {
      return false;
   }

   public void func_73660_a() {
      float t = Minecraft.func_71410_x().field_71439_g.field_70173_aa + ClientRenderHandler.renderTick;
      this.field_147663_c = TickrateHandler.clientTickrate / 20.0F * (this.pitch + (float)Math.sin(t * 1.5F) * 0.2F);
   }
}

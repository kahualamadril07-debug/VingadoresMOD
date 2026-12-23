package com.fiskmods.heroes.client.sound;

import net.minecraft.client.Minecraft;
import paulscode.sound.SoundSystem;

public interface ISoundManagerSH {
   SoundSystem getSoundSystemSH();

   static ISoundManagerSH get() {
      return (ISoundManagerSH)((ISoundHandlerSH)Minecraft.getMinecraft().getSoundHandler()).getSoundManagerSH();
   }
}

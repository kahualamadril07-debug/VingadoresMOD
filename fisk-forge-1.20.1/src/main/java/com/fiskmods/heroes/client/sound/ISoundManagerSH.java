package com.fiskmods.heroes.client.sound;

import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.SoundSystem;

public interface ISoundManagerSH {
   SoundSystem getSoundSystemSH();

   static ISoundManagerSH get() {
      return (ISoundManagerSH)((ISoundHandlerSH)Minecraft.getInstance().getSoundHandler()).getSoundManagerSH();
   }
}

package com.fiskmods.heroes.asm.transformers;

import com.fiskmods.heroes.client.sound.ISoundHandlerSH;

public class CTSoundHandler extends SHClassTransformer {
   public CTSoundHandler() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.client.audio.SoundHandler");
      this.addInterface(() -> ISoundHandlerSH.class);
      this.addGetter("getSoundManagerSH", map("field_147694_f", "sndManager"), "L" + map("btj", "net/minecraft/client/audio/SoundManager") + ";");
   }
}

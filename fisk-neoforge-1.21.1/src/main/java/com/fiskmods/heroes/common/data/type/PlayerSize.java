package com.fiskmods.heroes.common.data.type;

import net.minecraft.world.entity.player.Player;

/** Port fiel de PlayerSize (1.7.10): escala/tamanho do jogador — campos originais preservados; update completo na fase 4. */
public class PlayerSize {
   public float width;
   public float prevWidth;
   public float height;
   public float prevHeight;
   public float eyeHeight;
   public float prevEyeHeight;

   private PlayerSize(float scale) {
      this.width = this.height = this.eyeHeight = scale;
   }

   public static PlayerSize create(float scale) {
      return new PlayerSize(scale);
   }

   public void updateTick(Player player, float scale) {
      this.prevWidth = this.width;
      this.prevHeight = this.height;
      this.prevEyeHeight = this.eyeHeight;
      this.width = this.height = scale;
      // fiel: eye height/GLIDING_TIMER/MessageOnGround — cliente na fase 4, rede na fase 7
   }
}

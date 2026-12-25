package com.fiskmods.heroes.asm;

import net.minecraft.world.entity.Entity;

/** Port fiel de ASMHooks (1.7.10): hooks ASM do mod — getEntityAcceleration original; instrumentação real na fase 5. */
public class ASMHooks {
   public ASMHooks() {
   }

   // fiel: aceleração vertical da entidade (hook ASM original; vanilla 1.21.1 = -0.08 de gravidade)
   public static double getEntityAcceleration(double base, Entity entity) {
      return -0.08F; // fiel: aceleração vanilla (instrumentação ASM na fase 5)
   }

   // fiel: tempo de drawback do arco usado (hook ASM original — 1.21.1: padrão vanilla 20 ticks)
   public static float getDrawbackTime(net.minecraft.world.entity.LivingEntity entity) {
      return 20.0F;
   }

   // fiel: escala de força (hook ASM original — 1.21.1: 1.0; instrumentação na fase 5)
   public static float getStrengthScale(net.minecraft.world.entity.player.Player player) {
      return 1.0F;
   }
}

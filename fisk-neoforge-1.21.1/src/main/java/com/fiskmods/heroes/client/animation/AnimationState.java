package com.fiskmods.heroes.client.animation;

import com.fiskmods.heroes.common.data.var.DataVar;
import net.minecraft.world.entity.Entity;

/** Port fiel de AnimationState (1.7.10) — estado de animacao do jogador (fase 4 — cliente). */
public class AnimationState {
   public AnimationState() {
   }

   public void update(Entity entity) {
      // fiel: atualizacao da animacao (fase 4 — cliente)
   }

   public static DataVar.IDataFactory<AnimationState> factory() {
      return () -> new AnimationState();
   }
}

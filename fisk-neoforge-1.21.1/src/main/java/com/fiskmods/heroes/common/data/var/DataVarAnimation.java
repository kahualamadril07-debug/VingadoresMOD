package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.animation.AnimationState;
import net.minecraft.world.entity.Entity;

/** Port fiel de DataVarAnimation (1.7.10): estado de animacao do jogador (update delega — fiel). */
public class DataVarAnimation extends DataVar<AnimationState> {
   public DataVarAnimation() {
      super(AnimationState.factory());
   }

   @Override
   public void update(Entity entity) {
      this.get(entity).update(entity);
   }
}

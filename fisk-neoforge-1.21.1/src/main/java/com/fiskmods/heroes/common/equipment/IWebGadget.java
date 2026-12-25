package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.client.animation.Animation;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.Vars;
import net.minecraft.world.entity.Entity;

/** Port fiel de IWebGadget (1.7.10): equipamento atirador de teias (animação de tiro). */
public interface IWebGadget {
   default void doUseAnimation(Entity entity) {
      Animation anim = Animation.WEB_SHOOT_RIGHT;
      short s = Vars.TICKS_SINCE_WEBSHOOT.get(entity);
      int l = SplitShort.LEFT.get(s);
      int r = SplitShort.RIGHT.get(s);
      if (r < 8 && r < l) {
         anim = Animation.WEB_SHOOT_LEFT;
         l = 0;
      } else {
         r = 0;
      }

      Vars.TICKS_SINCE_WEBSHOOT.set(entity, SplitShort.bake(l, r).shortValue());
      AnimationState state = Vars.PLAYER_ANIMATION.get(entity);
      state.add(anim, 4);
   }

   default int getShootSide(Entity entity) {
      short s = Vars.TICKS_SINCE_WEBSHOOT.get(entity);
      int l = SplitShort.LEFT.get(s);
      int r = SplitShort.RIGHT.get(s);
      return r < 8 && r < l ? 1 : 0;
   }

   interface WebFunc {
      net.minecraft.world.entity.Entity apply(net.minecraft.world.level.Level var1, net.minecraft.world.entity.LivingEntity var2, DamageProfile var3, int var4);
   }
}

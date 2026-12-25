package com.fiskmods.heroes.common.hero.speedster;

import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de SpeedsterSoundHandler (1.7.10): sons do velocista (sprint/move/stop) — lógica original integral. */
public class SpeedsterSoundHandler {
   private static final WeakHashMap<UUID, SpeedsterSoundHandler.SpeedsterSoundState> STATES = new WeakHashMap<>();

   public SpeedsterSoundHandler() {
   }

   public static void update(LivingEntity entity, HeroIteration iter) {
      if (Vars.SPEEDING.get(entity)) {
         getState(entity).update(entity, iter);
      } else {
         SpeedsterSoundHandler.SpeedsterSoundState state = STATES.remove(entity.getUUID());
         if (state != null) {
            state.remove(entity, iter);
         }
      }
   }

   private static SpeedsterSoundHandler.SpeedsterSoundState getState(LivingEntity entity) {
      return STATES.computeIfAbsent(entity.getUUID(), k -> new SpeedsterSoundHandler.SpeedsterSoundState());
   }

   private static class SpeedsterSoundState {
      private boolean moving;
      private boolean sprinting;

      private SpeedsterSoundState() {
      }

      public void update(LivingEntity entity, HeroIteration iter) {
         if (!Vars.SPEED_SPRINTING.get(entity)) {
            this.sprinting = false;
         } else if (!this.sprinting) {
            this.dispatch(entity, iter, SoundTrigger.SPRINT);
            this.sprinting = true;
         }

         boolean flag = Vars.MOVING.get(entity);
         if (this.moving != flag) {
            this.dispatch(entity, iter, flag ? SoundTrigger.MOVE : SoundTrigger.STOP);
            this.moving = flag;
         }
      }

      private void remove(LivingEntity entity, HeroIteration iter) {
         if (this.moving) {
            this.dispatch(entity, iter, SoundTrigger.STOP);
         }
      }

      private void dispatch(LivingEntity entity, HeroIteration iter, SoundTrigger trigger) {
         if (StatusEffect.has(entity, StatEffect.VELOCITY_9)) {
            SHResourceHandler.getV9Sounds().dispatchSoundAtEntity(entity, trigger);
         } else {
            ModifierEntry e;
            if (iter != null && (e = iter.hero.getEnabledModifier(entity, Modifier.SUPER_SPEED)) != null && e.getDispatcher().hasTrigger(trigger)) {
               e.dispatchSoundAtEntity(entity, trigger);
            }
         }
      }
   }
}

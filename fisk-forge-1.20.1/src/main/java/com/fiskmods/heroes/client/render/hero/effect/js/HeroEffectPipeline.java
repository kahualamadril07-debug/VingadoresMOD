package com.fiskmods.heroes.client.render.hero.effect.js;

import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.ArrayStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.world.level.entity.Entity;

public enum HeroEffectPipeline {
   INSTANCE;

   private final ArrayStack<HeroEffectPipeline.State> states = new ArrayStack<>(() -> new HeroEffectPipeline.State(), HeroEffectPipeline.State[]::new, 4);

   HeroEffectPipeline() {
   }

   public static HeroEffectPipeline.State push() {
      return INSTANCE.states.push();
   }

   public static void pop() {
      INSTANCE.states.pop().clear();
   }

   public static HeroEffectPipeline.State get() {
      return INSTANCE.states.get();
   }

   public static boolean isEmpty() {
      return false;
   }

   public static class State {
      private List<HeroEffectRenderer>[] effectQueue = new List[4];
      private List<HeroEffectRenderer> effectQueueLast = new ArrayList<>();
      public int lastSlot;

      private State() {
         for (int i = 0; i < this.effectQueue.length; i++) {
            this.effectQueue[i] = new ArrayList<>();
         }
      }

      public void clear() {
         for (int i = 0; i < this.effectQueue.length; i++) {
            this.effectQueue[i].clear();
         }

         this.effectQueueLast.clear();
      }

      public HeroEffectPipeline.State initialize(Entity entity, HeroRenderer renderer, int slot, boolean hand) {
         renderer.model.armorSlot = slot;
         renderer.preRender(entity, hand);
         this.lastSlot = slot;
         return this;
      }

      public List<HeroEffectRenderer> get(int slot) {
         return this.effectQueue[slot];
      }

      public List<HeroEffectRenderer> getLast() {
         return this.effectQueueLast;
      }

      public void queueOrRender(List<HeroEffectRenderer> list, List<Runnable> renderQueue, Consumer<HeroEffectRenderer> c) {
         for (HeroEffectRenderer renderer : list) {
            if (!renderer.shouldIgnoreAnchorFP()) {
               c.accept(renderer);
            } else if (renderQueue != null) {
               renderQueue.add(() -> c.accept(renderer));
            }
         }
      }

      public void queueOrRender(int slot, List<Runnable> renderQueue, Consumer<HeroEffectRenderer> c) {
         this.queueOrRender(this.get(slot), renderQueue, c);
         this.queueOrRender(this.getLast(), renderQueue, c);
      }

      public void commit(HeroEffectRenderer effect, int slot, boolean last) {
         (last ? this.effectQueueLast : this.effectQueue[slot]).add(effect);
      }
   }
}

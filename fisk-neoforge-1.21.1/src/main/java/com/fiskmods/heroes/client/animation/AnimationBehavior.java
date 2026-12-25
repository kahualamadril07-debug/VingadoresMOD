package com.fiskmods.heroes.client.animation;

import com.fiskmods.heroes.common.data.var.Vars;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;

/** Port fiel de AnimationBehavior (1.7.10): persistência/predicado/override das animações. */
public class AnimationBehavior {
   public static final AnimationBehavior BEHAVIOR_DEFAULT = builder().create();
   public static final AnimationBehavior BEHAVIOR_SWING = builder().persist().override(Vars.WEB_SWINGING_TIMER::get).create();
   public static final AnimationBehavior BEHAVIOR_SWING_SHOOT = builder().mult(t -> 1.0F - Vars.WEB_SWINGING_TIMER.interpolate(t)).create();
   public final boolean persist;
   public final Predicate<Entity> predicate;
   public final Function<Entity, Float> override;
   public final BiFunction<Entity, Float, Float> modifier;

   private AnimationBehavior(boolean persist, Predicate<Entity> predicate, Function<Entity, Float> override, BiFunction<Entity, Float, Float> modifier) {
      this.persist = persist;
      this.predicate = predicate;
      this.override = override;
      this.modifier = modifier;
   }

   public static AnimationBehavior.Builder builder() {
      return new AnimationBehavior.Builder();
   }

   public static class Builder {
      private boolean persist;
      private Predicate<Entity> predicate = t -> true;
      private Function<Entity, Float> override;
      private BiFunction<Entity, Float, Float> modifier = (e, f) -> f;

      private Builder() {
      }

      public AnimationBehavior.Builder persist() {
         this.persist = true;
         return this;
      }

      public AnimationBehavior.Builder require(Predicate<Entity> p) {
         this.predicate = p;
         return this;
      }

      public AnimationBehavior.Builder override(Function<Entity, Float> func) {
         this.override = func;
         return this;
      }

      public AnimationBehavior.Builder modify(BiFunction<Entity, Float, Float> func) {
         this.modifier = func;
         return this;
      }

      public AnimationBehavior.Builder mult(Function<Entity, Float> func) {
         this.modifier = (e, f) -> f * func.apply(e);
         return this;
      }

      public AnimationBehavior create() {
         return new AnimationBehavior(this.persist, this.predicate, this.override, this.modifier);
      }
   }
}

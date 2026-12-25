package com.fiskmods.heroes.client.animation;

import com.fiskmods.heroes.common.data.type.WallCrawling;
import com.fiskmods.heroes.common.data.var.Vars;
import java.util.function.Predicate;

/** Port fiel de Animation (1.7.10): enum de animações do jogador — mesmos nomes/chaves. */
public enum Animation {
   SWING_DEFAULT("WEBSWING_DEFAULT", AnimationBehavior.BEHAVIOR_SWING),
   SWING_RIGHT("WEBSWING_RIGHT", AnimationBehavior.BEHAVIOR_SWING),
   SWING_LEFT("WEBSWING_LEFT", AnimationBehavior.BEHAVIOR_SWING),
   WEB_ZIP("WEBSWING_ZIP", AnimationBehavior.builder().require(t -> !t.onGround())),
   SWING_LEAP("WEBSWING_LEAP"),
   SWING_DIVE(
      "WEBSWING_DIVE",
      AnimationBehavior.builder().persist().require(t -> !t.onGround() && Vars.WEB_SWINGING_TIMER.get(t) == 0.0F && Vars.GLIDING_TIMER.get(t) < 0.5F)
   ),
   SWING_TRICK("WEBSWING_TRICK_DEFAULT"),
   SWING_TRICK_RIGHT("WEBSWING_TRICK_RIGHT"),
   SWING_TRICK_LEFT("WEBSWING_TRICK_LEFT"),
   SWING_SHOOT_RIGHT("WEBSWING_SHOOT_RIGHT", AnimationBehavior.BEHAVIOR_SWING_SHOOT),
   SWING_SHOOT_LEFT("WEBSWING_SHOOT_LEFT", AnimationBehavior.BEHAVIOR_SWING_SHOOT),
   WEB_SHOOT_RIGHT("WEBSHOOTER_SHOOT_RIGHT"),
   WEB_SHOOT_LEFT("WEBSHOOTER_SHOOT_LEFT"),
   WALL_CRAWL("WALL_CRAWL", AnimationBehavior.builder().persist().require(t -> WallCrawling.getCrawlSide((net.minecraft.world.entity.LivingEntity)t) > 1)),
   CEILING_CRAWL("CEILING_CRAWL", AnimationBehavior.builder().persist().override(t -> (float)WallCrawling.getCrawlSide((net.minecraft.world.entity.LivingEntity)t) == 0 ? 1.0F : 0.0F)), // fiel: invertTimer (1.21.1: lado 0 = teto)
   FLIGHT_DIVE("FLIGHT_DIVE", AnimationBehavior.builder().persist().require(Vars.FLIGHT_DIVING::get)),
   FLIGHT_DIVE_ROLL("FLIGHT_DIVE_ROLL");

   public static final Predicate<AnimationEntry> SWINGS = t -> t.anim == SWING_DEFAULT || t.anim == SWING_RIGHT || t.anim == SWING_LEFT;
   public final String key;
   public final AnimationBehavior behavior;

   Animation(String key, AnimationBehavior behavior) {
      this.key = key;
      this.behavior = behavior;
   }

   Animation(String key, AnimationBehavior.Builder behavior) {
      this(key, behavior.create());
   }

   Animation(String key) {
      this(key, AnimationBehavior.BEHAVIOR_DEFAULT);
   }
}

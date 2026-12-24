package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public class ModifierMetalSkin extends Modifier {
   public static final int WATER_COOLING_TICKS = 30;
   public static final int AIR_COOLING_TICKS = 300;
   public static final short COOLDOWN_TICKS = 200;

   public ModifierMetalSkin() {
   }

   public static void onUpdateGlobal(LivingEntity entity, Hero hero, Phase phase) {
      if (phase == Phase.END) {
         float prevHeat = Vars.METAL_HEAT.get(entity);
         if (hero.hasEnabledModifier(entity, Modifier.METAL_SKIN)) {
            AABB aabb = entity.getBoundingBox().contract(0.001, 0.001, 0.001);
            if (entity.isInWater()) {
               if (Vars.METAL_HEAT.get(entity) > 0.0F) {
                  if (entity.tickCount % 2 == 0) {
                     entity.playSound(
                        "random.fizz",
                        1.0F,
                        0.8F + 0.6F * (1.0F - Vars.METAL_HEAT.get(entity)) + (entity.getRNG().nextFloat() - entity.getRNG().nextFloat()) * 0.4F
                     );
                  }

                  Vars.METAL_HEAT.incr(entity, -0.033333335F);

                  for (int i = 0; i < 3; i++) {
                     entity.level
                        .spawnParticle(
                           "largesmoke",
                           entity.getX() + (entity.getRNG().nextDouble() - 0.5) * entity.width,
                           entity.getBoundingBox().minY + entity.getRNG().nextDouble() * entity.height,
                           entity.getZ() + (entity.getRNG().nextDouble() - 0.5) * entity.width,
                           0.0,
                           0.0,
                           0.0
                        );
                  }
               }
            } else if (entity.level.func_147470_e(aabb) && entity.level.isAnyLiquid(aabb)) {
               ModifierMetalSkin.HeatSource.LAVA.applyHeat(entity);
            }
         }

         if (Vars.METAL_HEAT.get(entity) >= 1.0F && Vars.METAL_HEAT_COOLDOWN.get(entity) <= 0) {
            Vars.METAL_HEAT_COOLDOWN.set(entity, (short)200);
         }

         if (Vars.METAL_HEAT_COOLDOWN.get(entity) > 0) {
            Vars.METAL_HEAT_COOLDOWN.incr(entity, (short)-1);
         }

         if (prevHeat == Vars.METAL_HEAT.get(entity) && Vars.METAL_HEAT.get(entity) > 0.0F && Vars.METAL_HEAT_COOLDOWN.get(entity) <= 0) {
            Vars.METAL_HEAT.incr(entity, -0.0033333334F);
         }

         Vars.METAL_HEAT.clamp(entity, 0.0F, 1.0F);
      }
   }

   public static void applyHeat(LivingEntity entity, Function<Entity, Integer> source, boolean withNotify) {
      if (Modifier.METAL_SKIN.test(entity) && Vars.METAL_HEAT.get(entity) < 1.0F) {
         float f = Vars.METAL_HEAT.get(entity) + 1.0F / source.apply(entity).intValue();
         if (Vars.METAL_HEAT.set(entity, f).success()
            && (withNotify || f >= 1.0F && Vars.METAL_HEAT_COOLDOWN.get(entity) == 0)
            && entity instanceof Player) {
            Vars.METAL_HEAT.sync((Player)entity);
         }
      }
   }

   public enum HeatSource implements Function<Entity, Integer> {
      LAVA(Rule.TICKS_METALSKIN_LAVA),
      HEAT_GUN(Rule.TICKS_METALSKIN_HEATGUN),
      BLAZE_ARROW(Rule.TICKS_METALSKIN_BLAZEARROW);

      private final Function<Entity, Integer> ticks;

      HeatSource(Function<Entity, Integer> func) {
         this.ticks = func;
      }

      HeatSource(Rule<Integer> rule) {
         this(t -> rule.get());
      }

      public void applyHeat(LivingEntity entity) {
         ModifierMetalSkin.applyHeat(entity, this, false);
      }

      public void applyHeatWithNotify(LivingEntity entity) {
         ModifierMetalSkin.applyHeat(entity, this, true);
      }

      public void applyHeat(Entity entity) {
         if (entity instanceof LivingEntity) {
            this.applyHeat((LivingEntity)entity);
         }
      }

      public Integer apply(Entity t) {
         return this.ticks.apply(t);
      }
   }
}

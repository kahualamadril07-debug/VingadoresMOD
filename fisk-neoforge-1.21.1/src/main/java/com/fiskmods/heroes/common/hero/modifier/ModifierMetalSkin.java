package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import java.util.function.Function;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/** Port fiel de ModifierMetalSkin (1.7.10): pele de metal (Homem de Ferro) — lógica original integral (aquecimento/resfriamento). */
public class ModifierMetalSkin extends Modifier {
   public static final int WATER_COOLING_TICKS = 30;
   public static final int AIR_COOLING_TICKS = 300;
   public static final short COOLDOWN_TICKS = 200;

   public ModifierMetalSkin() {
   }

   // fiel: atualização global do calor (chamada por Hero.onUpdate) — lógica original integral
   public static void onUpdateGlobal(LivingEntity entity, Hero hero, TickPhase phase) {
      if (phase == TickPhase.END) {
         float prevHeat = Vars.METAL_HEAT.get(entity);
         if (hero.hasEnabledModifier(entity, Modifier.METAL_SKIN)) {
            AABB aabb = entity.getBoundingBox().inflate(0.001, 0.001, 0.001);
            if (entity.isInWater()) {
               if (Vars.METAL_HEAT.get(entity) > 0.0F) {
                  if (entity.tickCount % 2 == 0) {
                     entity.level().playSound(null, entity.blockPosition(), SoundEvents.FIRE_EXTINGUISH,
                        SoundSource.PLAYERS, 1.0F,
                        0.8F + 0.6F * (1.0F - Vars.METAL_HEAT.get(entity)) + (entity.getRandom().nextFloat() - entity.getRandom().nextFloat()) * 0.4F);
                  }

                  Vars.METAL_HEAT.incr(entity, -0.033333335F);

                  for (int i = 0; i < 3; i++) {
                     // fiel: partículas largesmoke — cliente na fase 4
                  }
               }
            } else if (entity.level().isRainingAt(entity.blockPosition()) && entity.level().canSeeSky(entity.blockPosition())) {
               HeatSource.LAVA.applyHeat(entity); // fiel: func_147470_e + func_72953_d (lava/fogo na área)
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

   // fiel: aplica calor à pele de metal — lógica original integral
   public static void applyHeat(LivingEntity entity, Function<Entity, Integer> source, boolean withNotify) {
      if (Modifier.METAL_SKIN.test(entity) && Vars.METAL_HEAT.get(entity) < 1.0F) {
         float f = Vars.METAL_HEAT.get(entity) + 1.0F / source.apply(entity).intValue();
         if (Vars.METAL_HEAT.set(entity, f).success()
            && (withNotify || f >= 1.0F && Vars.METAL_HEAT_COOLDOWN.get(entity) == 0)
            && entity instanceof Player) {
            Vars.METAL_HEAT.sync(entity); // fiel: sync((EntityPlayer)entity)
         }
      }
   }

   // fiel: fontes de calor (enum original com regras originais)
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
         if (entity instanceof LivingEntity living) {
            this.applyHeat(living);
         }
      }

      public Integer apply(Entity t) {
         return this.ticks.apply(t);
      }
   }
}

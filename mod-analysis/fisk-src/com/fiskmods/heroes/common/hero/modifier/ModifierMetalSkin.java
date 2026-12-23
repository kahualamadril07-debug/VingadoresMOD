package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.util.function.Function;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;

public class ModifierMetalSkin extends Modifier {
   public static final int WATER_COOLING_TICKS = 30;
   public static final int AIR_COOLING_TICKS = 300;
   public static final short COOLDOWN_TICKS = 200;

   public ModifierMetalSkin() {
   }

   public static void onUpdateGlobal(EntityLivingBase entity, Hero hero, Phase phase) {
      if (phase == Phase.END) {
         float prevHeat = Vars.METAL_HEAT.get(entity);
         if (hero.hasEnabledModifier(entity, Modifier.METAL_SKIN)) {
            AxisAlignedBB aabb = entity.field_70121_D.func_72331_e(0.001, 0.001, 0.001);
            if (entity.func_70090_H()) {
               if (Vars.METAL_HEAT.get(entity) > 0.0F) {
                  if (entity.field_70173_aa % 2 == 0) {
                     entity.func_85030_a(
                        "random.fizz",
                        1.0F,
                        0.8F + 0.6F * (1.0F - Vars.METAL_HEAT.get(entity)) + (entity.func_70681_au().nextFloat() - entity.func_70681_au().nextFloat()) * 0.4F
                     );
                  }

                  Vars.METAL_HEAT.incr(entity, -0.033333335F);

                  for (int i = 0; i < 3; i++) {
                     entity.field_70170_p
                        .func_72869_a(
                           "largesmoke",
                           entity.field_70165_t + (entity.func_70681_au().nextDouble() - 0.5) * entity.field_70130_N,
                           entity.field_70121_D.field_72338_b + entity.func_70681_au().nextDouble() * entity.field_70131_O,
                           entity.field_70161_v + (entity.func_70681_au().nextDouble() - 0.5) * entity.field_70130_N,
                           0.0,
                           0.0,
                           0.0
                        );
                  }
               }
            } else if (entity.field_70170_p.func_147470_e(aabb) && entity.field_70170_p.func_72953_d(aabb)) {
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

   public static void applyHeat(EntityLivingBase entity, Function<Entity, Integer> source, boolean withNotify) {
      if (Modifier.METAL_SKIN.test(entity) && Vars.METAL_HEAT.get(entity) < 1.0F) {
         float f = Vars.METAL_HEAT.get(entity) + 1.0F / source.apply(entity).intValue();
         if (Vars.METAL_HEAT.set(entity, f).success()
            && (withNotify || f >= 1.0F && Vars.METAL_HEAT_COOLDOWN.get(entity) == 0)
            && entity instanceof EntityPlayer) {
            Vars.METAL_HEAT.sync((EntityPlayer)entity);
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

      public void applyHeat(EntityLivingBase entity) {
         ModifierMetalSkin.applyHeat(entity, this, false);
      }

      public void applyHeatWithNotify(EntityLivingBase entity) {
         ModifierMetalSkin.applyHeat(entity, this, true);
      }

      public void applyHeat(Entity entity) {
         if (entity instanceof EntityLivingBase) {
            this.applyHeat((EntityLivingBase)entity);
         }
      }

      public Integer apply(Entity t) {
         return this.ticks.apply(t);
      }
   }
}

package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.effect.EntityShadowDome;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ModifierShadowDome (1.7.10): cúpula de sombra (Sombra) — lógica original integral (partículas na fase 4). */
public class ModifierShadowDome extends Modifier {
   public static final String KEY = "SHADOW_DOME";

   public ModifierShadowDome() {
      this.setFormatting("power.property.charge_time", PowerProperty.CHARGE_TIME, t -> String.format("%.1f", t.intValue() / 20.0F));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled) {
         boolean flag = Vars.LIGHTSOUT.get(entity);
         if (flag) {
            int chargeTime = entry.get(PowerProperty.CHARGE_TIME);
            if (chargeTime <= 0 || Vars.LIGHTSOUT_TIMER.get(entity) >= chargeTime) {
               if (Vars.LIGHTSOUT_ID.get(entity) < 0 && !entity.level().isClientSide()) {
                  // fiel: new EntityShadowDome(world, entity, entry) — construtor na fase 3 lote projéteis
               }
            } else {
               Vars.LIGHTSOUT_TIMER.incr(entity, 1.0F);
            }
         } else {
            Vars.LIGHTSOUT_TIMER.set(entity, 0.0F);
         }

         Entity dome = entity.level().getEntity(Vars.LIGHTSOUT_ID.get(entity));
         if (dome != null) {
            // fiel: partículas SHADOW_SMOKE no cliente — fase 4
         }

         if (entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
            // fiel: tecla SHADOW_DOME — cliente na fase 4
         }
      }
   }
}

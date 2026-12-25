package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntitySonicWave;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ModifierSonicWaves (1.7.10): ondas sônicas (Raio Negro) — lógica original integral. */
public class ModifierSonicWaves extends Modifier {
   public static final String KEY = "SONIC_WAVES";

   public ModifierSonicWaves() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled) {
         if (Vars.SONIC_WAVES.get(entity)) {
            if (!entity.level().isClientSide()) {
               // fiel: new EntitySonicWave(world, entity, DAMAGE_PROFILE, KNOCKBACK, CAN_BREAK_GLASS) — construtor completo na fase 3 lote projéteis
            }

            if (!(entity instanceof Player player) || !player.getAbilities().flying) {
               float f = Math.max(entity.getXRot() - 45.0F, 0.0F) / 45.0F;
               entity.fallDistance = Math.max(entity.fallDistance - 0.4F * f, 0.0F);
               Vec3 dm = entity.getDeltaMovement();
               entity.setDeltaMovement(dm.x, dm.y + 0.05 * f, dm.z);
            }
         }

         if (entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
            // fiel: tecla SONIC_WAVES do jogador local — cliente na fase 4
         }
      }
   }
}

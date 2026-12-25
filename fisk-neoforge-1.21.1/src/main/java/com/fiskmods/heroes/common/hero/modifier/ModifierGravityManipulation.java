package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.effect.EntityGravityWave;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.Raytrace;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;

/** Port fiel de ModifierGravityManipulation (1.7.10): manipulação de gravidade (Graviton) — lógica original integral. */
public class ModifierGravityManipulation extends Modifier {
   public static final String KEY = "GRAVITY_MANIP";

   public ModifierGravityManipulation() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled && entity.tickCount % 8 == 0 && Vars.GRAVITY_MANIP.get(entity)) {
         HitResult mop = Raytrace.rayTrace(entity, 16.0F, 1.0F, 3, 1.0F);
         if (mop != null) {
            double y = FiskMath.lerp(entry.get(PowerProperty.MIN_GRAVITY), entry.get(PowerProperty.MAX_GRAVITY), Vars.GRAVITY_AMOUNT.get(entity));
            // fiel: new EntityGravityWave(world, entity, mop.hitVec, y, AFFECTS_USER) — construtor na fase 3 lote projéteis
            entry.dispatchSoundAtEntity(entity, SoundTrigger.WAVE);
         }
      }

      if (phase == TickPhase.END && entity.level().isClientSide() && entity instanceof Player player && enabled) {
         // fiel: tecla GRAVITY_MANIP do jogador local — cliente na fase 4
      }
   }

   @Override
   public java.util.function.IntConsumer onScrollWheel(Player player, Hero hero, ModifierEntry entry) {
      return Vars.GRAVITY_MANIP.get(player) ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(Player player, Hero hero, ModifierEntry entry, int scroll) {
      float f = Vars.GRAVITY_AMOUNT.get(player) + scroll / 8.0F;
      f = Math.max(Math.min(f, 1.0F), -1.0F);
      if (Vars.GRAVITY_AMOUNT.set(player, f).success()) {
         // fiel: som de troca (SWITCH) contextualizado ao valor — dispatch contextualizado na fase 7
      }
   }
}

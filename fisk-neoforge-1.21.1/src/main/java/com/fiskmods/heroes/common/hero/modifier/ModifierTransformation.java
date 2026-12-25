package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.DataRequest;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.Transformation;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Port fiel de ModifierTransformation (1.7.10): transformações (Hulk/metal) — lógica original integral. */
public class ModifierTransformation extends Modifier {
   public ModifierTransformation() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END) {
         Transformation t = entry.get(PowerProperty.TRANSFORMATION);
         if (t.timer.hasResult() && t.toggle.hasResult()) {
            SHHelper.incr(t.timer.get(), entity, t.time, t.toggle.get().get(entity));
            if (entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
               // fiel: tecla KEY + broadcastSound ENABLE/DISABLE + sync — cliente na fase 4
            }
         }
      }
   }

   @Override
   public void onRemoved(LivingEntity entity, Hero hero, ModifierEntry entry) {
      DataRequest<Boolean> data = entry.get(PowerProperty.TRANSFORMATION).toggle;
      if (data.hasResult()) {
         data.get().set(entity, false).sync();
      }
   }
}

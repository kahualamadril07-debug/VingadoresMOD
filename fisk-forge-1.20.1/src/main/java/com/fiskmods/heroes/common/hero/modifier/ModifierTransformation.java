package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.DataRequest;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.Transformation;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class ModifierTransformation extends Modifier {
   public ModifierTransformation() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         Transformation t = entry.get(PowerProperty.TRANSFORMATION);
         if (t.timer.hasResult() && t.toggle.hasResult()) {
            SHHelper.incr(t.timer.get(), entity, t.time, t.toggle.get().get(entity));
            if (entity.level.isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               boolean flag = hero.isKeyPressed(entity, entry.get(PowerProperty.KEY));
               if (t.toggle.get().set(entity, flag).success()) {
                  entry.broadcastSoundAtEntity(entity, flag ? SoundTrigger.ENABLE : SoundTrigger.DISABLE);
                  if (entity instanceof Player) {
                     t.toggle.get().sync((Player)entity);
                  }
               }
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

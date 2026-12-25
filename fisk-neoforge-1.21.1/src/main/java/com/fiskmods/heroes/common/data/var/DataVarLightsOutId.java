package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.entity.effect.EntityShadowDome;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de DataVarLightsOutId (1.7.10): ID da cupula de sombra (som FORM ao criar — fiel). */
public class DataVarLightsOutId extends DataVar<Integer> {
   public DataVarLightsOutId(Integer defaultValue) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value));
   }

   private static void onValueChanged(Entity entity, Integer prev, Integer value) {
      Entity e;
      if (entity.level().isClientSide()
         && value > -1
         && entity instanceof LivingEntity
         && (e = entity.level().getEntity(value)) instanceof EntityShadowDome) {
         ((EntityShadowDome)e).modifierEntry.dispatchSoundAtEntity(e, SoundTrigger.FORM);
      }
   }
}

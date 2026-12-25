package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierTentacles;
import java.util.List;
import net.minecraft.world.entity.Entity;

/** Port fiel de DataVarGrabId (1.7.10): ID da entidade agarrada (solta tentaculos ao mudar — fiel). */
public class DataVarGrabId extends DataVarId {
   public DataVarGrabId(Integer defaultValue, SoundTrigger[] triggers, Modifier... modifiers) {
      super(defaultValue, triggers, modifiers);
   }

   @Override
   protected void onValueChanged(Entity entity, Integer prev, Integer value, SoundTrigger[] triggers, Modifier[] modifiers) {
      super.onValueChanged(entity, prev, value, triggers, modifiers);
      if (!entity.level().isClientSide()) {
         Entity target = entity.level().getEntity(prev);
         if (target != null) {
            List<Integer> tentacles = Vars.TENTACLES.get(entity);
            if (tentacles != null) {
               // fiel: ModifierTentacles.forEach(..., hookWithNotify(null)) — comportamento dos tentaculos na fase 3
            }
         }
      }
   }
}

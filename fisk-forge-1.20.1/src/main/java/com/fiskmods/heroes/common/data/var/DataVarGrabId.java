package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierTentacles;
import java.util.List;
import net.minecraft.world.level.entity.Entity;

public class DataVarGrabId extends DataVarId {
   public DataVarGrabId(Integer defaultValue, SoundTrigger[] triggers, Modifier... modifiers) {
      super(defaultValue, triggers, modifiers);
   }

   @Override
   protected void onValueChanged(Entity entity, Integer prev, Integer value, SoundTrigger[] triggers, Modifier[] modifiers) {
      super.onValueChanged(entity, prev, value, triggers, modifiers);
      if (!entity.worldObj.isRemote) {
         Entity target = entity.worldObj.getEntityByID(prev);
         if (target != null) {
            List<Integer> tentacles = Vars.TENTACLES.get(entity);
            if (tentacles != null) {
               ModifierTentacles.forEach(entity, tentacles, t -> t.hookedEntity == target, t -> t.hookWithNotify(null));
            }
         }
      }
   }
}

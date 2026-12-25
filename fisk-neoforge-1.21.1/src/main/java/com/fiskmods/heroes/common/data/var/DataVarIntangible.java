package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.world.entity.Entity;

/** Port fiel de DataVarIntangible (1.7.10): estado de intangibilidade (noClip resetado ao desligar — fiel). */
public class DataVarIntangible extends DataVarSoundBool {
   public DataVarIntangible(Boolean defaultValue) {
      super(defaultValue, Modifier.INTANGIBILITY);
   }

   @Override
   protected void onValueChanged(Entity entity, Boolean prev, Boolean value, SoundTrigger[] triggers, Modifier[] modifiers) {
      super.onValueChanged(entity, prev, value, triggers, modifiers);
      if (!value) {
         entity.noPhysics = false;
      }
   }
}

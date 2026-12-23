package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.entity.Entity;

public class DataVarShadowform extends DataVarInvisible {
   public DataVarShadowform(Boolean defaultValue) {
      super(defaultValue, Modifier.SHADOWFORM);
   }

   @Override
   protected void onValueChanged(Entity entity, Boolean prev, Boolean value, SoundTrigger[] triggers, Modifier[] modifiers) {
      super.onValueChanged(entity, prev, value, triggers, modifiers);
      if (value && entity.field_70122_E && entity.func_70089_S()) {
         entity.field_70181_x += 0.55;
      }
   }
}

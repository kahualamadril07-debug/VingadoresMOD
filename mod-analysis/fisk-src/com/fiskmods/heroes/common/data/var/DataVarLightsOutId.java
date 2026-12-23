package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.entity.effect.EntityShadowDome;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public class DataVarLightsOutId extends DataVar<Integer> {
   public DataVarLightsOutId(Integer defaultValue) {
      super(defaultValue);
      this.setListener(DataVarLightsOutId::onValueChanged);
   }

   private static void onValueChanged(Entity entity, Integer prev, Integer value) {
      Entity e;
      if (entity.field_70170_p.field_72995_K
         && value > -1
         && entity instanceof EntityLivingBase
         && (e = entity.field_70170_p.func_73045_a(value)) instanceof EntityShadowDome) {
         ((EntityShadowDome)e).modifierEntry.dispatchSoundAtEntity(e, SoundTrigger.FORM);
      }
   }
}

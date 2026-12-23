package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public class DataVarBarrelRoll extends DataVarInterp<Float> {
   public DataVarBarrelRoll(Float defaultValue) {
      super(defaultValue);
      this.setListener(this::onValueChanged);
   }

   private void onValueChanged(Entity entity, Float prev, Float value) {
      if (entity.field_70170_p.field_72995_K && prev == 0.0F && entity instanceof EntityLivingBase) {
         SHHelper.dispatchSound((EntityLivingBase)entity, SoundTrigger.ROLL, Modifier.CONTROLLED_FLIGHT);
      }
   }
}

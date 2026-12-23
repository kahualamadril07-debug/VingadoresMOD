package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public class DataVarSuitOpenTimer extends DataVar<Byte> {
   public DataVarSuitOpenTimer(Byte defaultVal) {
      super(defaultVal);
      this.setListener(DataVarSuitOpenTimer::onValueChanged);
   }

   private static void onValueChanged(Entity entity, Byte prev, Byte value) {
      if (entity.field_70170_p.field_72995_K && (prev == 0 && value > 0 && value <= 5 || prev == 5 && value < 5) && entity instanceof EntityLivingBase) {
         SHHelper.dispatchSound((EntityLivingBase)entity, prev == 0 ? SoundTrigger.OPEN : SoundTrigger.CLOSE, Modifier.SENTRY_MODE);
      }
   }
}

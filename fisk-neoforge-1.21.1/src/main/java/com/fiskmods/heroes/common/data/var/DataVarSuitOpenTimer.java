package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de DataVarSuitOpenTimer (1.7.10): timer de abrir/fechar traje (sons OPEN/CLOSE — fiel). */
public class DataVarSuitOpenTimer extends DataVar<Byte> {
   public DataVarSuitOpenTimer(Byte defaultVal) {
      super(defaultVal);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value));
   }

   private static void onValueChanged(Entity entity, Byte prev, Byte value) {
      if (entity.level().isClientSide() && (prev == 0 && value > 0 && value <= 5 || prev == 5 && value < 5) && entity instanceof LivingEntity) {
         SHHelper.dispatchSound((LivingEntity)entity, prev == 0 ? SoundTrigger.OPEN : SoundTrigger.CLOSE, Modifier.SENTRY_MODE);
      }
   }
}

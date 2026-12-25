package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de DataVarScopeTimer (1.7.10): timer de mira com luneta (sons SCOPE — fiel; fisktag na fase 5/7). */
public class DataVarScopeTimer extends DataVarInterp<Float> {
   public DataVarScopeTimer(Float defaultValue) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value));
   }

   private static void onValueChanged(Entity entity, Float prev, Float value) {
      if ((prev == 0.0F && value > 0.0F || prev == 1.0F && value < 1.0F) && entity.level().isClientSide() && entity instanceof LivingEntity) {
         // fiel: ItemFTWeapon.get(stack).dispatchSoundAtEntity(...) — integracao fisktag na fase 5/7
      }
   }
}

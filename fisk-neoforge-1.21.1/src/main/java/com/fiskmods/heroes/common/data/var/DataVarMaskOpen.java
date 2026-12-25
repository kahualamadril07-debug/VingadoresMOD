package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de DataVarMaskOpen (1.7.10): mascara aberta/fechada (sons MASK_OPEN/MASK_CLOSE — fiel). */
public class DataVarMaskOpen extends DataVar<Boolean> {
   public DataVarMaskOpen(Boolean defaultVal) {
      super(defaultVal);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value));
   }

   private static void onValueChanged(Entity entity, Boolean prev, Boolean value) {
      if (entity.level().isClientSide() && entity instanceof LivingEntity) {
         Hero hero = HeroTracker.get(entity);
         if (hero != null) {
            hero.dispatchSoundAtEntity(entity, value ? SoundTrigger.MASK_OPEN : SoundTrigger.MASK_CLOSE);
         }
      }
   }
}

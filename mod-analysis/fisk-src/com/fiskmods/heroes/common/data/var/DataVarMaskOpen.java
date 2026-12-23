package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public class DataVarMaskOpen extends DataVar<Boolean> {
   public DataVarMaskOpen(Boolean defaultVal) {
      super(defaultVal);
      this.setListener(DataVarMaskOpen::onValueChanged);
   }

   private static void onValueChanged(Entity entity, Boolean prev, Boolean value) {
      if (entity.field_70170_p.field_72995_K && entity instanceof EntityLivingBase) {
         Hero hero = HeroTracker.get(entity);
         if (hero != null) {
            hero.dispatchSoundAtEntity(entity, value ? SoundTrigger.MASK_OPEN : SoundTrigger.MASK_CLOSE);
         }
      }
   }
}

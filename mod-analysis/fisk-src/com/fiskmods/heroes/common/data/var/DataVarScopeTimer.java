package com.fiskmods.heroes.common.data.var;

import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public class DataVarScopeTimer extends DataVarInterp<Float> {
   public DataVarScopeTimer(Float defaultValue) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value));
   }

   private static void onValueChanged(Entity entity, Float prev, Float value) {
      if ((prev == 0.0F && value > 0.0F || prev == 1.0F && value < 1.0F) && entity.field_70170_p.field_72995_K && entity instanceof EntityLivingBase) {
         Optional.ofNullable(((EntityLivingBase)entity).func_70694_bm())
            .map(ItemFTWeapon::get)
            .ifPresent(t -> t.dispatchSoundAtEntity(entity, prev < 1.0F ? SoundTrigger.SCOPE_START : SoundTrigger.SCOPE_STOP));
      }
   }
}

package com.fiskmods.heroes.common.data.var;

import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import java.util.Optional;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;

public class DataVarScopeTimer extends DataVarInterp<Float> {
   public DataVarScopeTimer(Float defaultValue) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value));
   }

   private static void onValueChanged(Entity entity, Float prev, Float value) {
      if ((prev == 0.0F && value > 0.0F || prev == 1.0F && value < 1.0F) && entity.worldObj.isRemote && entity instanceof LivingEntity) {
         Optional.ofNullable(((LivingEntity)entity).getHeldItem())
            .map(ItemFTWeapon::get)
            .ifPresent(t -> t.dispatchSoundAtEntity(entity, prev < 1.0F ? SoundTrigger.SCOPE_START : SoundTrigger.SCOPE_STOP));
      }
   }
}

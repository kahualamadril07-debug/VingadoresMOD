package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de DataVarBarrelRoll (1.7.10): timer de giro de voo (som ROLL — fiel). */
public class DataVarBarrelRoll extends DataVarInterp<Float> {
   public DataVarBarrelRoll(Float defaultValue) {
      super(defaultValue);
      this.setListener(this::onValueChanged);
   }

   private void onValueChanged(Entity entity, Float prev, Float value) {
      if (entity.level().isClientSide() && prev == 0.0F && entity instanceof LivingEntity) {
         SHHelper.dispatchSound((LivingEntity)entity, SoundTrigger.ROLL, Modifier.CONTROLLED_FLIGHT);
      }
   }
}

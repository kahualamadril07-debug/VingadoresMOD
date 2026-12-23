package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.entity.effect.EntityShadowDome;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;

public class DataVarLightsOutId extends DataVar<Integer> {
   public DataVarLightsOutId(Integer defaultValue) {
      super(defaultValue);
      this.setListener(DataVarLightsOutId::onValueChanged);
   }

   private static void onValueChanged(Entity entity, Integer prev, Integer value) {
      Entity e;
      if (entity.worldObj.isRemote
         && value > -1
         && entity instanceof LivingEntity
         && (e = entity.worldObj.getEntityByID(value)) instanceof EntityShadowDome) {
         ((EntityShadowDome)e).modifierEntry.dispatchSoundAtEntity(e, SoundTrigger.FORM);
      }
   }
}

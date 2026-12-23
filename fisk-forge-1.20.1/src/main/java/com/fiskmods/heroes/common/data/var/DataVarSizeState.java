package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;

public class DataVarSizeState extends DataVar<Byte> {
   public DataVarSizeState(Byte defaultValue) {
      super(defaultValue);
      this.setListener(DataVarSizeState::onValueChanged);
   }

   private static void onValueChanged(Entity entity, Byte prev, Byte value) {
      if (entity.worldObj.isRemote && entity instanceof LivingEntity) {
         SHHelper.dispatchSound(
            (LivingEntity)entity,
            value > 0 ? SoundTrigger.GROW : (value < 0 ? SoundTrigger.SHRINK : (prev > 0 ? SoundTrigger.GROW_STOP : SoundTrigger.SHRINK_STOP)),
            Modifier.SIZE_MANIPULATION
         );
      }
   }
}

package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de DataVarSizeState (1.7.10): estado de tamanho (sons GROW/SHRINK — fiel). */
public class DataVarSizeState extends DataVar<Byte> {
   public DataVarSizeState(Byte defaultValue) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value));
   }

   private static void onValueChanged(Entity entity, Byte prev, Byte value) {
      if (entity.level().isClientSide() && entity instanceof LivingEntity) {
         SHHelper.dispatchSound(
            (LivingEntity)entity,
            value > 0 ? SoundTrigger.GROW : (value < 0 ? SoundTrigger.SHRINK : (prev > 0 ? SoundTrigger.GROW_STOP : SoundTrigger.SHRINK_STOP)),
            Modifier.SIZE_MANIPULATION
         );
      }
   }
}

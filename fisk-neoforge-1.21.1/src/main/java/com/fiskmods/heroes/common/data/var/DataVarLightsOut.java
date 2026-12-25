package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de DataVarLightsOut (1.7.10): cúpula de sombra (sons CAST/CAST_FAIL — fiel). */
public class DataVarLightsOut extends DataVar<Boolean> {
   public DataVarLightsOut(Boolean defaultValue) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value));
   }

   private static void onValueChanged(Entity entity, Boolean prev, Boolean value) {
      if (entity.level().isClientSide() && (value || Vars.LIGHTSOUT_ID.get(entity) == -1) && entity instanceof LivingEntity) {
         SHHelper.dispatchSound((LivingEntity)entity, value ? SoundTrigger.CAST : SoundTrigger.CAST_FAIL, Modifier.SHADOWDOME);
      }
   }
}

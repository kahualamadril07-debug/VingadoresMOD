package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de DataVarTentacles (1.7.10): IDs dos tentaculos (remove entidades ao desligar no server — fiel). */
public class DataVarTentacles extends DataVar<List<Integer>> {
   public DataVarTentacles(List<Integer> defaultValue) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value));
   }

   private static void onValueChanged(Entity entity, List<Integer> prev, List<Integer> value) {
      if (entity.level().isClientSide()) {
         if (entity instanceof LivingEntity && prev == null && value != null) {
            SHHelper.dispatchSound((LivingEntity)entity, SoundTrigger.ENABLE, Modifier.TENTACLES);
         }
      } else if (value == null && prev != null) {
         for (Integer id : prev) {
            Entity e = entity.level().getEntity(id);
            if (e != null) {
               e.discard();
            }
         }
      }
   }
}

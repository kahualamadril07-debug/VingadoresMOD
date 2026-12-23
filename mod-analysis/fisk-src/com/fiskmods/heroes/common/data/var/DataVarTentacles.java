package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

public class DataVarTentacles extends DataVar<List<Integer>> {
   public DataVarTentacles(List<Integer> defaultValue) {
      super(defaultValue);
      this.setListener(DataVarTentacles::onValueChanged);
   }

   private static void onValueChanged(Entity entity, List<Integer> prev, List<Integer> value) {
      if (entity.field_70170_p.field_72995_K) {
         if (entity instanceof EntityLivingBase && prev == null && value != null) {
            SHHelper.dispatchSound((EntityLivingBase)entity, SoundTrigger.ENABLE, Modifier.TENTACLES);
         }
      } else if (value == null && prev != null) {
         for (Integer id : prev) {
            Entity e = entity.field_70170_p.func_73045_a(id);
            if (e != null) {
               e.func_70106_y();
            }
         }
      }
   }
}

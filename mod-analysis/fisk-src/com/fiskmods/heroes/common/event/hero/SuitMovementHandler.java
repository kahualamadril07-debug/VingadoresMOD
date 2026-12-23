package com.fiskmods.heroes.common.event.hero;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.Vectors;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;

public class SuitMovementHandler {
   private final WeakHashMap<UUID, Vec3> lastPos = new WeakHashMap<>();

   public SuitMovementHandler() {
   }

   public void tick(EntityLivingBase entity) {
      Vec3 pos = Vectors.centerOf(entity);
      Vec3 prev = this.lastPos.put(entity.func_110124_au(), pos);
      if (prev != null) {
         Vars.MOVING.set(entity, pos.func_72436_e(prev) > 1.0E-6F);
      }
   }

   public static Vec3 getLastPos(Entity entity) {
      return FiskHeroes.proxy.getMovementHandler(entity.field_70170_p.field_72995_K).lastPos.get(entity.func_110124_au());
   }
}

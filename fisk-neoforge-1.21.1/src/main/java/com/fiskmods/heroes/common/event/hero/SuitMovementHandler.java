// Port fiel de SuitMovementHandler (1.7.10) — rastreia a ultima posicao das entidades p/ Vars.MOVING.
package com.fiskmods.heroes.common.event.hero;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.Vectors;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class SuitMovementHandler {
   private final WeakHashMap<UUID, Vec3> lastPos = new WeakHashMap<>();

   public SuitMovementHandler() {
   }

   public void tick(LivingEntity entity) {
      Vec3 pos = Vectors.centerOf(entity);
      Vec3 prev = this.lastPos.put(entity.getUUID(), pos);
      if (prev != null) {
         Vars.MOVING.set(entity, pos.distanceToSqr(prev) > 1.0E-6F);
      }
   }

   public static Vec3 getLastPos(Entity entity) {
      return FiskHeroes.proxy.getMovementHandler(entity.level().isClientSide()).lastPos.get(entity.getUUID());
   }
}

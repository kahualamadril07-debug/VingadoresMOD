package com.fiskmods.heroes.common.event.hero;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.util.Vectors;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class SuitMovementHandler {
   private final WeakHashMap<UUID, Vec3> lastPos = new WeakHashMap<>();

   public SuitMovementHandler() {
   }

   public void tick(LivingEntity entity) {
      Vec3 pos = Vectors.centerOf(entity);
      Vec3 prev = this.lastPos.put(entity.getUniqueID(), pos);
      if (prev != null) {
         Vars.MOVING.set(entity, pos.squareDistanceTo(prev) > 1.0E-6F);
      }
   }

   public static Vec3 getLastPos(Entity entity) {
      return FiskHeroes.proxy.getMovementHandler(entity.worldObj.isRemote).lastPos.get(entity.getUniqueID());
   }
}

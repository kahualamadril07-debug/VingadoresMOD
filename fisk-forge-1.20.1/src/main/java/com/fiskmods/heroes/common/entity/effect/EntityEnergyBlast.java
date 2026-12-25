package com.fiskmods.heroes.common.entity.effect;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import com.fiskmods.heroes.client.compat.util.vector.Point3f;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

public class EntityEnergyBlast extends AbstractEntityCastEffect {
   public Map[] clientOffsets = new Map[]{new HashMap(), new HashMap()};

   public EntityEnergyBlast(Level world) {
      super(world);
   }

   public EntityEnergyBlast(Level world, LivingEntity caster, Vec3 vec3) {
      super(world, caster, vec3);
   }

   public Vec3 computeClientOffset(boolean isFirstPerson, Point3f p, Function<Point3f, Vec3> func) {
      return this.clientOffsets[isFirstPerson ? 0 : 1].computeIfAbsent(p, func);
   }

   public void onUpdate() {
      if (this.tickCount > 3) {
         this.discard();
      }
   }
}

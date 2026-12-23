package com.fiskmods.heroes.common.entity.effect;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import javax.vecmath.Point3f;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityEnergyBlast extends AbstractEntityCastEffect {
   public Map[] clientOffsets = new Map[]{new HashMap(), new HashMap()};

   public EntityEnergyBlast(World world) {
      super(world);
   }

   public EntityEnergyBlast(World world, EntityLivingBase caster, Vec3 vec3) {
      super(world, caster, vec3);
   }

   public Vec3 computeClientOffset(boolean isFirstPerson, Point3f p, Function<Point3f, Vec3> func) {
      return this.clientOffsets[isFirstPerson ? 0 : 1].computeIfAbsent(p, func);
   }

   public void func_70071_h_() {
      if (this.field_70173_aa > 3) {
         this.func_70106_y();
      }
   }
}

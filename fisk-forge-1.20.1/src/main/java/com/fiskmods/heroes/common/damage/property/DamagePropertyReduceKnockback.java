package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;

public class DamagePropertyReduceKnockback extends DamageProperty<Float> {
   public DamagePropertyReduceKnockback() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   public float pre(Entity target, Entity attacker, Float value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      buf.writeDouble(target.motionX);
      buf.writeDouble(target.motionY);
      buf.writeDouble(target.motionZ);
      return damage;
   }

   public void post(Entity target, Entity attacker, Float value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      double[] motion = new double[]{buf.readDouble(), buf.readDouble(), buf.readDouble()};
      if (success) {
         target.motionX = target.motionX - (target.motionX - motion[0]) * value.floatValue();
         target.motionY = target.motionY - (target.motionY - motion[1]) * value.floatValue();
         target.motionZ = target.motionZ - (target.motionZ - motion[2]) * value.floatValue();
      }
   }
}

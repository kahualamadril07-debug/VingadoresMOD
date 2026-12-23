package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;

public class DamagePropertyReduceKnockback extends DamageProperty<Float> {
   public DamagePropertyReduceKnockback() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   public float pre(Entity target, Entity attacker, Float value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      buf.writeDouble(target.field_70159_w);
      buf.writeDouble(target.field_70181_x);
      buf.writeDouble(target.field_70179_y);
      return damage;
   }

   public void post(Entity target, Entity attacker, Float value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      double[] motion = new double[]{buf.readDouble(), buf.readDouble(), buf.readDouble()};
      if (success) {
         target.field_70159_w = target.field_70159_w - (target.field_70159_w - motion[0]) * value.floatValue();
         target.field_70181_x = target.field_70181_x - (target.field_70181_x - motion[1]) * value.floatValue();
         target.field_70179_y = target.field_70179_y - (target.field_70179_y - motion[2]) * value.floatValue();
      }
   }
}

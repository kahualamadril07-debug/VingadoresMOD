package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;

public class DamagePropertyKnockback extends DamageProperty<Float> {
   public DamagePropertyKnockback() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   public void post(Entity target, Entity attacker, Float value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      if (success && attacker != null) {
         double d0 = attacker.field_70165_t - target.field_70165_t;

         double d1;
         for (d1 = attacker.field_70161_v - target.field_70161_v; d0 * d0 + d1 * d1 < 1.0E-4; d1 = (Math.random() - Math.random()) * 0.01) {
            d0 = (Math.random() - Math.random()) * 0.01;
         }

         float f1 = MathHelper.func_76133_a(d0 * d0 + d1 * d1);
         target.field_70160_al = true;
         target.field_70159_w /= 2.0;
         target.field_70181_x /= 2.0;
         target.field_70179_y /= 2.0;
         target.field_70159_w = target.field_70159_w - d0 / f1 * value.floatValue();
         target.field_70181_x = target.field_70181_x + value.floatValue();
         target.field_70179_y = target.field_70179_y - d1 / f1 * value.floatValue();
         if (target.field_70181_x > 0.4) {
            target.field_70181_x = 0.4;
         }
      }
   }
}

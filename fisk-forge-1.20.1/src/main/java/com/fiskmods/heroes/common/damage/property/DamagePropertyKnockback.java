package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;

public class DamagePropertyKnockback extends DamageProperty<Float> {
   public DamagePropertyKnockback() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   public void post(Entity target, Entity attacker, Float value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      if (success && attacker != null) {
         double d0 = attacker.posX - target.posX;

         double d1;
         for (d1 = attacker.posZ - target.posZ; d0 * d0 + d1 * d1 < 1.0E-4; d1 = (Math.random() - Math.random()) * 0.01) {
            d0 = (Math.random() - Math.random()) * 0.01;
         }

         float f1 = Mth.sqrt_double(d0 * d0 + d1 * d1);
         target.isAirBorne = true;
         target.motionX /= 2.0;
         target.motionY /= 2.0;
         target.motionZ /= 2.0;
         target.motionX = target.motionX - d0 / f1 * value.floatValue();
         target.motionY = target.motionY + value.floatValue();
         target.motionZ = target.motionZ - d1 / f1 * value.floatValue();
         if (target.motionY > 0.4) {
            target.motionY = 0.4;
         }
      }
   }
}

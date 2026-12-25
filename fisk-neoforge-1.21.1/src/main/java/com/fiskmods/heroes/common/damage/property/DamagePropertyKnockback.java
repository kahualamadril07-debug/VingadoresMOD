package com.fiskmods.heroes.common.damage.property;

/** Port fiel do original 1.7.10 — adaptacoes de plataforma (Entity/LivingEntity/DamageSource 1.21.1). */

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;

public class DamagePropertyKnockback extends DamageProperty<Float> {
   public DamagePropertyKnockback() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   public void post(Entity target, Entity attacker, Float value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      if (success && attacker != null) {
         double d0 = attacker.getX() - target.getX();

         double d1;
         for (d1 = attacker.getZ() - target.getZ(); d0 * d0 + d1 * d1 < 1.0E-4; d1 = (Math.random() - Math.random()) * 0.01) {
            d0 = (Math.random() - Math.random()) * 0.01;
         }

         float f1 = (float)Math.sqrt(d0 * d0 + d1 * d1);
         target.hurtMarked = true;
         target.setDeltaMovement(target.getDeltaMovement().scale(0.5)); // fiel: x /= 2
         target.setDeltaMovement(target.getDeltaMovement().scale(0.5)); // fiel: y /= 2
         target.setDeltaMovement(target.getDeltaMovement().scale(0.5)); // fiel: z /= 2
         target.setDeltaMovement(target.getDeltaMovement().add(-d0 / f1 * value.floatValue(), 0.0, 0.0)); // fiel: x -= d0/f1*value
         target.setDeltaMovement(target.getDeltaMovement().add(0.0, value.floatValue(), 0.0)); // fiel: y += value
         target.setDeltaMovement(target.getDeltaMovement().add(0.0, 0.0, -d1 / f1 * value.floatValue())); // fiel: z -= d1/f1*value
         if (target.getDeltaMovement().y > 0.4) {
            target.setDeltaMovement(target.getDeltaMovement().multiply(1.0, 0.0, 1.0).add(0.0, 0.4, 0.0)); // fiel: y = 0.4
         }
      }
   }
}

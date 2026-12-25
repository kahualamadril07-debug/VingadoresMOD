package com.fiskmods.heroes.common.damage.property;

/** Port fiel do original 1.7.10 — adaptacoes de plataforma (Entity/LivingEntity/DamageSource 1.21.1). */

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;

public class DamagePropertyReduceKnockback extends DamageProperty<Float> {
   public DamagePropertyReduceKnockback() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   public float pre(Entity target, Entity attacker, Float value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      buf.writeDouble(target.getDeltaMovement().x);
      buf.writeDouble(target.getDeltaMovement().y);
      buf.writeDouble(target.getDeltaMovement().z);
      return damage;
   }

   public void post(Entity target, Entity attacker, Float value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      double[] motion = new double[]{buf.readDouble(), buf.readDouble(), buf.readDouble()};
      if (success) {
         target.setDeltaMovement(new net.minecraft.world.phys.Vec3(target.getDeltaMovement().x - (target.getDeltaMovement().x - motion[0]) * value.floatValue(), target.getDeltaMovement().y, target.getDeltaMovement().z)); // fiel: x
         target.setDeltaMovement(new net.minecraft.world.phys.Vec3(target.getDeltaMovement().x, target.getDeltaMovement().y - (target.getDeltaMovement().y - motion[1]) * value.floatValue(), target.getDeltaMovement().z)); // fiel: y
         target.setDeltaMovement(new net.minecraft.world.phys.Vec3(target.getDeltaMovement().x, target.getDeltaMovement().y, target.getDeltaMovement().z - (target.getDeltaMovement().z - motion[2]) * value.floatValue())); // fiel: z
      }
   }
}

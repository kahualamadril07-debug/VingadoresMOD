package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;

public class DamagePropertyDropoff extends DamageProperty<Float> {
   public DamagePropertyDropoff() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   public float pre(Entity target, Entity attacker, Float value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      if (target instanceof LivingEntity && target.hurtResistantTime > 0) {
         damage *= 1.0F - value * target.hurtResistantTime / ((LivingEntity)target).maxHurtResistantTime;
      }

      return damage;
   }
}

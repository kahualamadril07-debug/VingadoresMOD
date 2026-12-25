package com.fiskmods.heroes.common.damage.property;

/** Port fiel do original 1.7.10 — adaptacoes de plataforma (Entity/LivingEntity/DamageSource 1.21.1). */

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;

public class DamagePropertyDropoff extends DamageProperty<Float> {
   public DamagePropertyDropoff() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   public float pre(Entity target, Entity attacker, Float value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      if (target instanceof LivingEntity && target.invulnerableTime > 0) {
         damage *= 1.0F - value * target.invulnerableTime / ((LivingEntity)target).invulnerableDuration;
      }

      return damage;
   }
}

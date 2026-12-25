package com.fiskmods.heroes.common.damage.property;

/** Port fiel do original 1.7.10 — adaptacoes de plataforma (Entity/LivingEntity/DamageSource 1.21.1). */

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;

public class DamagePropertyCookEntity extends DamageProperty<Boolean> {
   public DamagePropertyCookEntity() {
      super(JsonType.BOOLEAN, NBTType.BOOLEAN);
   }

   public float pre(Entity target, Entity attacker, Boolean value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      if (value) {
         buf.writeBoolean(target.isOnFire());
         target.setRemainingFireTicks(1);
      }

      return damage;
   }

   public void post(Entity target, Entity attacker, Boolean value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      if (value && !buf.readBoolean()) {
         target.clearFire();
      }
   }
}

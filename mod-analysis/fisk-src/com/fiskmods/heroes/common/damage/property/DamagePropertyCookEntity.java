package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.util.DamageSource;

public class DamagePropertyCookEntity extends DamageProperty<Boolean> {
   public DamagePropertyCookEntity() {
      super(JsonType.BOOLEAN, NBTType.BOOLEAN);
   }

   public float pre(Entity target, Entity attacker, Boolean value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      if (value) {
         buf.writeBoolean(target.func_70027_ad());
         target.func_70015_d(1);
      }

      return damage;
   }

   public void post(Entity target, Entity attacker, Boolean value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      if (value && !buf.readBoolean()) {
         target.func_70066_B();
      }
   }
}

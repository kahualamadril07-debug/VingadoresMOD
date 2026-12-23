package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

public class DamagePropertyDropoff extends DamageProperty<Float> {
   public DamagePropertyDropoff() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   public float pre(Entity target, Entity attacker, Float value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      if (target instanceof EntityLivingBase && target.field_70172_ad > 0) {
         damage *= 1.0F - value * target.field_70172_ad / ((EntityLivingBase)target).field_70771_an;
      }

      return damage;
   }
}

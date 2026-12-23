package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.util.DamageSource;

public class DamagePropertyCooldown extends DamageProperty<Integer> {
   public DamagePropertyCooldown() {
      super(JsonType.INTEGER, NBTType.INTEGER);
   }

   @Override
   public int priority() {
      return 1;
   }

   public float pre(Entity target, Entity attacker, Integer value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      if (target instanceof EntityDragonPart && ((EntityDragonPart)target).field_70259_a instanceof Entity) {
         target = (Entity)((EntityDragonPart)target).field_70259_a;
      }

      if (value == 0) {
         target.field_70172_ad = 0;
      } else if (target instanceof EntityLivingBase && target.field_70172_ad <= ((EntityLivingBase)target).field_70771_an - value) {
         target.field_70172_ad = 0;
      }

      return damage;
   }
}

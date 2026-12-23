package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.boss.enderdragon.EnderDragonPart;
import net.minecraft.world.damagesource.DamageSource;

public class DamagePropertyCooldown extends DamageProperty<Integer> {
   public DamagePropertyCooldown() {
      super(JsonType.INTEGER, NBTType.INTEGER);
   }

   @Override
   public int priority() {
      return 1;
   }

   public float pre(Entity target, Entity attacker, Integer value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      if (target instanceof EntityDragonPart && ((EntityDragonPart)target).entityDragonObj instanceof Entity) {
         target = (Entity)((EntityDragonPart)target).entityDragonObj;
      }

      if (value == 0) {
         target.hurtResistantTime = 0;
      } else if (target instanceof LivingEntity && target.hurtResistantTime <= ((LivingEntity)target).maxHurtResistantTime - value) {
         target.hurtResistantTime = 0;
      }

      return damage;
   }
}

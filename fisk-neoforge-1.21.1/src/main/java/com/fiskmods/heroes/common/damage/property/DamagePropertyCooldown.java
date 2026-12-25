package com.fiskmods.heroes.common.damage.property;

/** Port fiel do original 1.7.10 — adaptacoes de plataforma (Entity/LivingEntity/DamageSource 1.21.1). */

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragonPart;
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
      if (target instanceof EnderDragonPart && ((EnderDragonPart)target).parentMob instanceof Entity) {
         target = (Entity)((EnderDragonPart)target).parentMob;
      }

      if (value == 0) {
         target.invulnerableTime = 0;
      } else if (target instanceof LivingEntity && target.invulnerableTime <= ((LivingEntity)target).invulnerableDuration - value) {
         target.invulnerableTime = 0;
      }

      return damage;
   }
}

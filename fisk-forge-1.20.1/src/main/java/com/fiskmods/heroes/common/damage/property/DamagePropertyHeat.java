package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import com.fiskmods.heroes.common.hero.modifier.ModifierMetalSkin;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;

public class DamagePropertyHeat extends DamageProperty<Integer> {
   public DamagePropertyHeat() {
      super(JsonType.INTEGER, NBTType.INTEGER);
   }

   public void post(Entity target, Entity attacker, Integer value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      if (target instanceof LivingEntity) {
         ModifierMetalSkin.applyHeat((LivingEntity)target, e -> value, !hasNotify);
      }
   }
}

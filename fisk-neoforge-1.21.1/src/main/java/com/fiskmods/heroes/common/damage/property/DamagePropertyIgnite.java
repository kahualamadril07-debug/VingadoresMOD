package com.fiskmods.heroes.common.damage.property;

/** Port fiel do original 1.7.10 — adaptacoes de plataforma (Entity/LivingEntity/DamageSource 1.21.1). */

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import com.fiskmods.heroes.util.SHHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;

public class DamagePropertyIgnite extends DamageProperty<Integer> {
   public DamagePropertyIgnite() {
      super(JsonType.INTEGER, NBTType.INTEGER);
   }

   @Override
   public int priority() {
      return 1;
   }

   public void post(Entity target, Entity attacker, Integer value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      if (success) {
         SHHelper.ignite(target, value);
      }
   }
}

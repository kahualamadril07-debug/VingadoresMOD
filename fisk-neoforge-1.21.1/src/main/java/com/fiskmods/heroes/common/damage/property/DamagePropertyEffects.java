package com.fiskmods.heroes.common.damage.property;

/** Port fiel do original 1.7.10 — adaptacoes de plataforma (Entity/LivingEntity/DamageSource 1.21.1). */

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import com.fiskmods.heroes.common.data.effect.EffectContainer;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;

public class DamagePropertyEffects extends DamageProperty<List<EffectContainer>> {
   public DamagePropertyEffects() {
      super(JsonType.EFFECT_LIST, NBTType.EFFECT_LIST);
   }

   public void post(Entity target, Entity attacker, List<EffectContainer> value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      if (success && target instanceof LivingEntity) {
         value.forEach(t -> t.apply((LivingEntity)target));
      }
   }
}

package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import com.fiskmods.heroes.common.data.effect.EffectContainer;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

public class DamagePropertyEffects extends DamageProperty<List<EffectContainer>> {
   public DamagePropertyEffects() {
      super(JsonType.EFFECT_LIST, NBTType.EFFECT_LIST);
   }

   public void post(Entity target, Entity attacker, List<EffectContainer> value, DamageSource source, boolean success, boolean hasNotify, ByteBuf buf) {
      if (success && target instanceof EntityLivingBase) {
         value.forEach(t -> t.apply((EntityLivingBase)target));
      }
   }
}

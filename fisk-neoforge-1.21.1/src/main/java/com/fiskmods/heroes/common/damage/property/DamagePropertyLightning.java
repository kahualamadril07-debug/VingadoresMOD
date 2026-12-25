package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de DamagePropertyLightning (1.7.10): raio no alvo (chance fiel, resistencia ao fogo temporaria — fiel). */
public class DamagePropertyLightning extends DamageProperty<Float> {
   public DamagePropertyLightning() {
      super(JsonType.FLOAT, NBTType.FLOAT);
   }

   @Override
   public int priority() {
      return -1;
   }

   public float pre(Entity target, Entity attacker, Float value, DamageSource source, float damage, boolean hasNotify, ByteBuf buf) {
      if (Math.random() < value.floatValue() && target instanceof LivingEntity) {
         LightningBolt lightning = new LightningBolt(net.minecraft.world.entity.EntityType.LIGHTNING_BOLT, target.level());
         lightning.moveTo(0.0, -1024.0, 0.0);
         LivingEntity entity = (LivingEntity)target;
         MobEffectInstance effect = entity.getEffect(MobEffects.FIRE_RESISTANCE);
         boolean flag = target.isOnFire();
         if (effect == null) {
            entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 10));
         }

         if (target.level() instanceof net.minecraft.server.level.ServerLevel sl) { target.thunderHit(sl, lightning); } // fiel: thunderHit

         if (!target.isAlive()) {
            return 0.0F;
         }

         entity.removeEffect(MobEffects.FIRE_RESISTANCE);
         if (effect != null) {
            entity.addEffect(effect);
         }

         if (!flag) {
            target.clearFire();
         }
      }

      return damage;
   }
}

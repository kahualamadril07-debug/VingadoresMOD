package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.effect.EntityLightningBolt;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraftforge.event.ForgeEventFactory;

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
         LightningBolt lightning = new LightningBolt(target.worldObj, 0.0, -1024.0, 0.0);
         LivingEntity entity = (LivingEntity)target;
         MobEffectInstance effect = entity.getActivePotionEffect(MobEffect.fireResistance);
         boolean flag = target.isBurning();
         if (effect == null) {
            entity.addPotionEffect(new MobEffectInstance(MobEffect.fireResistance.id, 10));
         }

         if (!ForgeEventFactory.onEntityStruckByLightning(target, lightning)) {
            target.onStruckByLightning(lightning);
         }

         if (target.isDead) {
            return 0.0F;
         }

         entity.removePotionEffect(MobEffect.fireResistance.id);
         if (effect != null) {
            entity.addPotionEffect(effect);
         }

         if (!flag) {
            target.extinguish();
         }
      }

      return damage;
   }
}

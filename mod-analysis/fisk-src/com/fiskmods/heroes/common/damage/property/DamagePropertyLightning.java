package com.fiskmods.heroes.common.damage.property;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.client.pack.json.NBTType;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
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
      if (Math.random() < value.floatValue() && target instanceof EntityLivingBase) {
         EntityLightningBolt lightning = new EntityLightningBolt(target.field_70170_p, 0.0, -1024.0, 0.0);
         EntityLivingBase entity = (EntityLivingBase)target;
         PotionEffect effect = entity.func_70660_b(Potion.field_76426_n);
         boolean flag = target.func_70027_ad();
         if (effect == null) {
            entity.func_70690_d(new PotionEffect(Potion.field_76426_n.field_76415_H, 10));
         }

         if (!ForgeEventFactory.onEntityStruckByLightning(target, lightning)) {
            target.func_70077_a(lightning);
         }

         if (target.field_70128_L) {
            return 0.0F;
         }

         entity.func_82170_o(Potion.field_76426_n.field_76415_H);
         if (effect != null) {
            entity.func_70690_d(effect);
         }

         if (!flag) {
            target.func_70066_B();
         }
      }

      return damage;
   }
}

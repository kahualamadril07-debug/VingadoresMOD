package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityHanging;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;

public class ModifierFireWeakness extends Modifier {
   public ModifierFireWeakness() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled && !entity.field_70170_p.field_72995_K) {
         boolean flag = entity.func_70027_ad();
         float radius;
         if (!flag && (radius = entry.get(PowerProperty.RADIUS)) > 0.0F) {
            AxisAlignedBB aabb = entity.field_70121_D.func_72314_b(radius, radius, radius);
            flag = entity.field_70170_p.func_147470_e(aabb);
            if (!flag) {
               for (Entity target : entity.field_70170_p.func_82733_a(Entity.class, aabb, IEntitySelector.field_94557_a)) {
                  if (target.func_70027_ad() && !(target instanceof EntityHanging)) {
                     flag = true;
                     break;
                  }
               }
            }
         }

         if (flag) {
            int duration = entry.get(PowerProperty.DURATION);
            if (duration > 0) {
               if (!entity.func_70644_a(Potion.field_76431_k)) {
                  entry.dispatchSoundAtEntity(entity, SoundTrigger.INFLICT);
               }

               entity.func_70690_d(new PotionEffect(Potion.field_76431_k.field_76415_H, duration, 0));
               entity.func_70690_d(new PotionEffect(Potion.field_76421_d.field_76415_H, duration, 3));
               entity.func_70690_d(new PotionEffect(Potion.field_76437_t.field_76415_H, duration, 2));
            }
         }
      }
   }

   @Override
   public float damageReduction(EntityLivingBase entity, Hero hero, ModifierEntry entry, DamageSource source, float reduction) {
      return source.func_76347_k() ? reduction / 2.0F : reduction;
   }
}

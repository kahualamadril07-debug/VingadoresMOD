package com.fiskmods.heroes.common.data.var;

import com.fiskmods.fisktag.common.item.ItemFTWeapon;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import java.util.Optional;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;

public class DataVarAiming extends DataVar<Boolean> {
   public DataVarAiming(Boolean defaultValue, SoundTrigger[] triggers) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value, triggers));
   }

   private static void onValueChanged(Entity entity, Boolean prev, Boolean value, SoundTrigger[] triggers) {
      if (entity.worldObj.isRemote && entity instanceof LivingEntity) {
         SoundTrigger trigger = triggers[value ? 0 : 1];
         if (trigger == null) {
            return;
         }

         Hero hero = HeroTracker.get(entity);
         if (hero != null && hero.getDispatcher() != null) {
            hero.dispatchSoundAtEntity((LivingEntity)entity, trigger);
         }

         if (entity instanceof LivingEntity) {
            Optional.ofNullable(((LivingEntity)entity).getHeldItem()).map(ItemFTWeapon::get).ifPresent(t -> t.dispatchSoundAtEntity(entity, trigger));
         }
      }
   }
}

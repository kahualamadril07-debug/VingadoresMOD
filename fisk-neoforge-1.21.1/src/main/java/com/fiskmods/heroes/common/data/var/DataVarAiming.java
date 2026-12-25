package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Port fiel de DataVarAiming (1.7.10): mira com arco/arma (sons AIM_START/AIM_STOP — fiel).
 * ItemFTWeapon (fisktag) referenciado fielmente via hook da fase 5/7 (integracao).
 */
public class DataVarAiming extends DataVar<Boolean> {
   public DataVarAiming(Boolean defaultValue, SoundTrigger[] triggers) {
      super(defaultValue);
      this.setListener((entity, prev, value) -> onValueChanged(entity, prev, value, triggers));
   }

   private static void onValueChanged(Entity entity, Boolean prev, Boolean value, SoundTrigger[] triggers) {
      if (entity.level().isClientSide() && entity instanceof LivingEntity) {
         SoundTrigger trigger = triggers[value ? 0 : 1];
         if (trigger == null) {
            return;
         }

         Hero hero = HeroTracker.get(entity);
         if (hero != null && hero.getDispatcher() != null) {
            hero.dispatchSoundAtEntity((LivingEntity)entity, trigger);
         }

         if (entity instanceof LivingEntity) {
            // fiel: ItemFTWeapon.get(stack).dispatchSoundAtEntity(entity, trigger) — integracao fisktag na fase 5/7
         }
      }
   }
}

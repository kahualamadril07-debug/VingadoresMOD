package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierThorns (1.7.10): espinhos — lógica original integral. */
public class ModifierThorns extends Modifier {
   public ModifierThorns() {
      this.setFormatting("power.property.generic.percent", PowerProperty.FACTOR, t -> String.format("%.1f", t * 100.0F));
   }

   @Override
   public float damageTaken(
      LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (FiskServerUtils.isMeleeDamage(source) && attacker != null) {
         DamageProfile profile = entry.get(PowerProperty.DAMAGE_PROFILE);
         profile.apply(
            attacker, entity, ModDamageSources.THORNS.apply(entity), Math.max(originalAmount * entry.get(PowerProperty.FACTOR), 1.0F) / profile.damage(), false
         );
         if (!entity.level().isClientSide()) {
            entry.dispatchSoundAtEntity(attacker, SoundTrigger.APPLY);
         }
      }

      return amount;
   }
}

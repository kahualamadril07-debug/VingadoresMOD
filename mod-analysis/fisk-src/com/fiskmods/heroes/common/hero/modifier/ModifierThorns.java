package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;

public class ModifierThorns extends Modifier {
   public ModifierThorns() {
      this.setFormatting("power.property.generic.percent", PowerProperty.FACTOR, t -> ItemStack.field_111284_a.format(t * 100.0F));
   }

   @Override
   public float damageTaken(
      EntityLivingBase entity, EntityLivingBase attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (FiskServerUtils.isMeleeDamage(source)) {
         DamageProfile profile = entry.get(PowerProperty.DAMAGE_PROFILE);
         profile.apply(
            attacker, entity, ModDamageSources.THORNS.apply(entity), Math.max(originalAmount * entry.get(PowerProperty.FACTOR), 1.0F) / profile.damage(), false
         );
         if (!entity.field_70170_p.field_72995_K) {
            entry.dispatchSoundAtEntity(attacker, SoundTrigger.APPLY);
         }
      }

      return amount;
   }
}

package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class ModifierFireResistance extends Modifier {
   public ModifierFireResistance() {
      this.setFormatting("power.property.generic.time", PowerProperty.DURATION, t -> ItemStack.field_111284_a.format(t.intValue() / 20.0F));
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         entity.field_70174_ab = entry.get(PowerProperty.DURATION);
      }
   }

   @Override
   public void onRemoved(EntityLivingBase entity, Hero hero, ModifierEntry entry) {
      entity.field_70174_ab = 1;
   }
}

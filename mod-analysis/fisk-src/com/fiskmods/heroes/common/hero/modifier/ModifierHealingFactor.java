package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class ModifierHealingFactor extends Modifier {
   public ModifierHealingFactor() {
      this.setFormatting("power.property.delay", PowerProperty.DELAY, t -> ItemStack.field_111284_a.format(t.intValue() / 20.0F));
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      short s;
      if (phase == Phase.END
         && enabled
         && entity.func_110143_aJ() < entity.func_110138_aP()
         && (s = Vars.TIME_SINCE_DAMAGED.get(entity)) >= entry.get(PowerProperty.DELAY)) {
         entity.func_70691_i(1.0F);
         if (!entity.field_70170_p.field_72995_K && s == entry.get(PowerProperty.DELAY)) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.HEAL);
         }
      }
   }
}

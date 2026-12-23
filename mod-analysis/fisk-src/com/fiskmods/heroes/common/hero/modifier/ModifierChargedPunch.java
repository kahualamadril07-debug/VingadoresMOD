package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;

public class ModifierChargedPunch extends Modifier {
   public static final String KEY = "CHARGED_PUNCH";

   public ModifierChargedPunch() {
      this.setFormatting("power.property.charge_time", PowerProperty.CHARGE_TIME, t -> ItemStack.field_111284_a.format(t.intValue() / 20.0F));
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean flag = Vars.PUNCHMODE.get(entity);
         boolean flag1 = enabled && entity.func_70093_af();
         SHHelper.incr(Vars.PUNCHMODE_TIMER, entity, 5.0F, flag);
         SHHelper.incr(Vars.PUNCH_CHARGE, entity, entry.get(PowerProperty.CHARGE_TIME).intValue(), flag && (flag1 || Vars.PUNCH_CHARGED.get(entity)));
         if (flag1 && Vars.PUNCH_CHARGE.get(entity) >= 1.0F) {
            Vars.PUNCH_CHARGED.set(entity, true);
         }

         if (enabled && entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
            Vars.PUNCHMODE.set(entity, hero.isKeyPressed(entity, "CHARGED_PUNCH")).sync();
         }
      }
   }

   @Override
   public float damageDealt(
      EntityLivingBase entity, EntityLivingBase target, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (!entity.field_70170_p.field_72995_K && Vars.PUNCH_CHARGED.get(entity)) {
         Vars.PUNCH_CHARGED.set(entity, false).sync();
         entry.dispatchSoundAtEntity(entity, SoundTrigger.PUNCH);
      }

      return amount;
   }
}

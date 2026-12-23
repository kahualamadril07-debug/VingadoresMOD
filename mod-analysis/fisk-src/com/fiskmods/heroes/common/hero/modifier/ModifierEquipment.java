package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.equipment.Equipment;
import com.fiskmods.heroes.common.equipment.EquipmentSet;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.util.function.IntConsumer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class ModifierEquipment extends Modifier {
   public static final String KEY = "UTILITY_BELT";
   public static int scrollDirection;
   public static float beltTimer;
   public static float prevBeltTimer;
   public static boolean beltChanged;

   public ModifierEquipment() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity)) {
         int dur = 4;
         prevBeltTimer = beltTimer;
         if (hero.isKeyPressed(entity, "UTILITY_BELT")) {
            if (beltTimer < 1.0F) {
               beltTimer = Math.min(beltTimer + 1.0F / dur, 1.0F);
            }
         } else if (beltTimer > 0.0F) {
            beltTimer = Math.max(beltTimer - 1.0F / dur, 0.0F);
         }

         entry.get(PowerProperty.EQUIPMENT).forEach(Equipment::onUpdate);
      }
   }

   @Override
   public IntConsumer onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry) {
      return hero.isKeyPressed(player, "UTILITY_BELT") ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry, int scroll) {
      int i = EquipmentSet.get(player, hero).size();
      byte b = Vars.UTILITY_BELT_TYPE.get(player);
      b = (byte)(b + scroll);

      while (b < 0) {
         b = (byte)(b + i);
      }

      while (b >= i) {
         b = (byte)(b - i);
      }

      scrollDirection = (int)Math.signum(scroll);
      beltChanged = true;
      Vars.UTILITY_BELT_TYPE.set(player, b).sync();
      entry.dispatchSoundAtEntity(player, SoundTrigger.SWITCH);
      entry.get(PowerProperty.EQUIPMENT).getActive(player).dispatchSoundAtEntity(player, SoundTrigger.SWITCH);
   }
}

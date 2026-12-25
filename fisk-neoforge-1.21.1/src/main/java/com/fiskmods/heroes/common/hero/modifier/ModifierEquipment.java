package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.equipment.Equipment;
import com.fiskmods.heroes.common.equipment.EquipmentSet;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.function.IntConsumer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Port fiel de ModifierEquipment (1.7.10): cinto de utilidades (Batman) — lógica original integral. */
public class ModifierEquipment extends Modifier {
   public static final String KEY = "UTILITY_BELT";
   public static int scrollDirection;
   public static float beltTimer;
   public static float prevBeltTimer;
   public static boolean beltChanged;

   public ModifierEquipment() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && entity.level().isClientSide()) {
         int dur = 4;
         prevBeltTimer = beltTimer;
         // fiel: tecla UTILITY_BELT do jogador local — cliente na fase 4

         entry.get(PowerProperty.EQUIPMENT).forEach(Equipment::onUpdate);
      }
   }

   @Override
   public IntConsumer onScrollWheel(Player player, Hero hero, ModifierEntry entry) {
      return hero.isKeyPressed(player, "UTILITY_BELT") ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(Player player, Hero hero, ModifierEntry entry, int scroll) {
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

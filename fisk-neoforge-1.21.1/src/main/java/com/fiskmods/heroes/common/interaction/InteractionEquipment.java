package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.equipment.Equipment;
import com.fiskmods.heroes.common.equipment.EquipmentSet;
import com.fiskmods.heroes.common.equipment.IWebGadget;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import net.minecraft.world.entity.player.Player;

/** Port fiel de InteractionEquipment (1.7.10): uso do equipamento do cinto de utilidades. */
public class InteractionEquipment extends InteractionBase {
   public InteractionEquipment() {
      super(InteractionType.RIGHT_CLICK);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getMainHandItem().isEmpty() && Equipment.get(player, hero) != null && Equipment.get(player, hero).equipmentType.canUse();
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return Equipment.get(player, hero) != null && Equipment.get(player, hero).usesRemaining > 0;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.EQUIPMENT)) != null) {
            EquipmentSet set = e.get(PowerProperty.EQUIPMENT);
            Equipment equipment = set.getActive(sender);
            equipment.onUsed(sender);
            equipment.doUseAnimation(sender);
            equipment.dispatchSoundAtEntity(sender, SoundTrigger.USE);
            e.dispatchSoundAtEntity(sender, SoundTrigger.USE);
         }
      } else {
         Equipment equipment = Equipment.get(sender, HeroTracker.get(sender));
         if (equipment != null) {
            equipment.onUsed(sender);
            equipment.doUseAnimation(sender);
            if (sender == clientPlayer) {
               equipment.triggerCooldown();
            }
         }
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return Equipment.get(player, HeroTracker.get(player)) instanceof IWebGadget
         ? new TargetPoint(player.level().dimension().hashCode(), player.getX(), player.getY(), player.getZ(), 128.0)
         : TARGET_NONE;
   }
}

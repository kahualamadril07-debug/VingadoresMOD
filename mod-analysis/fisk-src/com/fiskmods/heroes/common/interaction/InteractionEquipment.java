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
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;

public class InteractionEquipment extends InteractionBase {
   public InteractionEquipment() {
      super(InteractionType.RIGHT_CLICK);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return player.func_70694_bm() == null && Equipment.get(player, hero).equipmentType.canUse();
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return Equipment.get(player, hero).usesRemaining > 0;
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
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
         equipment.onUsed(sender);
         equipment.doUseAnimation(sender);
         if (sender == clientPlayer) {
            equipment.triggerCooldown();
         }
      }
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return Equipment.get(player, HeroTracker.get(player)) instanceof IWebGadget
         ? new TargetPoint(player.field_71093_bK, player.field_70165_t, player.field_70163_u, player.field_70161_v, 128.0)
         : TARGET_NONE;
   }
}

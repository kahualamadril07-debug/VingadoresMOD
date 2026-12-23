package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.equipment.EquipmentType;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierEquipment;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;

public class KeyReleaseEquipment extends KeyReleaseBase {
   public KeyReleaseEquipment() {
      this.requireModifier(Modifier.EQUIPMENT);
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      boolean flag = !ModifierEquipment.beltChanged && super.clientRequirements(player, hero, info);
      ModifierEquipment.beltChanged = false;
      return flag;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(EntityPlayer player, Hero hero) {
      return hero.getKey(player, "UTILITY_BELT");
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      byte b = Vars.UTILITY_BELT_TYPE.get(sender);
      Vars.PREV_UTILITY_BELT_TYPE.clamp(sender, (byte)0, (byte)EquipmentType.REGISTRY.func_148742_b().size());
      if (b < 0) {
         Vars.UTILITY_BELT_TYPE.set(sender, Vars.PREV_UTILITY_BELT_TYPE.get(sender));
      } else {
         Vars.PREV_UTILITY_BELT_TYPE.set(sender, b);
         Vars.UTILITY_BELT_TYPE.set(sender, (byte)-1);
      }

      if (side.isClient() && sender == clientPlayer) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.EQUIPMENT)) != null) {
            e.dispatchSoundAtEntity(sender, SoundTrigger.SWITCH);
            e.get(PowerProperty.EQUIPMENT).getActive(sender).dispatchSoundAtEntity(sender, SoundTrigger.SWITCH);
         }
      }
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_ALL;
   }
}

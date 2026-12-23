package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityTentacle;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierTentacles;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;

public class KeyReleaseTentacleStrike extends KeyReleaseBase {
   public static final String KEY = "TENTACLE_STRIKE";

   public KeyReleaseTentacleStrike() {
      this.requireModifier(Modifier.TENTACLES);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return Vars.TENTACLES.get(player) != null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(EntityPlayer player, Hero hero) {
      return hero.getKey(player, "TENTACLE_STRIKE");
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         ModifierTentacles.forEach(sender, Vars.TENTACLES.get(sender), EntityTentacle::isStriking, EntityTentacle::finishStrike);
      }
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }
}

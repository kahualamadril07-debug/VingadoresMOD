package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.common.network.Side;
import net.minecraft.world.level.entity.player.Player;

public class KeyPressShadowForm extends KeyPressToggleOptional {
   public KeyPressShadowForm() {
      super(com.fiskmods.heroes.common.hero.modifier.Modifier.SHADOWFORM, "SHADOWFORM", Vars.SHADOWFORM);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      float f = Vars.SHADOWFORM_TIMER.get(player);
      return f == 0.0F || f == 1.0F;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         Vars.SHADOWFORM.set(sender, !Vars.SHADOWFORM.get(sender)).sync();
         SHClientUtils.reloadRenderers();
      }
   }
}

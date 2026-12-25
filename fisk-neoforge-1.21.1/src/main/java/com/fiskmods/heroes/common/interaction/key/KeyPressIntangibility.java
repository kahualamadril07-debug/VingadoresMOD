package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.common.util.Side;
import net.minecraft.world.entity.player.Player;

/** Port fiel de KeyPressIntangibility (1.7.10): intangibilidade (renderers recarregados). */
public class KeyPressIntangibility extends KeyPressToggleOptional {
   public KeyPressIntangibility() {
      super(com.fiskmods.heroes.common.hero.modifier.Modifier.INTANGIBILITY, "INTANGIBILITY", Vars.INTANGIBLE);
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         Vars.INTANGIBLE.set(sender, !Vars.INTANGIBLE.get(sender)).sync();
         SHClientUtils.reloadRenderers();
      }
   }
}

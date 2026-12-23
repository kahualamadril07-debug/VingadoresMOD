package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.util.SHClientUtils;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;

public class KeyPressIntangibility extends KeyPressToggleOptional {
   public KeyPressIntangibility() {
      super(com.fiskmods.heroes.common.hero.modifier.Modifier.INTANGIBILITY, "INTANGIBILITY", Vars.INTANGIBLE);
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         Vars.INTANGIBLE.set(sender, !Vars.INTANGIBLE.get(sender)).sync();
         SHClientUtils.reloadRenderers();
      }
   }
}

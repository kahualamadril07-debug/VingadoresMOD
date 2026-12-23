package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.util.SHClientUtils;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;

public class KeyPressShadowForm extends KeyPressToggleOptional {
   public KeyPressShadowForm() {
      super(com.fiskmods.heroes.common.hero.modifier.Modifier.SHADOWFORM, "SHADOWFORM", Vars.SHADOWFORM);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      float f = Vars.SHADOWFORM_TIMER.get(player);
      return f == 0.0F || f == 1.0F;
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         Vars.SHADOWFORM.set(sender, !Vars.SHADOWFORM.get(sender)).sync();
         SHClientUtils.reloadRenderers();
      }
   }
}

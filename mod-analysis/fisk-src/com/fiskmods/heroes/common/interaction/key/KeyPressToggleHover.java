package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.minecraft.entity.player.EntityPlayer;

public class KeyPressToggleHover extends KeyPressToggleOptional {
   public KeyPressToggleHover() {
      super(com.fiskmods.heroes.common.hero.modifier.Modifier.HOVER, "HOVER", Vars.HOVERING);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return !player.field_71075_bZ.field_75100_b && !player.field_70122_E;
   }
}

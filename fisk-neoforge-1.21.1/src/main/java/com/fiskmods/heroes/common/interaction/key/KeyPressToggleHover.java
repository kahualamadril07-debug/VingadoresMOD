package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.minecraft.world.entity.player.Player;

/** Port fiel de KeyPressToggleHover (1.7.10): alternar hover (Modifier.HOVER). */
public class KeyPressToggleHover extends KeyPressToggleOptional {
   public KeyPressToggleHover() {
      super(com.fiskmods.heroes.common.hero.modifier.Modifier.HOVER, "HOVER", Vars.HOVERING);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return !player.getAbilities().flying && !player.onGround();
   }
}

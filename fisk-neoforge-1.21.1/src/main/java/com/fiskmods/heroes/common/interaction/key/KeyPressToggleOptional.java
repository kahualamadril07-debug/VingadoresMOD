package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.player.Player;

/** Port fiel de KeyPressToggleOptional (1.7.10): toggle apenas se o modifier for isToggle. */
public class KeyPressToggleOptional extends KeyPressToggle {
   private Modifier Modifier;

   public KeyPressToggleOptional(Modifier modifier, String key, DataVar<Boolean> data) {
      super(modifier, key, data);
      this.Modifier = modifier;
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      return super.clientRequirements(player, hero, info) && hero.getEnabledModifier(player, this.Modifier, PowerProperty.IS_TOGGLE.isValue(true)) != null;
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return super.getKey(player, hero);
   }
}

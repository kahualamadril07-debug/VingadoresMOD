package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.level.entity.player.Player;

public class KeyPressToggle extends KeyPressBase {
   private final String key;
   private final DataVar<Boolean> data;

   public KeyPressToggle(Modifier modifier, String key, DataVar<Boolean> data) {
      this.key = key;
      this.data = data;
      this.requireModifier(modifier);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(Player player, Hero hero) {
      return hero.getKey(player, this.key);
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         this.data.set(sender, !this.data.get(sender)).sync();
      }
   }
}

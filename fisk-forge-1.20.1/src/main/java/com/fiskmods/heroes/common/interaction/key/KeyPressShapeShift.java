package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.player.Player;

public class KeyPressShapeShift extends KeyPressBase {
   public static final String KEY = "SHAPE_SHIFT";

   public KeyPressShapeShift() {
      this.requireModifier(Modifier.SHAPE_SHIFTING);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "SHAPE_SHIFT");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         sender.openGui("fiskheroes", 1, sender.worldObj, 0, 0, 0);
      }
   }
}

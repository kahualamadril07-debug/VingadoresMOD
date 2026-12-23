package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.level.entity.player.Player;

public class KeyPressShapeShift extends KeyPressBase {
   public static final String KEY = "SHAPE_SHIFT";

   public KeyPressShapeShift() {
      this.requireModifier(Modifier.SHAPE_SHIFTING);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(Player player, Hero hero) {
      return hero.getKey(player, "SHAPE_SHIFT");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         sender.openGui("fiskheroes", 1, sender.worldObj, 0, 0, 0);
      }
   }
}

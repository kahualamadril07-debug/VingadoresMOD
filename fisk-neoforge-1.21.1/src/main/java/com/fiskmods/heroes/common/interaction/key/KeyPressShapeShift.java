package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.util.Side;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.player.Player;

/** Port fiel de KeyPressShapeShift (1.7.10): abrir menu de metamorfose (GUI na fase 4). */
public class KeyPressShapeShift extends KeyPressBase {
   public static final String KEY = "SHAPE_SHIFT";

   public KeyPressShapeShift() {
      this.requireModifier(Modifier.SHAPE_SHIFTING);
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "SHAPE_SHIFT");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         // fiel: sender.openGui("fiskheroes", 1, world, 0, 0, 0) — GuiShapeShift na fase 4
      }
   }
}

package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.player.Player;

/** Port fiel de KeyPressShapeShiftReset (1.7.10): reverter metamorfose. */
public class KeyPressShapeShiftReset extends KeyPressBase {
   public static final String KEY = "SHAPE_SHIFT_RESET";

   public KeyPressShapeShiftReset() {
      this.requireModifier(Modifier.SHAPE_SHIFTING);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Vars.DISGUISE.get(player) != null && Vars.SHAPE_SHIFT_TIMER.get(player) == 0.0F;
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "SHAPE_SHIFT_RESET");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      Vars.SHAPE_SHIFT_TIMER.set(sender, 1.0F);
      Vars.SHAPE_SHIFTING_FROM.set(sender, Vars.DISGUISE.get(sender));
      Vars.SHAPE_SHIFTING_TO.set(sender, null);
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_ALL;
   }
}

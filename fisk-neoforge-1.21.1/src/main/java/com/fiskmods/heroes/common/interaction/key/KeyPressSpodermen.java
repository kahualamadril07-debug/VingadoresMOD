package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.keybinds.SHKeyBinding;
import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.Heroes;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de KeyPressSpodermen (1.7.10): easter egg do Spodermen. */
public class KeyPressSpodermen extends KeyPressBase {
   public KeyPressSpodermen() {
      this.setPredicate((e, h) -> h == Heroes.spodermen && Vars.SPODERMEN.get(e));
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public SHKeyBinding getKey(Player player, Hero hero) {
      return SHKeyBinds.ABILITY_1;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         FiskHeroes.proxy.playSound(sender, "spodermen", 1.0F, 1.0F + (sender.getRandom().nextFloat() - sender.getRandom().nextFloat()) * 0.2F);
      }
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

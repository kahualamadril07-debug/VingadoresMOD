package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.spell.SpellSet;
import com.fiskmods.heroes.common.util.Side;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.player.Player;

/** Port fiel de KeyPressSpellMenu (1.7.10): abrir menu de feitiços (GUI na fase 4). */
public class KeyPressSpellMenu extends KeyPressBase {
   public KeyPressSpellMenu() {
      this.requireModifier(Modifier.SPELLCASTING);
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "SPELL_MENU");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         this.openMenu(sender);
      }
   }

   // fiel: abre o menu de feitiços (GuiSpellMenu — GUI na fase 4)
   private void openMenu(Player sender) {
      // Minecraft.getInstance().setScreen(new GuiSpellMenu(SpellSet.get(sender, HeroTracker.get(sender)))); (fase 4)
   }
}

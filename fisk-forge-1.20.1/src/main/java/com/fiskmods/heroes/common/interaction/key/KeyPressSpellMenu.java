package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.gui.GuiSpellMenu;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.spell.SpellSet;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.level.entity.player.Player;

public class KeyPressSpellMenu extends KeyPressBase {
   public KeyPressSpellMenu() {
      this.requireModifier(Modifier.SPELLCASTING);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(Player player, Hero hero) {
      return hero.getKey(player, "SPELL_MENU");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         this.openMenu(sender);
      }
   }

   @SideOnly(Side.CLIENT)
   private void openMenu(Player sender) {
      Minecraft.getMinecraft().displayGuiScreen(new GuiSpellMenu(SpellSet.get(sender, HeroTracker.get(sender))));
   }
}

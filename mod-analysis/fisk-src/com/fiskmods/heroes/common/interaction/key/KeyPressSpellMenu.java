package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.gui.GuiSpellMenu;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.spell.SpellSet;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;

public class KeyPressSpellMenu extends KeyPressBase {
   public KeyPressSpellMenu() {
      this.requireModifier(Modifier.SPELLCASTING);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(EntityPlayer player, Hero hero) {
      return hero.getKey(player, "SPELL_MENU");
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         this.openMenu(sender);
      }
   }

   @SideOnly(Side.CLIENT)
   private void openMenu(EntityPlayer sender) {
      Minecraft.func_71410_x().func_147108_a(new GuiSpellMenu(SpellSet.get(sender, HeroTracker.get(sender))));
   }
}

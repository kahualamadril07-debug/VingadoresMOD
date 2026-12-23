package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.keybinds.SHKeyBinding;
import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;

public class KeyPressMaskOpen extends KeyPressBase {
   public KeyPressMaskOpen() {
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return Vars.SUIT_OPEN_TIMER.get(player) == 0 && hero.hasProperty(player, Hero.Property.MASK_TOGGLE);
   }

   @SideOnly(Side.CLIENT)
   public SHKeyBinding getKey(EntityPlayer player, Hero hero) {
      return SHKeyBinds.MASK;
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         HeroIteration iter = HeroTracker.iter(sender);
         if (iter != null && !iter.disableMask) {
            boolean flag = Vars.MASK_OPEN.get(sender);
            int timer = Vars.MASK_OPEN_TIMER.get(sender);
            if (flag ? timer >= iter.maskToggleTicks : timer == 0) {
               Vars.MASK_OPEN.set(sender, !flag).sync();
            }
         }
      }
   }
}

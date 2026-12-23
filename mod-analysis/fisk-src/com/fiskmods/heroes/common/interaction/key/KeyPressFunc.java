package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.network.MessageKeyFuncPress;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;

public class KeyPressFunc extends KeyPressBase {
   public KeyPressFunc() {
      this.setPredicate((e, h) -> h != null && !h.getKeyBindFuncs().isEmpty());
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      for (Entry<String, Predicate<EntityPlayer>> e : hero.getKeyBindFuncs().entrySet()) {
         KeyBinding key;
         if ((key = hero.getKey(player, e.getKey())) != null && key.func_151470_d()) {
            return true;
         }
      }

      return false;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(EntityPlayer player, Hero hero) {
      return null;
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         Hero hero = HeroTracker.get(sender);

         for (Entry<String, Predicate<EntityPlayer>> e : hero.getKeyBindFuncs().entrySet()) {
            KeyBinding key;
            if ((key = hero.getKey(sender, e.getKey())) != null && key.func_151470_d() && e.getValue().test(sender)) {
               SHNetworkManager.wrapper.sendToServer(new MessageKeyFuncPress(sender, e.getKey()));
            }
         }
      }
   }
}

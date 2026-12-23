package com.fiskmods.heroes.client.keybinds;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.level.entity.player.Player;

@SideOnly(Side.CLIENT)
public class KeyBindTranslator {
   public KeyBindTranslator() {
   }

   public static void translate(Player player) {
      Hero hero = HeroTracker.get(player);

      for (SHKeyBinding key : SHKeyBinds.KEY_MAPPINGS) {
         key.suitKeyDescription = key.getKeyDescription();
      }

      if (hero != null) {
         HeroPackLoader.loaded().ifPresent(() -> {
            Map<String, String> mappings = new HashMap<>();
            hero.translateKeys(mappings);

            for (Entry<String, String> e : mappings.entrySet()) {
               KeyBinding keybind = hero.getKey(player, e.getKey());
               if (keybind instanceof SHKeyBinding) {
                  SHKeyBinding keyx = (SHKeyBinding)keybind;
                  keyx.suitKeyDescription = e.getValue();
                  keyx.keyValue = e.getKey();
               }
            }
         });
      }
   }
}

package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.keybinds.SHKeyBinding;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.InteractionBase;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.InteractionType;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.player.Player;

public abstract class KeyReleaseBase extends InteractionBase {
   public KeyReleaseBase(InteractionType... types) {
      super(types);
   }

   public KeyReleaseBase() {
      this(InteractionType.KEY_RELEASE);
   }

   @Override
   public boolean syncWithServer() {
      return false;
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return true;
   }

   @Override
   public boolean clientRequirements(Player player, Hero hero, InteractionInfo info) {
      KeyMapping key;
      return (key = this.getKey(player, hero)) instanceof SHKeyBinding && ((SHKeyBinding)key).keyIndex == info.pressIndex;
   }

   @SideOnly(Side.CLIENT)
   public abstract KeyMapping getKey(Player var1, Hero var2);
}

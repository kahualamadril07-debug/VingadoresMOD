package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.keybinds.SHKeyBinding;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.InteractionBase;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.InteractionType;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.level.entity.player.Player;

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
      KeyBinding key;
      return (key = this.getKey(player, hero)) instanceof SHKeyBinding && ((SHKeyBinding)key).keyIndex == info.pressIndex;
   }

   @SideOnly(Side.CLIENT)
   public abstract KeyBinding getKey(Player var1, Hero var2);
}

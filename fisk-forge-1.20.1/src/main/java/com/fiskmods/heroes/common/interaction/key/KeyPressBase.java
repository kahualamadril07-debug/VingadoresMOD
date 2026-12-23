package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.InteractionBase;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.InteractionType;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.level.entity.player.Player;

public abstract class KeyPressBase extends InteractionBase {
   public KeyPressBase(InteractionType... types) {
      super(types);
   }

   public KeyPressBase() {
      this(InteractionType.KEY_PRESS);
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
      return (key = this.getKey(player, hero)) != null && key.getIsKeyPressed();
   }

   @SideOnly(Side.CLIENT)
   public abstract KeyBinding getKey(Player var1, Hero var2);
}

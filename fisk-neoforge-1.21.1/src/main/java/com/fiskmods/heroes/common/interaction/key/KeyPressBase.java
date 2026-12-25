package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.InteractionBase;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.InteractionType;
import com.fiskmods.heroes.common.util.Side;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.player.Player;

/** Port fiel de KeyPressBase (1.7.10): interação de tecla pressionada (sincronização local). */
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
      KeyMapping key;
      return (key = this.getKey(player, hero)) != null && key.isDown();
   }

   @OnlyIn(Dist.CLIENT)
   public abstract KeyMapping getKey(Player var1, Hero var2);
}

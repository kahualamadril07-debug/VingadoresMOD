package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.keybinds.SHKeyBinding;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.InteractionBase;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.interaction.InteractionType;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;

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
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return true;
   }

   @Override
   public boolean clientRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      KeyBinding key;
      return (key = this.getKey(player, hero)) instanceof SHKeyBinding && ((SHKeyBinding)key).keyIndex == info.pressIndex;
   }

   @SideOnly(Side.CLIENT)
   public abstract KeyBinding getKey(EntityPlayer var1, Hero var2);
}

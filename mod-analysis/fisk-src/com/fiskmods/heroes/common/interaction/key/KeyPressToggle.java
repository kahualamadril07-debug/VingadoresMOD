package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;

public class KeyPressToggle extends KeyPressBase {
   private final String key;
   private final DataVar<Boolean> data;

   public KeyPressToggle(Modifier modifier, String key, DataVar<Boolean> data) {
      this.key = key;
      this.data = data;
      this.requireModifier(modifier);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(EntityPlayer player, Hero hero) {
      return hero.getKey(player, this.key);
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         this.data.set(sender, !this.data.get(sender)).sync();
      }
   }
}

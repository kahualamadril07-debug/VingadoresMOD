package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.keybinds.SHKeyBinding;
import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.Heroes;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;

public class KeyPressSpodermen extends KeyPressBase {
   public KeyPressSpodermen() {
      this.setPredicate((e, h) -> h == Heroes.spodermen && Vars.SPODERMEN.get(e));
   }

   @SideOnly(Side.CLIENT)
   public SHKeyBinding getKey(EntityPlayer player, Hero hero) {
      return SHKeyBinds.ABILITY_1;
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isClient()) {
         FiskHeroes.proxy.playSound(sender, "spodermen", 1.0F, 1.0F + (sender.func_70681_au().nextFloat() - sender.func_70681_au().nextFloat()) * 0.2F);
      }
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_ALL;
   }
}

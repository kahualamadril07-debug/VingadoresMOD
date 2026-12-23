package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.effect.EntityShadowDome;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

public class KeyPressShadowDome extends KeyPressBase {
   public KeyPressShadowDome() {
      this.requireModifier(Modifier.SHADOWDOME);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return Vars.LIGHTSOUT_ID.get(player) > -1;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(EntityPlayer player, Hero hero) {
      return hero.getKey(player, "SHADOWDOME");
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         int id = Vars.LIGHTSOUT_ID.get(sender);
         Entity entity = sender.field_70170_p.func_73045_a(id);
         if (entity instanceof EntityShadowDome && entity.field_70173_aa > 10) {
            ((EntityShadowDome)entity).setDissolving(true);
         }
      }
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo info) {
      return TARGET_NONE;
   }
}

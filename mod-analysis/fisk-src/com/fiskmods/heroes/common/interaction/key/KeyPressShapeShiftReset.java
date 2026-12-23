package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;

public class KeyPressShapeShiftReset extends KeyPressBase {
   public static final String KEY = "SHAPE_SHIFT_RESET";

   public KeyPressShapeShiftReset() {
      this.requireModifier(Modifier.SHAPE_SHIFTING);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return Vars.DISGUISE.get(player) != null && Vars.SHAPE_SHIFT_TIMER.get(player) == 0.0F;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(EntityPlayer player, Hero hero) {
      return hero.getKey(player, "SHAPE_SHIFT_RESET");
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      Vars.SHAPE_SHIFT_TIMER.set(sender, 1.0F);
      Vars.SHAPE_SHIFTING_FROM.set(sender, Vars.DISGUISE.get(sender));
      Vars.SHAPE_SHIFTING_TO.set(sender, null);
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

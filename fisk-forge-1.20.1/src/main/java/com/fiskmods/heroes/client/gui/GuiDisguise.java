package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.server.packs.resources.I18n;

@SideOnly(Side.CLIENT)
public class GuiDisguise extends GuiPickName {
   public GuiDisguise() {
      super(I18n.format("gui.disguise", new Object[0]));
   }

   @Override
   public void onDone(String finalName) {
      if (finalName != null && !finalName.isEmpty()) {
         Vars.SHAPE_SHIFT_TIMER.set(this.mc.thePlayer, 1.0F).sync();
         Vars.SHAPE_SHIFTING_FROM.set(this.mc.thePlayer, Vars.DISGUISE.get(this.mc.thePlayer)).sync();
         Vars.SHAPE_SHIFTING_TO.set(this.mc.thePlayer, finalName).sync();
         if (GuiPickName.recentlyUsed.contains(finalName)) {
            GuiPickName.recentlyUsed.remove(finalName);
         }

         GuiPickName.recentlyUsed.add(finalName);
         if (GuiPickName.recentlyUsed.size() > 10) {
            GuiPickName.recentlyUsed.remove(0);
         }
      }
   }
}

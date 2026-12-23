package com.fiskmods.heroes.client.gui;

import com.fiskmods.heroes.common.data.var.Vars;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.resources.I18n;

@SideOnly(Side.CLIENT)
public class GuiDisguise extends GuiPickName {
   public GuiDisguise() {
      super(I18n.func_135052_a("gui.disguise", new Object[0]));
   }

   @Override
   public void onDone(String finalName) {
      if (finalName != null && !finalName.isEmpty()) {
         Vars.SHAPE_SHIFT_TIMER.set(this.field_146297_k.field_71439_g, 1.0F).sync();
         Vars.SHAPE_SHIFTING_FROM.set(this.field_146297_k.field_71439_g, Vars.DISGUISE.get(this.field_146297_k.field_71439_g)).sync();
         Vars.SHAPE_SHIFTING_TO.set(this.field_146297_k.field_71439_g, finalName).sync();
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

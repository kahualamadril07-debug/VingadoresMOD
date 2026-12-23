package com.fiskmods.heroes.client.gui.heropacks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;

@SideOnly(Side.CLIENT)
public class GuiHeroPackAvailable extends GuiHeroPackList {
   public GuiHeroPackAvailable(Minecraft mc, int x, int y, List list) {
      super(mc, x, y, list);
   }

   @Override
   protected String getHeader() {
      return I18n.func_135052_a("gui.heropacks.available.title", new Object[0]);
   }
}

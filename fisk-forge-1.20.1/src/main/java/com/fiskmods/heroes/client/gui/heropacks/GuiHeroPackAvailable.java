package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.common.compat.I18n;

@SideOnly(Side.CLIENT)
public class GuiHeroPackAvailable extends GuiHeroPackList {
   public GuiHeroPackAvailable(Minecraft mc, int x, int y, List list) {
      super(mc, x, y, list);
   }

   @Override
   protected String getHeader() {
      return I18n.format("gui.heropacks.available.title", new Object[0]);
   }
}

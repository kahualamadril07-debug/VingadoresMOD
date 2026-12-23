package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import net.minecraft.server.packs.resources.I18n;

@SideOnly(Side.CLIENT)
public class GuiHeroPackSelected extends GuiHeroPackList {
   private final GuiScreenHeroPacks parent;

   public GuiHeroPackSelected(GuiScreenHeroPacks parent, int x, int y, List list) {
      super(parent.mc, x, y, list);
      this.parent = parent;
   }

   @Override
   protected String getHeader() {
      return I18n.format("gui.heropacks.selected.title", new Object[0]);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      this.parent.hoveredDomain = null;
      if (mouseY < this.bottom) {
         synchronized (this.list) {
            for (int i = 0; i < this.getSize(); i++) {
               HeroPackListEntry e = this.getListEntry(i);
               String domain = e.packInfo.getDomain();
               if (domain != null && this.parent.selectedDomains.getDuplicates().contains(domain) && this.getSlotIndexFromScreenCoords(mouseX, mouseY) == i) {
                  this.parent.hoveredDomain = domain;
                  break;
               }
            }
         }
      }

      super.drawScreen(mouseX, mouseY, partialTicks);
   }
}

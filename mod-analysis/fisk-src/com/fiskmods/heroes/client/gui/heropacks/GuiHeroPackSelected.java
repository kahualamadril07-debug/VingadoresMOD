package com.fiskmods.heroes.client.gui.heropacks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.resources.I18n;

@SideOnly(Side.CLIENT)
public class GuiHeroPackSelected extends GuiHeroPackList {
   private final GuiScreenHeroPacks parent;

   public GuiHeroPackSelected(GuiScreenHeroPacks parent, int x, int y, List list) {
      super(parent.field_146297_k, x, y, list);
      this.parent = parent;
   }

   @Override
   protected String getHeader() {
      return I18n.func_135052_a("gui.heropacks.selected.title", new Object[0]);
   }

   @Override
   public void func_148128_a(int mouseX, int mouseY, float partialTicks) {
      this.parent.hoveredDomain = null;
      if (mouseY < this.field_148154_c) {
         synchronized (this.list) {
            for (int i = 0; i < this.func_148127_b(); i++) {
               HeroPackListEntry e = this.getListEntry(i);
               String domain = e.packInfo.getDomain();
               if (domain != null && this.parent.selectedDomains.getDuplicates().contains(domain) && this.func_148124_c(mouseX, mouseY) == i) {
                  this.parent.hoveredDomain = domain;
                  break;
               }
            }
         }
      }

      super.func_148128_a(mouseX, mouseY, partialTicks);
   }
}

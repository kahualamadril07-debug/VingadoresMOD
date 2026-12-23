package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.GuiListExtended;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;

@SideOnly(Side.CLIENT)
public abstract class GuiHeroPackList extends GuiListExtended {
   protected final Minecraft mc;
   protected final List list;

   public GuiHeroPackList(Minecraft mc, int x, int y, List list) {
      super(mc, x, y, 32, y - 55 + 4, 36);
      this.mc = mc;
      this.list = list;
      this.field_148163_i = false;
      this.setHasListHeader(true, (int)(mc.fontRendererObj.FONT_HEIGHT * 1.5F));
   }

   protected void drawSlot(int index, int x, int y, int slotHeight, Tessellator tessellator, int mouseX, int mouseY) {
      boolean selected = this.getSlotIndexFromScreenCoords(mouseX, mouseY) == index && mouseY < this.bottom;
      this.getListEntry(index).drawEntry(index, x, y, this.getScrollBarX() - x - 1, slotHeight, tessellator, mouseX, mouseY, selected);
   }

   protected void drawListHeader(int x, int y, Tessellator tessellator) {
      String s = EnumChatFormatting.UNDERLINE.toString() + EnumChatFormatting.BOLD + this.getHeader();
      this.mc
         .fontRendererObj
         .drawString(s, x + this.width / 2 - this.mc.fontRendererObj.getStringWidth(s) / 2, Math.min(this.top + 3, y), 16777215);
   }

   public boolean func_148179_a(int mouseX, int mouseY, int button) {
      synchronized (this.list) {
         return super.func_148179_a(mouseX, mouseY, button);
      }
   }

   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      synchronized (this.list) {
         super.drawScreen(mouseX, mouseY, partialTicks);
      }
   }

   protected abstract String getHeader();

   public List getList() {
      return this.list;
   }

   protected int getSize() {
      return this.getList().size();
   }

   public HeroPackListEntry getListEntry(int index) {
      return (HeroPackListEntry)this.getList().get(index);
   }

   public int getListWidth() {
      return this.width;
   }

   protected int getScrollBarX() {
      return this.right - 6;
   }
}

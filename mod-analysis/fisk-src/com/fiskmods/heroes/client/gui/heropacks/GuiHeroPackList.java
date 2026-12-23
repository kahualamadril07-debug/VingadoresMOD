package com.fiskmods.heroes.client.gui.heropacks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiListExtended;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.EnumChatFormatting;

@SideOnly(Side.CLIENT)
public abstract class GuiHeroPackList extends GuiListExtended {
   protected final Minecraft field_148161_k;
   protected final List list;

   public GuiHeroPackList(Minecraft mc, int x, int y, List list) {
      super(mc, x, y, 32, y - 55 + 4, 36);
      this.field_148161_k = mc;
      this.list = list;
      this.field_148163_i = false;
      this.func_148133_a(true, (int)(mc.field_71466_p.field_78288_b * 1.5F));
   }

   protected void func_148126_a(int index, int x, int y, int slotHeight, Tessellator tessellator, int mouseX, int mouseY) {
      boolean selected = this.func_148124_c(mouseX, mouseY) == index && mouseY < this.field_148154_c;
      this.getListEntry(index).func_148279_a(index, x, y, this.func_148137_d() - x - 1, slotHeight, tessellator, mouseX, mouseY, selected);
   }

   protected void func_148129_a(int x, int y, Tessellator tessellator) {
      String s = EnumChatFormatting.UNDERLINE.toString() + EnumChatFormatting.BOLD + this.getHeader();
      this.field_148161_k
         .field_71466_p
         .func_78276_b(s, x + this.field_148155_a / 2 - this.field_148161_k.field_71466_p.func_78256_a(s) / 2, Math.min(this.field_148153_b + 3, y), 16777215);
   }

   public boolean func_148179_a(int mouseX, int mouseY, int button) {
      synchronized (this.list) {
         return super.func_148179_a(mouseX, mouseY, button);
      }
   }

   public void func_148128_a(int mouseX, int mouseY, float partialTicks) {
      synchronized (this.list) {
         super.func_148128_a(mouseX, mouseY, partialTicks);
      }
   }

   protected abstract String getHeader();

   public List func_148201_l() {
      return this.list;
   }

   protected int func_148127_b() {
      return this.func_148201_l().size();
   }

   public HeroPackListEntry getListEntry(int index) {
      return (HeroPackListEntry)this.func_148201_l().get(index);
   }

   public int func_148139_c() {
      return this.field_148155_a;
   }

   protected int func_148137_d() {
      return this.field_148151_d - 6;
   }
}

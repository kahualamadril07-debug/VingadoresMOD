package com.fiskmods.heroes.client.gui.nodes;

import com.fiskmods.heroes.client.gui.GuiAbstractList;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.List;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiSuitNodeList extends GuiAbstractList<Hero> {
   private final GuiSuitDownload parent;
   private final boolean isInput;

   public GuiSuitNodeList(GuiSuitDownload screen, List<Hero> list, boolean input, int x, int y, int listWidth, int listHeight) {
      super(list, x, y, listWidth, listHeight, 20);
      this.parent = screen;
      this.isInput = input;
   }

   protected void elementClicked(int index, boolean doubleClick) {
      if (index > -1 && this.parent.canMove(this.isInput)) {
         this.parent.move(index, this.isInput);
         this.mc.func_147118_V().func_147682_a(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
      }
   }

   protected boolean isSelected(int index) {
      return this.hoveredIndex == index && this.parent.canMove(this.isInput);
   }

   @Override
   public void drawScreen(int mouseX, int mouseY, float partialTicks) {
      super.drawScreen(mouseX, mouseY, partialTicks);
      if (this.hoveredIndex > -1) {
         int height = this.slotHeight - 4;
         float scroll = SHRenderHelper.interpolate(this.scrollDistance, this.prevScrollDistance);
         float y = this.top + 4 - scroll + this.hoveredIndex * this.slotHeight + this.field_27261_r;
         if (y <= this.bottom && y + height >= this.top) {
            String s = EnumChatFormatting.YELLOW + EnumChatFormatting.BOLD.toString() + (this.isInput ? ">" : "<");
            GL11.glPushMatrix();
            if (!this.parent.canMove(this.isInput)) {
               s = EnumChatFormatting.RED + EnumChatFormatting.BOLD.toString() + "X";
            }

            if (this.isInput) {
               GL11.glTranslatef(this.right + 3, y + 4.0F, 0.0F);
               this.mc.field_71466_p.func_78276_b(s, 0, 0, -1);
            } else {
               GL11.glTranslatef(this.left - 3 - this.mc.field_71466_p.func_78256_a(s), y + 4.0F, 0.0F);
               this.mc.field_71466_p.func_78276_b(s, 0, 0, -1);
            }

            GL11.glPopMatrix();
         }
      }
   }

   protected void drawSlot(int index, int x, int y, int height, Tessellator tessellator) {
      Hero hero = this.entries.get(index);
      if (hero != null) {
         String s = SHFormatHelper.formatHero(hero.getDefault());
         String s1 = this.mc.field_71466_p.func_78269_a(s, this.listWidth - 26 - this.mc.field_71466_p.func_78256_a("..."));
         if (this.mc.field_71466_p.func_78256_a(s) > this.mc.field_71466_p.func_78256_a(s1)) {
            s1 = s1 + "...";
         }

         this.mc.field_71466_p.func_78276_b(s1, this.left + 5, y + 4, 12303291);
         ItemStack stack = hero.getDefault().createArmor(hero.getCorePieceOfSet());
         if (stack != null) {
            SHRenderHelper.setupRenderItemIntoGUI();
            RenderItem.getInstance().func_82406_b(this.mc.field_71466_p, this.mc.func_110434_K(), stack, x - 18, y);
            SHRenderHelper.finishRenderItemIntoGUI();
            GL11.glEnable(3042);
         }
      }
   }
}

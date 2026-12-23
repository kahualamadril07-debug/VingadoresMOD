package com.fiskmods.heroes.client.gui.nodes;

import com.fiskmods.heroes.client.gui.GuiAbstractList;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.List;
import com.fiskmods.heroes.client.compat.PositionedSoundRecord;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.RenderItem;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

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
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.createPositionedSoundRecord(new ResourceLocation("gui.button.press"), 1.0F));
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
               this.mc.fontRendererObj.drawString(s, 0, 0, -1);
            } else {
               GL11.glTranslatef(this.left - 3 - this.mc.fontRendererObj.getStringWidth(s), y + 4.0F, 0.0F);
               this.mc.fontRendererObj.drawString(s, 0, 0, -1);
            }

            GL11.glPopMatrix();
         }
      }
   }

   protected void drawSlot(int index, int x, int y, int height, Tessellator tessellator) {
      Hero hero = this.entries.get(index);
      if (hero != null) {
         String s = SHFormatHelper.formatHero(hero.getDefault());
         String s1 = this.mc.fontRendererObj.trimStringToWidth(s, this.listWidth - 26 - this.mc.fontRendererObj.getStringWidth("..."));
         if (this.mc.fontRendererObj.getStringWidth(s) > this.mc.fontRendererObj.getStringWidth(s1)) {
            s1 = s1 + "...";
         }

         this.mc.fontRendererObj.drawString(s1, this.left + 5, y + 4, 12303291);
         ItemStack stack = hero.getDefault().createArmor(hero.getCorePieceOfSet());
         if (stack != null) {
            SHRenderHelper.setupRenderItemIntoGUI();
            RenderItem.getInstance().renderItemAndEffectIntoGUI(this.mc.fontRendererObj, this.mc.getTextureManager(), stack, x - 18, y);
            SHRenderHelper.finishRenderItemIntoGUI();
            GL11.glEnable(3042);
         }
      }
   }
}

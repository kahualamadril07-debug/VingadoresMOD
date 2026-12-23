package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.container.InventoryQuiver;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.RenderItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementQuiver extends HudElement {
   private final RenderItem renderItem = RenderItem.getInstance();
   private int highlight;
   private ItemStack hightlightStack;
   private InventoryQuiver quiver;

   public HudElementQuiver(Minecraft mc) {
      super(mc);
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.BOSSHEALTH
         && this.quiver != null
         && QuiverHelper.getEquippedQuiver(this.mc.thePlayer) != null
         && this.mc.thePlayer.getHeldItem() != null
         && this.mc.thePlayer.getHeldItem().getItem() == ModItems.compoundBow) {
         int x = SHClientConfig.quiverHotbarAlign.left() ? 0 : width - 22;
         int y = height / 2 - 51;
         int w = 22;
         int h = 102;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3042);
         this.mc.getTextureManager().bindTexture(WIDGETS);
         this.drawTexturedModalRect(x, y, 0, 0, w, h);
         this.drawTexturedModalRect(x - 1, y - 1 + Vars.SELECTED_ARROW.get(this.mc.thePlayer) * 20, 22, 0, 24, 24);
         GL11.glDisable(3042);
         GL11.glEnable(32826);
         RenderHelper.enableGUIStandardItemLighting();

         for (int slot = 0; slot < 5; slot++) {
            ItemStack stack = this.quiver.getStackInSlot(slot);
            if (stack != null) {
               this.renderItem.renderItemAndEffectIntoGUI(this.mc.fontRendererObj, this.mc.getTextureManager(), stack, x + 3, y + 3 + 20 * slot);
               this.renderItem.renderItemOverlayIntoGUI(this.mc.fontRendererObj, this.mc.getTextureManager(), stack, x + 3, y + 3 + 20 * slot);
            }
         }

         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(32826);
         if (this.mc.gameSettings.heldItemTooltips && this.highlight > 0 && this.hightlightStack != null) {
            String name = this.hightlightStack.getDisplayName();
            int opacity = this.highlight * 256 / 10;
            if (opacity > 255) {
               opacity = 255;
            }

            if (opacity > 0) {
               Font font = this.hightlightStack.getItem().getFontRenderer(this.hightlightStack);
               font = font == null ? this.mc.fontRendererObj : font;
               if (font != null) {
                  int x1 = x;
                  if (SHClientConfig.quiverHotbarAlign.left()) {
                     x1 += w + 5;
                  } else {
                     x1 -= 5 + font.getStringWidth(name);
                  }

                  GL11.glEnable(3042);
                  OpenGlHelper.glBlendFunc(770, 771, 1, 0);
                  font.drawStringWithShadow(name, x1, y + 6 + Vars.SELECTED_ARROW.get(this.mc.thePlayer) * 20, 16777215 | opacity << 24);
                  GL11.glDisable(3042);
               }
            }
         }
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.isGamePaused() && QuiverHelper.getEquippedQuiver(this.mc.thePlayer) != null) {
         this.quiver = QuiverHelper.getQuiverInventory(this.mc.thePlayer);
         ItemStack stack = this.quiver.getCurrentArrow();
         if (stack == null) {
            this.highlight = 0;
         } else if (this.hightlightStack != null
            && stack.getItem() == this.hightlightStack.getItem()
            && ItemStack.areItemStackTagsEqual(stack, this.hightlightStack)
            && (stack.isItemStackDamageable() || stack.getMetadata() == this.hightlightStack.getMetadata())) {
            if (this.highlight > 0) {
               this.highlight--;
            }
         } else {
            this.highlight = 40;
         }

         this.hightlightStack = stack;
      }
   }
}

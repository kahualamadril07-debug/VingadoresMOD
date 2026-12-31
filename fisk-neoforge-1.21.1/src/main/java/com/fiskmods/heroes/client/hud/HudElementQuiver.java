package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.container.InventoryQuiver;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

// fiel: HudElementQuiver original (1.7.10) integral — coluna 22x102 da aljava ao lado do hotbar
// (POST BOSSHEALTH, arco composto em mao): moldura WIDGETS + slot selecionado destacado, os 5
// itens via renderItem e o nome da flecha atual em destaque de 40 ticks (updateTick compara
// item+tags+damage como no original: func_77970_a/func_77984_f/func_77960_j).
// NOTA (1.21.1): GL imediato 1.7 (RenderHelper/func_82406_b) vira os helpers da base HudElement
// (bindTexture/blit/setupAlpha + GuiGraphics.renderItem, molde HudElementGunAmmo); o lighting
// de rescale fica a cargo do renderItem moderno; a fonte custom por item (getFontRenderer) sem
// equivalente — mc.font como o fallback do original; areItemStackTagsEqual vira
// isSameItemSameComponents, isItemStackDamageable vira isDamageableItem e os nulls 1.7 de
// slot/flecha vazios viram ItemStack.EMPTY.
public class HudElementQuiver extends HudElement {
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
         && QuiverHelper.getEquippedQuiver(this.mc.player) != null
         && !this.mc.player.getMainHandItem().isEmpty()
         && this.mc.player.getMainHandItem().getItem() == ModItems.compoundBow) {
         int x = SHClientConfig.quiverHotbarAlign.left() ? 0 : width - 22;
         int y = height / 2 - 51;
         int w = 22;
         int h = 102;
         this.glColor(1.0F, 1.0F, 1.0F, 1.0F);
         this.setupAlpha();
         this.bindTexture(WIDGETS);
         this.blit(x, y, 0, 0, w, h);
         this.blit(x - 1, y - 1 + Vars.SELECTED_ARROW.get(this.mc.player) * 20, 22, 0, 24, 24);
         this.finishAlpha();

         for (int slot = 0; slot < 5; slot++) {
            ItemStack stack = this.quiver.getItem(slot);
            if (!stack.isEmpty()) {
               this.graphics.renderItem(stack, x + 3, y + 3 + 20 * slot);
            }
         }

         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         if (this.mc.options.advancedItemTooltips && this.highlight > 0 && this.hightlightStack != null && !this.hightlightStack.isEmpty()) {
            String name = this.hightlightStack.getHoverName().getString();
            int opacity = Math.min(this.highlight * 256 / 10, 255);
            if (opacity > 0) {
               int x1 = x;
               if (SHClientConfig.quiverHotbarAlign.left()) {
                  x1 += w + 5;
               } else {
                  x1 -= 5 + this.stringWidth(name);
               }

               this.setupAlpha();
               this.drawString(name, x1, y + 6 + Vars.SELECTED_ARROW.get(this.mc.player) * 20, 16777215 | opacity << 24);
               this.finishAlpha();
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            }
         }
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused() && QuiverHelper.getEquippedQuiver(this.mc.player) != null) {
         this.quiver = QuiverHelper.getQuiverInventory(this.mc.player);
         ItemStack stack = this.quiver.getCurrentArrow();
         if (stack == null || stack.isEmpty()) {
            this.highlight = 0;
         } else if (this.hightlightStack != null
            && stack.getItem() == this.hightlightStack.getItem()
            && ItemStack.isSameItemSameComponents(stack, this.hightlightStack)
            && (stack.isDamageableItem() || stack.getDamageValue() == this.hightlightStack.getDamageValue())) {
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

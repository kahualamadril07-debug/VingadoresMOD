package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.container.InventoryQuiver;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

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
         && QuiverHelper.getEquippedQuiver(this.mc.field_71439_g) != null
         && this.mc.field_71439_g.func_70694_bm() != null
         && this.mc.field_71439_g.func_70694_bm().func_77973_b() == ModItems.compoundBow) {
         int x = SHClientConfig.quiverHotbarAlign.left() ? 0 : width - 22;
         int y = height / 2 - 51;
         int w = 22;
         int h = 102;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3042);
         this.mc.func_110434_K().func_110577_a(WIDGETS);
         this.func_73729_b(x, y, 0, 0, w, h);
         this.func_73729_b(x - 1, y - 1 + Vars.SELECTED_ARROW.get(this.mc.field_71439_g) * 20, 22, 0, 24, 24);
         GL11.glDisable(3042);
         GL11.glEnable(32826);
         RenderHelper.func_74520_c();

         for (int slot = 0; slot < 5; slot++) {
            ItemStack stack = this.quiver.func_70301_a(slot);
            if (stack != null) {
               this.renderItem.func_82406_b(this.mc.field_71466_p, this.mc.func_110434_K(), stack, x + 3, y + 3 + 20 * slot);
               this.renderItem.func_77021_b(this.mc.field_71466_p, this.mc.func_110434_K(), stack, x + 3, y + 3 + 20 * slot);
            }
         }

         RenderHelper.func_74518_a();
         GL11.glDisable(32826);
         if (this.mc.field_71474_y.field_92117_D && this.highlight > 0 && this.hightlightStack != null) {
            String name = this.hightlightStack.func_82833_r();
            int opacity = this.highlight * 256 / 10;
            if (opacity > 255) {
               opacity = 255;
            }

            if (opacity > 0) {
               FontRenderer font = this.hightlightStack.func_77973_b().getFontRenderer(this.hightlightStack);
               font = font == null ? this.mc.field_71466_p : font;
               if (font != null) {
                  int x1 = x;
                  if (SHClientConfig.quiverHotbarAlign.left()) {
                     x1 += w + 5;
                  } else {
                     x1 -= 5 + font.func_78256_a(name);
                  }

                  GL11.glEnable(3042);
                  OpenGlHelper.func_148821_a(770, 771, 1, 0);
                  font.func_78261_a(name, x1, y + 6 + Vars.SELECTED_ARROW.get(this.mc.field_71439_g) * 20, 16777215 | opacity << 24);
                  GL11.glDisable(3042);
               }
            }
         }
      }
   }

   @Override
   public void updateTick() {
      if (!this.mc.func_147113_T() && QuiverHelper.getEquippedQuiver(this.mc.field_71439_g) != null) {
         this.quiver = QuiverHelper.getQuiverInventory(this.mc.field_71439_g);
         ItemStack stack = this.quiver.getCurrentArrow();
         if (stack == null) {
            this.highlight = 0;
         } else if (this.hightlightStack != null
            && stack.func_77973_b() == this.hightlightStack.func_77973_b()
            && ItemStack.func_77970_a(stack, this.hightlightStack)
            && (stack.func_77984_f() || stack.func_77960_j() == this.hightlightStack.func_77960_j())) {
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

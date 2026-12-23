package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.item.ITachyonCharged;
import com.fiskmods.heroes.common.item.ItemSubatomicBattery;
import com.fiskmods.heroes.common.item.ItemTachyonDevice;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public class RenderItemCharged implements IItemRenderer {
   private static final Minecraft mc = Minecraft.func_71410_x();
   private static final RenderItem renderItem = RenderItem.getInstance();
   private final IItemRenderer wrapped;
   private final RenderItemCharged.ChargeType chargeType;

   private RenderItemCharged(IItemRenderer renderer, RenderItemCharged.ChargeType type) {
      this.wrapped = renderer;
      this.chargeType = type;
   }

   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      return this.wrapped != null && this.wrapped.handleRenderType(item, type) || type == ItemRenderType.INVENTORY && this.chargeType.handleRenderType(item);
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return this.wrapped != null && this.wrapped.shouldUseRenderHelper(type, item, helper) && helper != ItemRendererHelper.INVENTORY_BLOCK;
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      if (this.wrapped != null && this.wrapped.handleRenderType(item, type)) {
         GL11.glPushMatrix();
         if (type == ItemRenderType.INVENTORY) {
            if (this.wrapped.shouldUseRenderHelper(type, item, ItemRendererHelper.INVENTORY_BLOCK)) {
               GL11.glTranslatef(-2.0F, 3.0F, 0.0F);
               GL11.glScalef(10.0F, 10.0F, 10.0F);
               GL11.glTranslatef(1.0F, 0.5F, 1.0F);
               GL11.glScalef(1.0F, 1.0F, -1.0F);
               GL11.glRotatef(210.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
               GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            }

            GL11.glEnable(2896);
            this.wrapped.renderItem(type, item, data);
            GL11.glDisable(2896);
         } else {
            this.wrapped.renderItem(type, item, data);
         }

         GL11.glPopMatrix();
      } else {
         renderItem.renderItemIntoGUI(mc.field_71466_p, mc.func_110434_K(), item, 0, 0, true);
      }

      if (type == ItemRenderType.INVENTORY && this.chargeType.handleRenderType(item)) {
         float filled = this.chargeType.getChargeAmount(item);
         int y = 13;
         if (item.func_77973_b().showDurabilityBar(item)) {
            y -= 2;
         }

         GL11.glDisable(2896);
         GL11.glDisable(2929);
         GL11.glDisable(3553);
         GL11.glDisable(3008);
         GL11.glShadeModel(7425);
         Tessellator tessellator = Tessellator.field_78398_a;
         tessellator.func_78372_c(0.0F, 0.0F, renderItem.field_77023_b + 300.0F);
         this.renderQuad(tessellator, 2.0F, y, 13.0F, 2.0F, 0);
         this.renderQuad(tessellator, 2.0F, y, 12.0F, 1.0F, this.chargeType.colors[0]);
         this.renderQuad(tessellator, 2.0F, y, filled * 13.0F, 1.0F, this.chargeType.colors[1], this.chargeType.colors[2]);
         tessellator.func_78372_c(0.0F, 0.0F, -(renderItem.field_77023_b + 300.0F));
         GL11.glEnable(3008);
         GL11.glEnable(3553);
         GL11.glEnable(2896);
         GL11.glEnable(2929);
      }
   }

   private void renderQuad(Tessellator tessellator, float x, float y, float width, float height, int color1, int color2) {
      tessellator.func_78382_b();
      tessellator.func_78378_d(color1);
      tessellator.func_78377_a(x, y, 0.0);
      tessellator.func_78377_a(x, y + height, 0.0);
      tessellator.func_78378_d(color2);
      tessellator.func_78377_a(x + width, y + height, 0.0);
      tessellator.func_78377_a(x + width, y, 0.0);
      tessellator.func_78381_a();
   }

   private void renderQuad(Tessellator tessellator, float x, float y, float width, float height, int color) {
      this.renderQuad(tessellator, x, y, width, height, color, color);
   }

   public enum ChargeType {
      TACHYON(3684352, 5329152, 16776960) {
         @Override
         public boolean handleRenderType(ItemStack item) {
            return item.func_77973_b() instanceof ITachyonCharged && ((ITachyonCharged)item.func_77973_b()).renderTachyonBar(item);
         }

         @Override
         public float getChargeAmount(ItemStack item) {
            return (float)ItemTachyonDevice.getCharge(item) / ItemTachyonDevice.getMaxCharge(item);
         }
      },
      SUBATOMIC(9824, 170, 48127) {
         @Override
         public boolean handleRenderType(ItemStack item) {
            return item.func_77973_b() instanceof ItemSubatomicBattery;
         }

         @Override
         public float getChargeAmount(ItemStack item) {
            return Math.min(ItemSubatomicBattery.getCharge(item), 1.0F);
         }
      };

      private final int[] colors = new int[3];

      ChargeType(int background, int primary, int secondary) {
         this.colors[0] = background;
         this.colors[1] = primary;
         this.colors[2] = secondary;
      }

      public final IItemRenderer wrap(IItemRenderer renderer) {
         return new RenderItemCharged(renderer, this);
      }

      public boolean handleRenderType(ItemStack item) {
         return false;
      }

      public float getChargeAmount(ItemStack item) {
         return 0.0F;
      }
   }
}

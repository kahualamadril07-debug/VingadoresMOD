package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.item.ITachyonCharged;
import com.fiskmods.heroes.common.item.ItemSubatomicBattery;
import com.fiskmods.heroes.common.item.ItemTachyonDevice;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.BufferUploader;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemCharged (1.7.10): embrulha outro renderer de item e
 * desenha a barra de carga no inventario (Y=13, ou 11 com barra de
 * durabilidade) para os dispositivos de taquions e a bateria subatomica.
 *
 * <p>NOTA: o helper INVENTORY_BLOCK do wrapper original (reposicionamento
 * GL do modelo no slot) nao tem equivalente no builtin renderer 1.21.1; o
 * renderer embrulhado recebe o contexto GUI ja convertido por guiSetup().</p>
 */
public class RenderItemCharged extends BuiltinItemRenderer {

   private final BuiltinItemRenderer wrapped;
   private final ChargeType chargeType;

   private RenderItemCharged(BuiltinItemRenderer renderer, ChargeType type) {
      this.wrapped = renderer;
      this.chargeType = type;
   }

   @Override
   public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
      if (this.wrapped != null) {
         this.wrapped.renderByItem(stack, context, pose, buffers, light, overlay);
      } else {
         renderSpriteFallback(stack, context, pose, buffers, light, overlay);
      }
      if (kind(context) == Ctx.GUI && this.chargeType.handleRenderType(stack)) {
         float filled = this.chargeType.getChargeAmount(stack);
         int y = 13;
         if (stack.getItem().isBarVisible(stack)) {
            y -= 2;
         }
         pose.pushPose();
         guiSetup(pose);
         renderQuad(pose, 2.0F, y, 1.0F, 13.0F, 2.0F, 0);
         renderQuad(pose, 2.0F, y, 1.0F, 12.0F, this.chargeType.colors[0]);
         renderQuad(pose, 2.0F, y, 1.0F, filled * 13.0F, this.chargeType.colors[1], this.chargeType.colors[2]);
         pose.popPose();
      }
   }

   /** Fiel: renderQuad do original (gradiente horizontal cor1 -> cor2), z=1 a frente do sprite. */
   private void renderQuad(PoseStack pose, float x, float y, float height, float width, int color1, int color2) {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      var matrix = pose.last().pose();
      float z = 1.0F;
      buffer.addVertex(matrix, x, y, z).setColor(color1);
      buffer.addVertex(matrix, x, y + height, z).setColor(color1);
      buffer.addVertex(matrix, x + width, y + height, z).setColor(color2);
      buffer.addVertex(matrix, x + width, y, z).setColor(color2);
      com.mojang.blaze3d.platform.GlStateManager.enableBlend();
      com.mojang.blaze3d.platform.GlStateManager.defaultBlendFunc();
      BufferUploader.drawWithShader(buffer.build());
   }

   private void renderQuad(PoseStack pose, float x, float y, float height, float width, int color) {
      this.renderQuad(pose, x, y, height, width, color, color);
   }

   public enum ChargeType {
      TACHYON(3684352, 5329152, 16776960) {
         @Override
         public boolean handleRenderType(ItemStack item) {
            return item.getItem() instanceof ITachyonCharged charged && charged.renderTachyonBar(item);
         }

         @Override
         public float getChargeAmount(ItemStack item) {
            int max = ItemTachyonDevice.getMaxCharge(item);
            return max <= 0 ? 0.0F : (float)ItemTachyonDevice.getCharge(item) / max;
         }
      },
      SUBATOMIC(9824, 170, 48127) {
         @Override
         public boolean handleRenderType(ItemStack item) {
            return item.getItem() instanceof ItemSubatomicBattery;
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

      public final BuiltinItemRenderer wrap(BuiltinItemRenderer renderer) {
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

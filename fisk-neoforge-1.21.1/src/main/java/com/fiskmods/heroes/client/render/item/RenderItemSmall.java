package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.texture.TextureHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemSmall (1.7.10): itens pequenos (drive de dados e
 * bala) desenhados como caixinha texturizada 3D na mao, com brilho de
 * encantamento roxo quando o stack tem efeito.
 *
 * <p>DRIVE era tratado so em EQUIPPED (terceira pessoa); BULLET em EQUIPPED
 * e EQUIPPED_FIRST_PERSON. Nos demais contextos o Forge desenhava o sprite
 * (fallback aqui). O efeito glint com matriz de textura rolante do original
 * vira uma passada simples com a textura de glint vanilla (NOTA: rolagem
 * da textura adiada).</p>
 */
public enum RenderItemSmall {
   DRIVE(0.75F, -0.5F, 0.0F, 0.0F, false) {
      @Override
      boolean handles(BuiltinItemRenderer.Ctx kind) {
         return kind == BuiltinItemRenderer.Ctx.THIRD_PERSON;
      }
   },
   BULLET(0.5F, -1.0F, 0.0F, 0.0F, true) {
      @Override
      boolean handles(BuiltinItemRenderer.Ctx kind) {
         return kind == BuiltinItemRenderer.Ctx.THIRD_PERSON || kind == BuiltinItemRenderer.Ctx.FIRST_PERSON;
      }
   };

   private final float scale;
   private final float[] offsets;
   private final boolean firstPersonRaised;

   RenderItemSmall(float s, float x, float y, float z, boolean raised) {
      this.scale = s;
      this.offsets = new float[]{x - 0.9375F, y - 0.0625F, z};
      this.firstPersonRaised = raised;
   }

   abstract boolean handles(BuiltinItemRenderer.Ctx kind);

   /** Renderer builtin correspondente (registrado via RegisterClientExtensionsEvent). */
   public BuiltinItemRenderer renderer() {
      RenderItemSmall self = this;
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Ctx kind = kind(context);
            if (!self.handles(kind)) {
               renderSpriteFallback(stack, context, pose, buffers, light, overlay);
               return;
            }
            pose.pushPose();
            compensateHalf(pose);
            // preRender original: DRIVE translate(0.5,0.5,0.5); BULLET idem (0.75 em FP)
            if (self.firstPersonRaised && kind == Ctx.FIRST_PERSON) {
               pose.translate(0.5F, 0.75F, 0.5F);
            } else {
               pose.translate(0.5F, 0.5F, 0.5F);
            }
            pose.translate(0.0F, -0.3F, 0.0F);
            pose.scale(self.scale, self.scale, self.scale);
            rotateDeg(pose, 50.0F, 0.0F, 1.0F, 0.0F);
            rotateDeg(pose, 335.0F, 0.0F, 0.0F, 1.0F);
            pose.translate(self.offsets[0], self.offsets[1], self.offsets[2]);
            ResourceLocation tex = BuiltinItemRenderer.itemTexture(stack);
            drawIconBox(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(tex)), light, overlay, 1.0F, 1.0F, 1.0F, 1.0F);
            if (stack.hasFoil()) {
               // fiel: glint roxo (0.5, 0.25, 0.8) * 0.76 sobre a caixinha
               float f7 = 0.76F;
               drawIconBox(pose, buffers.getBuffer(RenderType.entityTranslucent(TextureHelper.RES_ITEM_GLINT)), light, overlay, 0.5F * f7, 0.25F * f7, 0.8F * f7, 1.0F);
            }
            pose.popPose();
         }
      };
   }

   /** Equivalente a ItemRenderer.func_78439_a: caixa 1x1 de espessura 0.0625 com a textura nas faces. */
   private static void drawIconBox(PoseStack pose, VertexConsumer consumer, int light, int overlay, float r, float g, float b, float a) {
      float d = 0.0625F;
      // face frontal (+Z)
      BuiltinItemRenderer.drawTexturedQuad(pose, consumer, light, overlay, -0.5F, -0.5F, d / 2.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, r, g, b, a);
      // face traseira (-Z, UV espelhado)
      BuiltinItemRenderer.drawTexturedQuad(pose, consumer, light, overlay, 0.5F, -0.5F, -d / 2.0F, -1.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, r, g, b, a);
      // laterais finas amostrando as bordas da textura
      BuiltinItemRenderer.drawTexturedQuad(pose, consumer, light, overlay, -0.5F, -0.5F, -d / 2.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0625F, 1.0F, r, g, b, a);
      BuiltinItemRenderer.drawTexturedQuad(pose, consumer, light, overlay, 0.5F, -0.5F, d / 2.0F, 0.0F, 1.0F, 0.9375F, 0.0F, 1.0F, 1.0F, r, g, b, a);
   }
}

package com.fiskmods.heroes.client.render.item;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import com.mojang.blaze3d.vertex.BufferUploader;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

/**
 * Port fiel da base dos renderers de item do 1.7.10 (IItemRenderer do Forge
 * antigo) para o BuiltinItemRenderer do NeoForge 1.21.1.
 *
 * <p>No 1.7.10 cada renderer implementava IItemRenderer com os tipos
 * EQUIPPED_FIRST_PERSON, EQUIPPED, INVENTORY, ENTITY e EQUIPPED_SUIT; no
 * 1.21.1 o equivalente e o ItemDisplayContext recebido em renderByItem:
 * EQUIPPED_FIRST_PERSON vira FIRST_PERSON_LEFT/RIGHT_HAND, EQUIPPED vira
 * THIRD_PERSON_LEFT/RIGHT_HAND, INVENTORY vira GUI e ENTITY vira FIXED
 * (item dropado). EQUIPPED_SUIT nao tem equivalente builtin (camada de
 * render do jogador, lote hero) e e tratado como no-op com NOTA nos
 * renderers que o usavam.</p>
 *
 * <p>ItemRenderer.render do 1.21.1 aplica o transform do modelo JSON do
 * contexto e depois translate(-0.5, -0.5, -0.5) antes de chamar o renderer
 * customizado. Os transforms originais (que partiam da origem do modelo do
 * 1.7.10) sao compensados com compensateHalf() nos contextos de mao/entidade
 * e com guiSetup() no GUI (conversao do espaco de 16px do slot, origem no
 * canto superior esquerdo com Y para baixo, para o espaco do modelo).</p>
 *
 * <p>O 1.21.1 nao informa o portador do item em renderByItem (o 1.7.10
 * passava a entidade em data[1]). Os renderers usam holder() (jogador local)
 * como aproximacao documentada; a correcao definitiva depende da camada de
 * render do jogador (lote hero).</p>
 */
public abstract class BuiltinItemRenderer extends BlockEntityWithoutLevelRenderer {

   protected BuiltinItemRenderer() {
      super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
   }

   /** Contextos do 1.7.10 agrupados (EQUIPPED_SUIT nao existe no builtin). */
   public enum Ctx {
      GUI,
      FIRST_PERSON,
      THIRD_PERSON,
      ENTITY
   }

   public static Ctx kind(ItemDisplayContext context) {
      return switch (context) {
         case GUI -> Ctx.GUI;
         case FIRST_PERSON_LEFT_HAND, FIRST_PERSON_RIGHT_HAND -> Ctx.FIRST_PERSON;
         case THIRD_PERSON_LEFT_HAND, THIRD_PERSON_RIGHT_HAND -> Ctx.THIRD_PERSON;
         default -> Ctx.ENTITY;
      };
   }

   public static boolean isLeft(ItemDisplayContext context) {
      return context == ItemDisplayContext.FIRST_PERSON_LEFT_HAND || context == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
   }

   /** Equivalente a glRotatef com angulo em graus e eixo arbitrario normalizado. */
   public static void rotateDeg(PoseStack pose, float degrees, float x, float y, float z) {
      float len = (float)Math.sqrt(x * x + y * y + z * z);
      if (len == 0.0F) {
         return;
      }
      float rad = (float)Math.toRadians(degrees);
      float half = rad / 2.0F;
      float s = (float)Math.sin(half);
      pose.mulPose(new Quaternionf((x / len) * s, (y / len) * s, (z / len) * s, (float)Math.cos(half)));
   }

   /** Sequencia de espelhamento do offhand (IDualItemRenderer original, GL11). */
   public static void applyOffhandMirror(PoseStack pose) {
      pose.translate(0.9375F, 0.0625F, 0.0F);
      rotateDeg(pose, -335.0F, 0.0F, 0.0F, 1.0F);
      rotateDeg(pose, -100.0F, 0.0F, 1.0F, 0.0F);
      rotateDeg(pose, -335.0F, 0.0F, 0.0F, 1.0F);
      pose.translate(0.9375F, -0.0625F, 0.0F);
   }

   /**
    * Cancela o translate(-0.5, -0.5, -0.5) que o ItemRenderer aplica antes do
    * renderer customizado, restaurando a origem do modelo do 1.7.10.
    */
   public static void compensateHalf(PoseStack pose) {
      pose.translate(0.5F, 0.5F, 0.5F);
   }

   /**
    * Conversao do espaco GUI do slot (16x16, origem no canto superior
    * esquerdo, Y para baixo, 1 unidade = 1 pixel, como no GL do 1.7.10)
    * para o espaco do modelo recebido em renderByItem no contexto GUI
    * (centro do slot, escala 16, Y invertido, translate(-0.5) ja aplicado).
    * Depois desta sequencia, translate/rotate/scale originais do renderer
    * 1.7.10 podem ser transcritos literalmente.
    */
   public static void guiSetup(PoseStack pose) {
      pose.translate(0.5F, 0.5F, 0.5F);
      pose.scale(1.0F / 16.0F, -1.0F / 16.0F, 1.0F / 16.0F);
      pose.translate(-8.0F, -8.0F, 0.0F);
   }

   /**
    * Helper EQUIPPED_BLOCK do Forge 1.7.10 (o que o jogo aplicava antes de
    * chamar IItemRenderer para itens de bloco no inventario): reposiciona o
    * espaco do slot para unidades de bloco. Usado apos guiSetup() pelos
    * renderers de itens de bloco, que entao transcrevem seus transforms em
    * unidades de bloco como no original.
    */
   public static void blockGuiHelper(PoseStack pose) {
      pose.translate(-2.0F, 3.0F, 0.0F);
      pose.scale(10.0F, 10.0F, 10.0F);
      pose.translate(1.0F, 0.5F, 1.0F);
      pose.scale(1.0F, 1.0F, -1.0F);
      rotateDeg(pose, 210.0F, 1.0F, 0.0F, 0.0F);
      rotateDeg(pose, 45.0F, 0.0F, 1.0F, 0.0F);
      rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
   }

   /** Desenha um tile dummy (item de bloco) com o offset do dispatcher do 1.7.10. */
   protected static void renderTileDummy(net.minecraft.world.level.block.entity.BlockEntity tile, PoseStack pose, MultiBufferSource buffers, int light, int overlay, double x, double y, double z) {
      pose.pushPose();
      pose.translate((float)x, (float)y, (float)z);
      Minecraft.getInstance().getBlockEntityRenderDispatcher().render(tile, 0.0F, pose, buffers);
      pose.popPose();
   }

   /**
    * Portador do item. NOTA (1.21.1): renderByItem nao fornece a entidade
    * portadora (no 1.7.10 vinha em data[1]); usa-se o jogador local como
    * aproximacao ate a camada de render do jogador (lote hero).
    */
   protected static LivingEntity holder() {
      Minecraft mc = Minecraft.getInstance();
      return mc != null ? mc.player : null;
   }

   /** Textura de sprite do item (convencao 1.21.1 textures/item). NOTA: assets dos itens ainda nao foram portados (fase de assets). */
   public static ResourceLocation itemTexture(ItemStack stack) {
      ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
      if (id == null) {
         return ResourceLocation.fromNamespaceAndPath("minecraft", "textures/item/barrier.png");
      }
      return ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "textures/item/" + id.getPath() + ".png");
   }

   /** Quad texturizado simples no plano XY (normal +Z), dimensoes arbitrarias. */
   protected static void drawTexturedQuad(
      PoseStack pose, VertexConsumer consumer, int light, int overlay,
      float x, float y, float z, float w, float h,
      float u0, float v0, float u1, float v1,
      float r, float g, float b, float a
   ) {
      var normal = pose.last();
      consumer.addVertex(pose.last(), x, y + h, z).setColor(r, g, b, a).setUv(u0, v1).setNormal(normal, 0.0F, 0.0F, 1.0F).setLight(light).setOverlay(overlay);
      consumer.addVertex(pose.last(), x + w, y + h, z).setColor(r, g, b, a).setUv(u1, v1).setNormal(normal, 0.0F, 0.0F, 1.0F).setLight(light).setOverlay(overlay);
      consumer.addVertex(pose.last(), x + w, y, z).setColor(r, g, b, a).setUv(u1, v0).setNormal(normal, 0.0F, 0.0F, 1.0F).setLight(light).setOverlay(overlay);
      consumer.addVertex(pose.last(), x, y, z).setColor(r, g, b, a).setUv(u0, v0).setNormal(normal, 0.0F, 0.0F, 1.0F).setLight(light).setOverlay(overlay);
   }

   /**
    * Quad colorido sem textura em desenho imediato (equivalente aos quads
    * Tessellator do original: highlight de inventario, barra de carga,
    * overlay de cooldown). Desenha na hora, fora do MultiBufferSource.
    */
   protected static void drawColorQuad(PoseStack pose, float x, float y, float z, float w, float h, float r, float g, float b, float a) {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
      var matrix = pose.last().pose();
      buffer.addVertex(matrix, x, y, z).setColor(r, g, b, a);
      buffer.addVertex(matrix, x, y + h, z).setColor(r, g, b, a);
      buffer.addVertex(matrix, x + w, y + h, z).setColor(r, g, b, a);
      buffer.addVertex(matrix, x + w, y, z).setColor(r, g, b, a);
      net.minecraft.client.renderer.RenderSystem.enableBlend();
      net.minecraft.client.renderer.RenderSystem.defaultBlendFunc();
      BufferUploader.drawWithShader(buffer.build());
   }

   /** Equivalente a ClientRenderHandler.renderTick do 1.7.10 (partial tick atual). */
   public static float partialTick() {
      return com.fiskmods.heroes.common.event.ClientRenderHandler.renderTick;
   }

   protected static VertexConsumer modelTexture(MultiBufferSource buffers, ResourceLocation texture) {
      return buffers.getBuffer(RenderType.entityCutoutNoCull(texture));
   }

   /**
    * Fallback para contextos em que o renderer original nao tratava o tipo
    * (no 1.7.10 o Forge desenhava o sprite do item). Quad simples com a
    * textura do item; placeholder ate a camada de sprite fina do lote hero.
    */
   protected void renderSpriteFallback(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
      VertexConsumer consumer = modelTexture(buffers, itemTexture(stack));
      if (kind(context) == Ctx.GUI) {
         pose.pushPose();
         guiSetup(pose);
         drawTexturedQuad(pose, consumer, light, overlay, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
         pose.popPose();
      } else {
         drawTexturedQuad(pose, consumer, light, overlay, -0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F, 1.0F);
      }
   }
}

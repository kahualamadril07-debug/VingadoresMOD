package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.client.model.item.ModelArrow;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskSimpleRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de ArrowRenderer (1.7.10): renderizador base da flecha truque.
 * NOTA (1.21.1/lote render/hero): a textura por heroi (HeroRendererJson +
 * HeroEffectArchery.textureArrow e LiveryRenderer.getLivery "ARROW") entra
 * com o lote de trajes — aqui NULL.orElse(TEXTURE) fiel ao original sem
 * efeito de arquearia; o ItemRenderer imediato vira renderStatic NONE.
 */
public class ArrowRenderer extends FiskRegistryEntry<ArrowRenderer> {
   public static final FiskSimpleRegistry<ArrowRenderer> REGISTRY = new FiskSimpleRegistry<>("fiskheroes", "normal");
   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/heroes/arrow/arrow.png");
   protected static final ModelArrow MODEL = new ModelArrow(ModelArrow.createBodyLayer().bakeRoot());
   protected static final Minecraft mc = Minecraft.getInstance();

   public ArrowRenderer() {
   }

   public static void register(String key, ArrowRenderer value) {
      REGISTRY.putObject(key, value);
   }

   public static void register(ArrowType key, ArrowRenderer value) {
      register(ArrowType.getNameForArrow(key), value);
   }

   public static ArrowRenderer get(String key) {
      return REGISTRY.getObject(key);
   }

   public static ArrowRenderer get(ArrowType key) {
      return get(ArrowType.getNameForArrow(key));
   }

   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      TexturePair.NULL.orElse(TexturePair.of(TEXTURE)).render(poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY,
         (BiConsumer<VertexConsumer, Integer>) (consumer, light) -> MODEL.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY, -1));
   }

   public void preRender(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
   }

   // fiel: itemRenderer.func_78443_a(player, stack, 0) do original
   protected static void renderItem(ItemStack stack, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.NONE, packedLight, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, mc.level, 0);
   }
}

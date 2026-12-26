// Port fiel do original 1.7.10 (Fase 6o) - gema flutuante de recompensa sobre a cabeca.
// NOTA (1.21.1): func_82238_cc assumido isCreative (SRG nao resolvido) e
// func_98034_c = (this == outro && spectator), como no ConquestBadgeRenderer;
// ItemRenderer.func_78439_a reconstruido como caixa de icone (padrao F6l);
// icones IIcon viram sprites do atlas de blocos (nomes do registerIcons
// original; tutridium_gem era o icone do item); TextureUtil blur/restore e
// GL_RESCALE_NORMAL omitidos; o passe glint usava a matriz de textura GL
// (sem equivalente) - scroll vira transforms locais da pose e o
// blendFuncSeparate(768,1,1,0) vira aditivo SRC_ALPHA/ONE aproximado.
package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.RewardHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import org.joml.Quaternionf;

public enum RewardGemRenderer implements EquipmentRenderer {
   INSTANCE;

   RewardGemRenderer() {
   }

   @Override
   public boolean test(Player player, HeroIteration iter) {
      return !player.isCreative() && !(player == MC.player && player.isSpectator()) && (RewardHelper.hasRewardClient(player) || RewardHelper.isConquestTop(player));
   }

   @Override
   public float[] getOffset(Player player, HeroIteration iter, ModelBipedMultiLayer model, float partialTicks) {
      return new float[]{-0.5F, -0.25F, 0.0421875F};
   }

   @Override
   public void render(Player player, HeroIteration iter, ModelBipedMultiLayer model, RenderEquipmentEvent event, float partialTicks, PoseStack pose, MultiBufferSource buffers) {
      float f = (float)Math.sin((player.tickCount + partialTicks) / 10.0F) * 0.1F + 0.1F;
      float f1 = (player.tickCount + partialTicks) / 20.0F * (180.0F / (float)Math.PI);
      float yaw = partialTicks == 1.0F ? player.yHeadRot : SHRenderHelper.interpolate(player.yHeadRot, player.yHeadRotO);
      float r = 0.0F;
      float g = 0.0F;
      float b = 0.0F;
      TextureAtlasSprite icon;
      if (RewardHelper.isConquestTop(player)) {
         icon = blockSprite("conquest_top");
         r = 0.25F;
         g = 0.8F;
         b = 0.5F;
      } else if (RewardHelper.isCollaboratorClient(player)) {
         icon = blockSprite("collaborator_gem");
         r = 0.25F;
         g = 0.5F;
         b = 0.8F;
      } else if (RewardHelper.isPatronClient(player)) {
         icon = blockSprite("patreon_gem");
         r = 0.8F;
         g = 0.5F;
         b = 0.25F;
      } else {
         icon = blockSprite("tutridium_gem");
      }

      RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
      pose.translate(
         0.0F,
         f - 0.9F - (player == MC.player && (iter == null || !iter.hero.hasEnabledModifier(player, Modifier.SHAPE_SHIFTING) || Vars.DISGUISE.get(player) == null) ? 0.0F : 0.35F),
         0.0F
      );
      pose.scale(-0.5F, -0.5F, 0.5F);
      pose.mulPose(new Quaternionf().rotateY((float)Math.toRadians((player.tickCount + partialTicks) / 20.0F * (180.0F / (float)Math.PI) + yaw)));
      pose.translate(event.xOffset, event.yOffset, event.zOffset);
      renderIcon(pose, icon, 0.0625F, 1.0F, 1.0F, 1.0F, 1.0F);
      if (RewardHelper.inPatreonClubClient(player)) {
         GlStateManager._depthFunc(514);
         RenderSystem.enableBlend();
         org.lwjgl.opengl.GL11.glBlendFunc(770, 1); // NOTA: blendFuncSeparate(768,1,1,0) original - aditivo aproximado via GL11
         RenderSystem.setShaderTexture(0, TextureHelper.RES_ITEM_GLINT);
         float f7 = 0.76F;
         pose.pushPose();
         float f8 = 0.125F;
         pose.scale(f8, f8, f8);
         float f9 = (float)(System.currentTimeMillis() % 3000L) / 3000.0F * 8.0F;
         pose.translate(f9, 0.0F, 0.0F);
         pose.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(-50.0F)));
         renderIcon(pose, null, 0.0625F, r * f7, g * f7, b * f7, 1.0F, 256.0F, 256.0F, 0.0F, 0.0F, 1.0F, 1.0F);
         pose.popPose();
         pose.pushPose();
         pose.scale(f8, f8, f8);
         f9 = (float)(System.currentTimeMillis() % 4873L) / 4873.0F * 8.0F;
         pose.translate(-f9, 0.0F, 0.0F);
         pose.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(10.0F)));
         renderIcon(pose, null, 0.0625F, r * f7, g * f7, b * f7, 1.0F, 256.0F, 256.0F, 0.0F, 0.0F, 1.0F, 1.0F);
         pose.popPose();
         RenderSystem.disableBlend();
         GlStateManager._depthFunc(515);
      }
   }

   private static TextureAtlasSprite blockSprite(String name) {
      return Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(ResourceLocation.fromNamespaceAndPath("fiskheroes", name));
   }

   // NOTA: ItemRenderer.func_78439_a (1.7) reconstroi a caixa do icone (frente/tras/lados)
   private static void renderIcon(PoseStack pose, TextureAtlasSprite sprite, float depth, float r, float g, float b, float a) {
      if (sprite == null) {
         return;
      }

      renderIcon(pose, sprite, depth, r, g, b, a, sprite.contents().width(), sprite.contents().height(), sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1());
   }

   private static void renderIcon(PoseStack pose, TextureAtlasSprite sprite, float depth, float r, float g, float b, float a, float w, float h, float u0, float v0, float u1, float v1) {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      vertex(buffer, pose, 0.0F, 0.0F, depth, u0, v0, r, g, b, a);
      vertex(buffer, pose, 0.0F, h, depth, u0, v1, r, g, b, a);
      vertex(buffer, pose, w, h, depth, u1, v1, r, g, b, a);
      vertex(buffer, pose, w, 0.0F, depth, u1, v0, r, g, b, a);
      vertex(buffer, pose, 0.0F, 0.0F, -depth, u0, v0, r, g, b, a);
      vertex(buffer, pose, w, 0.0F, -depth, u1, v0, r, g, b, a);
      vertex(buffer, pose, w, h, -depth, u1, v1, r, g, b, a);
      vertex(buffer, pose, 0.0F, h, -depth, u0, v1, r, g, b, a);
      vertex(buffer, pose, 0.0F, 0.0F, depth, u0, v0, r, g, b, a);
      vertex(buffer, pose, 0.0F, 0.0F, -depth, u0, v0, r, g, b, a);
      vertex(buffer, pose, w, 0.0F, -depth, u1, v0, r, g, b, a);
      vertex(buffer, pose, w, 0.0F, depth, u1, v0, r, g, b, a);
      vertex(buffer, pose, w, 0.0F, depth, u1, v0, r, g, b, a);
      vertex(buffer, pose, w, 0.0F, -depth, u1, v0, r, g, b, a);
      vertex(buffer, pose, w, h, -depth, u1, v1, r, g, b, a);
      vertex(buffer, pose, w, h, depth, u1, v1, r, g, b, a);
      vertex(buffer, pose, w, h, depth, u1, v1, r, g, b, a);
      vertex(buffer, pose, w, h, -depth, u1, v1, r, g, b, a);
      vertex(buffer, pose, 0.0F, h, -depth, u0, v1, r, g, b, a);
      vertex(buffer, pose, 0.0F, h, depth, u0, v1, r, g, b, a);
      vertex(buffer, pose, 0.0F, h, depth, u0, v1, r, g, b, a);
      vertex(buffer, pose, 0.0F, h, -depth, u0, v1, r, g, b, a);
      vertex(buffer, pose, 0.0F, 0.0F, -depth, u0, v0, r, g, b, a);
      vertex(buffer, pose, 0.0F, 0.0F, depth, u0, v0, r, g, b, a);
      BufferUploader.drawWithShader(buffer.build());
   }

   private static void vertex(BufferBuilder buffer, PoseStack pose, float x, float y, float z, float u, float v, float r, float g, float b, float a) {
      buffer.addVertex(pose.last().pose(), x, y, z).setColor(r, g, b, a).setUv(u, v);
   }
}

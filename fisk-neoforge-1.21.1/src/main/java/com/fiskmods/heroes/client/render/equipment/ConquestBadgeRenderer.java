// Port fiel do original 1.7.10 (Fase 6o) - badges de ranking de conquista no peito.
// NOTA (1.21.1): func_98034_c(outro) = (this == outro && spectator) com
// entidades display sempre-true nao portadas - so o jogador local em
// spectator suprime; ItemRenderer.func_78439_a reconstruido como caixa de
// icone (frente/tras/lados, padrao F6l); TextureUtil blur/restore e
// GL_RESCALE_NORMAL omitidos; icones IIcon do atlas de blocos viram sprites
// do LOCATION_BLOCKS (nomes do registerIcons original do RewardHelper).
package com.fiskmods.heroes.client.render.equipment;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectChest;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.RewardHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;

public enum ConquestBadgeRenderer implements EquipmentRenderer {
   INSTANCE;

   ConquestBadgeRenderer() {
   }

   @Override
   public boolean test(Player player, HeroIteration iter) {
      return !(player == MC.player && player.isSpectator()) && RewardHelper.hasConquestRanking(player);
   }

   @Override
   public float[] getOffset(Player player, HeroIteration iter, ModelBipedMultiLayer model, float partialTicks) {
      Hero hero = HeroTracker.getHeroFromArmor(player, 2);
      float f = 0.0F;
      if (hero != null) {
         if (!hero.hasEnabledModifier(player, Modifier.SHAPE_SHIFTING) || Vars.DISGUISE.get(player) == null) {
            f = 0.0375F;
         }
      } else if (!player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
         f = 0.0625F;
      }

      return new float[]{0.125F, 0.125F, -0.125F - f};
   }

   @Override
   public void render(Player player, HeroIteration iter, ModelBipedMultiLayer model, RenderEquipmentEvent event, float partialTicks, PoseStack pose, MultiBufferSource buffers) {
      RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
      model.body.translateAndRotate(pose);
      float scale = 0.125F;
      float maxWidth = 4.0F;
      float y = event.yOffset;
      HeroIteration iter2 = HeroTracker.getHeroIterFromArmor(event.player, 2);
      HeroRenderer renderer = HeroRenderer.get(iter2, event.player);
      float extrude = 0.0F;
      float yOffset = 0.0F;
      float z = event.zOffset;
      if (renderer != null && iter2 != null) {
         HeroEffectChest effect = renderer.getEffect(HeroEffectChest.class, player);
         if (effect != null) {
            extrude = effect.getExtrude() / 16.0F;
            yOffset = effect.getYOffset() / 16.0F;
            z -= 0.03F * extrude;
         }
      }

      for (RewardHelper.Ranking ranking : RewardHelper.Ranking.values()) {
         TextureAtlasSprite icon = Minecraft.getInstance()
            .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
            .apply(ResourceLocation.fromNamespaceAndPath("fiskheroes", "conquest_" + ranking.name().toLowerCase(Locale.ROOT)));
         int num = RewardHelper.getConquestRanking(player, ranking) * 1;
         if (num > 0) {
            int o = ranking.ordinal();
            float w = (16.0F - o * o * 1.5F) * 0.125F;
            float h = (9 - o) * 0.125F / 16.0F;
            int maxRow = Math.max((int)Math.floor(4.0F / w), 1);

            while (num > 0) {
               int qty = Math.min(num, maxRow);
               float width = w * qty;
               float z1 = z;
               if (y >= yOffset && y <= yOffset + 0.40625) {
                  z1 -= (float)Math.sin((y - yOffset) * Math.PI * 16.0 / 6.5) * extrude;
               }

               for (int i = 0; i < qty; i++) {
                  float x = event.xOffset + (w * i - (width - w) / 2.0F - 1.0F) / 16.0F;
                  pose.pushPose();
                  pose.translate(x, y, z1);
                  pose.scale(-scale, -scale, scale);
                  pose.translate(-1.0F, -0.5F, 0.0F);
                  renderIcon(pose, icon, 0.0625F);
                  pose.popPose();
               }

               num -= maxRow;
               y += h;
            }
         }
      }
   }

   // NOTA: ItemRenderer.func_78439_a (1.7) reconstroi a caixa do icone (frente/tras/lados) em vez do draw unico
   private static void renderIcon(PoseStack pose, TextureAtlasSprite sprite, float depth) {
      if (sprite == null) {
         return;
      }

      float u0 = sprite.getU0();
      float v0 = sprite.getV0();
      float u1 = sprite.getU1();
      float v1 = sprite.getV1();
      float w = sprite.contents().width();
      float h = sprite.contents().height();
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
      vertex(buffer, pose, 0.0F, 0.0F, depth, u0, v0);
      vertex(buffer, pose, 0.0F, h, depth, u0, v1);
      vertex(buffer, pose, w, h, depth, u1, v1);
      vertex(buffer, pose, w, 0.0F, depth, u1, v0);
      vertex(buffer, pose, 0.0F, 0.0F, -depth, u0, v0);
      vertex(buffer, pose, w, 0.0F, -depth, u1, v0);
      vertex(buffer, pose, w, h, -depth, u1, v1);
      vertex(buffer, pose, 0.0F, h, -depth, u0, v1);
      vertex(buffer, pose, 0.0F, 0.0F, depth, u0, v0);
      vertex(buffer, pose, 0.0F, 0.0F, -depth, u0, v0);
      vertex(buffer, pose, w, 0.0F, -depth, u1, v0);
      vertex(buffer, pose, w, 0.0F, depth, u1, v0);
      vertex(buffer, pose, w, 0.0F, depth, u1, v0);
      vertex(buffer, pose, w, 0.0F, -depth, u1, v0);
      vertex(buffer, pose, w, h, -depth, u1, v1);
      vertex(buffer, pose, w, h, depth, u1, v1);
      vertex(buffer, pose, w, h, depth, u1, v1);
      vertex(buffer, pose, w, h, -depth, u1, v1);
      vertex(buffer, pose, 0.0F, h, -depth, u0, v1);
      vertex(buffer, pose, 0.0F, h, depth, u0, v1);
      vertex(buffer, pose, 0.0F, h, depth, u0, v1);
      vertex(buffer, pose, 0.0F, h, -depth, u0, v1);
      vertex(buffer, pose, 0.0F, 0.0F, -depth, u0, v0);
      vertex(buffer, pose, 0.0F, 0.0F, depth, u0, v0);
      BufferUploader.drawWithShader(buffer.build());
   }

   private static void vertex(BufferBuilder buffer, PoseStack pose, float x, float y, float z, float u, float v) {
      buffer.addVertex(pose.last().pose(), x, y, z).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(u, v);
   }
}

// Port fiel do original 1.7.10 (Fase 6h) - glow colorido sobre o corpo no passe de luzes (1).
// NOTA (1.21.1): a metade vanilla do original (esconder as layer do
// RenderPlayer apos setupRenderLayers) entra com o hook de render do jogador
// (a silhueta vanilla e do MC, nao deste modelo); setLighting/resetLighting
// globais do GL nao existem no pipeline atual — estado via RenderSystem.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public class HeroEffectGlowerlay extends AbstractHeroEffectOverlay {
   protected Vec3 color = SHRenderHelper.WHITE;
   protected FloatData data = FloatData.NULL;

   public HeroEffectGlowerlay() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return pass == 1;
   }

   @Override
   protected void renderBody(
      ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float f5,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      super.renderBody(model, entity, pass, f, f1, f2, f3, f4, f5, pose, consumer, packedLight, packedOverlay, color);
      // NOTA (1.21.1): esconder as layers do modelo vanilla do jogador apos
      // setupRenderLayers e do hook de render do jogador (lote render hooks).
   }

   @Override
   protected void renderArm(
      ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      super.renderArm(model, player, stack, iter, pass, scale, pose, consumer, packedLight, packedOverlay, color);
      // NOTA (1.21.1): idem renderBody (ver acima).
   }

   @Override
   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, Runnable runnable) {
      if (this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 1.0F);
         if (mult > 0.0F) {
            this.bindDefaultTexture(0);
            org.lwjgl.opengl.GL11.glDepthMask(false);
            org.lwjgl.opengl.GL11.glDepthFunc(514); // fiel: GL_LEQUAL
            org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
            SHRenderHelper.setGlColor(this.color, mult);
            runnable.run();
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_TEXTURE_2D);
            org.lwjgl.opengl.GL11.glDepthFunc(515); // fiel: GL_ALWAYS (como no original)
            org.lwjgl.opengl.GL11.glDepthMask(true);
         }
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("color")) {
         this.color = SHRenderHelper.getColorFromHex(JsonHelper.readInt(in, -1));
      } else if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else {
         super.read(in, name, next);
      }
   }
}

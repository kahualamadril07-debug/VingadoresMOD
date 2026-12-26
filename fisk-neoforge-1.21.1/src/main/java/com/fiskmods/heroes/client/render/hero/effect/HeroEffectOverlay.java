// Port fiel do original 1.7.10 (Fase 6h) - overlay texturizado sobre o corpo/braço (mesma silhueta, outra textura).
// NOTA (1.21.1): o runnable do original (re-render GL com a textura bindada)
// vira emissao direta no VertexConsumer do passe (o RenderType/textura e do
// hook externo); push/bind/pop de textura seguem o padrao do Wingsuit.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class HeroEffectOverlay extends HeroEffectJson {
   protected MultiTexture texture = MultiTexture.undefined();
   protected float opacity = 1.0F;
   protected FloatData data = FloatData.NULL;

   public HeroEffectOverlay() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return this.texture.hasTexture(pass);
   }

   @Override
   public void postRenderBody(
      ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.render(
         model, entity, model.getArmorStack(entity), pass, scale,
         () -> model.renderBody(entity, pass, scale, pose, consumer, packedLight, packedOverlay, color)
      );
   }

   @Override
   public void postRenderArm(
      ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.render(model, player, stack, pass, 0.0625F, () -> model.renderArm(player, pass, 0.0625F, pose, consumer, packedLight, packedOverlay, color));
   }

   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale, Runnable runnable) {
      if (this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 1.0F);
         if (mult > 0.0F) {
            float alpha = this.opacity * mult;
            if (alpha < 1.0F) {
               GL11.glDepthMask(false);
               com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
            }

            this.pushTexture();
            this.bindTexture(entity, model.armorSlot, this.texture, pass);
            runnable.run();
            this.popTexture();
            if (alpha < 1.0F) {
               com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glDepthMask(true);
            }
         }
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else if (name.equals("opacity") && next == JsonToken.NUMBER) {
         this.opacity = (float)in.nextDouble();
      } else if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else {
         in.skipValue();
      }
   }
}

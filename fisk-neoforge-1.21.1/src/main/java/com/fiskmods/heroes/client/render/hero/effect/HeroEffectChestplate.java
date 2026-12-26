// Port fiel do original 1.7.10 (Fase 6j) - peitoral extrudado (geometria ShapeRenderer no init).
// NOTA (1.21.1): ShapeRenderer.render recebe PoseStack/VertexConsumer e
// uvScale 1/16 (textura 16x16 do original).
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

public class HeroEffectChestplate extends HeroEffectJson {
   protected ShapeRenderer base;
   protected MultiTexture texture = MultiTexture.undefined();
   protected BodyPart anchor = BodyPart.BODY;

   public HeroEffectChestplate() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return this.texture.hasTexture(pass) || !HeroRenderer.Pass.isTexturePass(pass);
   }

   @Override
   public void postRenderBody(
      ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.render(model, entity, model.getArmorStack(entity), pass, scale, pose, consumer, packedLight, packedOverlay, color);
   }

   @Override
   public void postRenderArm(
      ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.anchor == BodyPart.RIGHT_ARM) {
         this.render(model, player, stack, pass, 0.0625F, pose, consumer, packedLight, packedOverlay, color);
      }
   }

   protected void render(
      ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.base != null && this.conditionals.evaluate(entity)) {
         ModelPart r = this.anchor.getPart(model);
         model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
            this.pushTexture();
            this.bindTexture(entity, stack, this.texture, pass);
            pose.pushPose();
            this.translateToPart(pose, r);
            this.base.render(pose, consumer, scale, 0.0F, 0.0F, 1.0F / 16.0F, 1.0F / 16.0F);
            pose.popPose();
            this.popTexture();
         });
      }
   }

   private void translateToPart(com.mojang.blaze3d.vertex.PoseStack pose, ModelPart r) {
      pose.translate(r.x, r.y, r.z);
      pose.mulPose(new Quaternionf().rotateZ(r.zRot));
      pose.mulPose(new Quaternionf().rotateY(r.yRot));
      pose.mulPose(new Quaternionf().rotateX(r.xRot));
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.BODY);
      } else {
         in.skipValue();
      }
   }

   @Override
   public void init(JsonHeroRenderer json) {
      super.init(json);
      float f = 0.05F;
      float x = 0.0F;
      float y = 1.0F;
      float z = -2.0F;
      float w = 8.0F;
      float h = 5.0F;
      float d = 1.0F;
      float defV = 0.0F;
      float th = h;
      this.base = new ShapeRenderer(16, 16);

      for (int i = 0; i < 2; i++) {
         y -= f;
         z -= f;
         h += f * (h / 12.0F);
         d += f * (d / 8.0F);
         w += f * 2.0F;
         float u = 1.0F;
         float v = defV + 1.0F;
         this.base.startBuildingQuads();
         this.base.addVertex(w / 2.0F, y, z - d, u + 8.0F, v);
         this.base.addVertex(-w / 2.0F, y, z - d, u, v);
         this.base.addVertex(-w / 2.0F, y + h, z - d, u, v + th);
         this.base.addVertex(w / 2.0F, y + h, z - d, u + 8.0F, v + th);
         this.base.build();
         u = 1.0F;
         v = defV;
         this.base.startBuildingQuads();
         this.base.addVertex(w / 2.0F, y, z, u + 8.0F, v);
         this.base.addVertex(-w / 2.0F, y, z, u, v);
         this.base.addVertex(-w / 2.0F, y, z - d, u, v + 1.0F);
         this.base.addVertex(w / 2.0F, y, z - d, u + 8.0F, v + 1.0F);
         this.base.build();
         u = 0.0F;
         v = defV + 1.0F;
         this.base.startBuildingQuads();
         this.base.addVertex(-w / 2.0F, y, z, u, v);
         this.base.addVertex(-w / 2.0F, y + h, z, u, v + th);
         this.base.addVertex(-w / 2.0F, y + h, z - d, u + 1.0F, v + th);
         this.base.addVertex(-w / 2.0F, y, z - d, u + 1.0F, v);
         this.base.build();
         u = 1.0F;
         v = defV + th + 1.0F;
         this.base.startBuildingQuads();
         this.base.addVertex(-w / 2.0F, y + h, z - d, u, v);
         this.base.addVertex(-w / 2.0F, y + h, z, u, v + 1.0F);
         this.base.addVertex(w / 2.0F, y + h, z, u + 8.0F, v + 1.0F);
         this.base.addVertex(w / 2.0F, y + h, z - d, u + 8.0F, v);
         this.base.build();
         u = 9.0F;
         v = defV + 1.0F;
         this.base.startBuildingQuads();
         this.base.addVertex(w / 2.0F, y + h, z - d, u, v + th);
         this.base.addVertex(w / 2.0F, y + h, z, u + 1.0F, v + th);
         this.base.addVertex(w / 2.0F, y, z, u + 1.0F, v);
         this.base.addVertex(w / 2.0F, y, z - d, u, v);
         this.base.build();
         defV += 7.0F;
         f = 0.5F;
         th--;
         h--;
      }
   }
}

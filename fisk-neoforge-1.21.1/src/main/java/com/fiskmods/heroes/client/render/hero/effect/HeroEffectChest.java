// Port fiel do original 1.7.10 (Fase 6j) - peito extrudado + overlay glint (geometria ShapeRenderer no init).
// NOTA (1.21.1): transforms GL viram PoseStack; os glTranslatef(field_82906_o...)
// do original somem (campos sempre 0 / inexistentes no ModelPart — padrao
// F6a TblModelRenderer); field_78800_c/78797_d/78798_e viram x/y/z da peca.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

public class HeroEffectChest extends HeroEffectJson {
   protected float extrude = 0.0F;
   protected float yOffset = 0.0F;
   protected ShapeRenderer[] base;
   protected ShapeRenderer[] overlay;
   protected BodyPart anchor = BodyPart.BODY;

   public HeroEffectChest() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return pass != 1 || this.renderer.getDefaultTexture(1) != null;
   }

   @Override
   public void postRenderBody(
      ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.render(model, entity, pass, scale, pose, consumer, packedLight, packedOverlay, color);
   }

   @Override
   public void postRenderArm(
      ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.anchor == BodyPart.RIGHT_ARM) {
         this.render(model, player, pass, 0.0625F, pose, consumer, packedLight, packedOverlay, color);
      }
   }

   protected void render(
      ModelBipedMultiLayer model, Entity entity, int pass, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.base != null && this.overlay != null && this.conditionals.evaluate(entity)) {
         ModelPart r = this.anchor.getPart(model);
         model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
            int glint = pass == 2 ? 1 : 0;
            float s = 1.1F;
            this.pushTexture();
            this.bindDefaultTexture(pass);
            pose.pushPose();
            GL11.glEnable(2884);
            this.translateToPart(pose, r);
            this.base[glint].render(pose, consumer, scale, 0.0F, 0.0F, 1.0F / 64.0F, 1.0F / 64.0F);
            pose.translate(r.x * scale, r.y * scale, r.z * scale);
            pose.scale(s, s, s);
            pose.translate(-r.x * scale, -r.y * scale, -r.z * scale);
            pose.translate(0.0F, -0.5F * scale, 0.0F);
            this.overlay[glint].render(pose, consumer, scale, 0.0F, 0.0F, 1.0F / 64.0F, 1.0F / 64.0F);
            GL11.glDisable(2884);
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
      if (name.equals("extrude") && next == JsonToken.NUMBER) {
         this.extrude = (float)in.nextDouble();
      } else if (name.equals("offset") && next == JsonToken.NUMBER) {
         this.yOffset = (float)in.nextDouble();
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.BODY);
      } else {
         in.skipValue();
      }
   }

   @Override
   public void init(JsonHeroRenderer json) {
      super.init(json);
      if (this.extrude != 0.0F) {
         this.base = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};
         this.overlay = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};

         for (int glint = 0; glint < 2; glint++) {
            float x = 0.0F;
            float y = this.yOffset;
            float defTexWidth = 6.0F;
            float defTexX = 20.0F + (8.0F - defTexWidth) / 2.0F;
            float defTexY = y + (glint == 1 ? 4 : 20);
            float texHeight = 2.0F;

            for (int layer = 0; layer < 2; layer++) {
               ShapeRenderer renderer = new ShapeRenderer[]{this.base[glint], this.overlay[glint]}[layer];
               float texY = defTexY;
               float texX = defTexX;
               float texWidth = defTexWidth;
               y = this.yOffset;
               if (layer == 1) {
                  texY += 16.0F;
               }

               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F, y, -2.0F, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F, texHeight + y, -2.0F - this.extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F, texHeight + y, -2.0F - this.extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = -(texWidth + defTexWidth) / 2.0F;
               texX = 20.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F - this.extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = (texWidth + defTexWidth) / 2.0F;
               texX = 28.0F - (8.0F - defTexWidth) / 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F - this.extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.build();
               texX = defTexX;
               texWidth = defTexWidth;
               y += 2.0F;
               texY += 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F, y, -2.0F - this.extrude, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F, y, -2.0F - this.extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F, texHeight + y, -2.0F - this.extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F, texHeight + y, -2.0F - this.extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = -(texWidth + defTexWidth) / 2.0F;
               texX = 20.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F - this.extrude, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F - this.extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = (texWidth + defTexWidth) / 2.0F;
               texX = 28.0F - (8.0F - defTexWidth) / 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F - this.extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F - this.extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.build();
               texX = defTexX;
               texWidth = defTexWidth;
               y += 2.0F;
               texY += 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F, y, -2.0F - this.extrude, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F, y, -2.0F - this.extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = -(texWidth + defTexWidth) / 2.0F;
               texX = 20.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F - this.extrude, texWidth + texX, texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = (texWidth + defTexWidth) / 2.0F;
               texX = 28.0F - (8.0F - defTexWidth) / 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F - this.extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.build();
            }
         }
      }
   }

   public float getExtrude() {
      return this.extrude;
   }

   public float getYOffset() {
      return this.yOffset;
   }
}

// Port fiel do original 1.7.10 (Fase 6j) - jetpack do Manta + boosters de chama nas asas.
// NOTA (1.21.1): ModelMantaJetpack bakeado via LayerDefinition; transforms GL
// viram PoseStack (pivot da peca + shape9/10 e shape12/13 dos boosters).
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.ModelMantaJetpack;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

public class HeroEffectMantaJetpack extends AbstractHeroEffectBooster {
   protected static final ModelMantaJetpack MODEL = new ModelMantaJetpack(ModelMantaJetpack.createBodyLayer().bakeRoot());
   protected MultiTexture texture = MultiTexture.undefined();

   public HeroEffectMantaJetpack() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return pass == 1 || !HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass);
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
      if (this.conditionals.evaluate(entity)) {
         ModelPart r = this.anchor.getPart(model);
         model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
            this.pushTexture();
            this.bindTexture(entity, model.armorSlot, this.texture, pass);
            pose.pushPose();
            this.translateToPart(pose, r);
            MODEL.render(pose, consumer, packedLight, packedOverlay, color);
            if (pass == 1) {
               float mult = this.data.get(entity, 0.0F);
               if (mult > 0.0F) {
                  TextureAtlasSprite[] l = this.bindIcons();
                  this.renderBoosters(entity, this.size, mult, scale, (f, f1) -> {
                     pose.pushPose();
                     this.translateToPart(pose, MODEL.shape9);
                     this.translateToPart(pose, MODEL.shape10);
                     pose.translate(0.0F, scale, 0.0F);
                     SHRenderHooks.renderFire(pose, consumer, l[0], l[1], f, f1);
                     pose.popPose();
                     pose.pushPose();
                     this.translateToPart(pose, MODEL.shape12);
                     this.translateToPart(pose, MODEL.shape13);
                     pose.translate(0.0F, scale, 0.0F);
                     SHRenderHooks.renderFire(pose, consumer, l[0], l[1], f, f1);
                     pose.popPose();
                  });
               }
            }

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
      } else {
         super.read(in, name, next);
      }
   }
}

// Port fiel do original 1.7.10 (Fase 6j) - modelo TBL arbitrario ancorado (+mirror/animacoes).
// NOTA (1.21.1): ResourceLocation.parse no lugar do ctor 1.7; render do
// TblModelBase recebe PoseStack/VertexConsumer/light/overlay/cor do pipeline.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.animation.fsk.IAnimation;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatDataArray;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.pack.json.model.ITblModel;
import com.fiskmods.heroes.client.pack.json.model.JsonModel;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

public class HeroEffectModel extends HeroEffectJson {
   private ITblModel tblModel;
   private TblModelBase[] models;
   private List<ModelAnimation> animations;
   protected float opacity = 1.0F;
   protected boolean mirror;
   protected MultiTexture texture = MultiTexture.undefined();
   protected BodyPart anchor = BodyPart.BODY;

   public HeroEffectModel() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return this.models != null && (!HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass));
   }

   @Override
   public void postRenderBody(
      ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.render(model, entity, pass, scale, false, pose, consumer, packedLight, packedOverlay, color);
   }

   @Override
   public void postRenderArm(
      ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.anchor == BodyPart.RIGHT_ARM || this.mirror && this.anchor == BodyPart.LEFT_ARM) {
         this.render(model, player, pass, 0.0625F, true, pose, consumer, packedLight, packedOverlay, color);
      }
   }

   protected void render(
      ModelBipedMultiLayer model, Entity entity, int pass, float scale, boolean hand,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.conditionals.evaluate(entity)) {
         float alpha = 1.0F;
         if (this.opacity < 1.0F) {
            GL11.glDepthMask(false);
            alpha = SHRenderHelper.getAlpha();
            SHRenderHelper.setAlpha(alpha * this.opacity);
         }

         if (this.animations != null) {
            for (TblModelBase m : this.models) {
               this.animations.forEach(t -> t.animation.prime(t.data.get(entity, 0.0F)).apply(m));
            }
         }

         this.pushTexture();
         this.bindTexture(entity, model.armorSlot, this.texture, pass);
         if (!hand && this.mirror && this.anchor == this.anchor.opposite()) {
            ModelPart r = this.anchor.getPart(model);
            model.renderPart(r, scale, 0.0F, pose, consumer, packedLight, packedOverlay, color, () -> {
               pose.pushPose();
               this.translateToPart(pose, r);
               this.models[0].render(pose, consumer, packedLight, packedOverlay, color, scale);
               this.models[1].render(pose, consumer, packedLight, packedOverlay, color, scale);
               pose.popPose();
            });
         } else {
            if (!hand || this.anchor == BodyPart.RIGHT_ARM) {
               ModelPart r = this.anchor.getPart(model);
               model.renderPart(r, scale, 0.0F, pose, consumer, packedLight, packedOverlay, color, () -> {
                  pose.pushPose();
                  this.translateToPart(pose, r);
                  this.models[0].render(pose, consumer, packedLight, packedOverlay, color, scale);
                  pose.popPose();
               });
            }

            if (this.mirror && this.anchor != this.anchor.opposite() && (!hand || this.anchor == BodyPart.LEFT_ARM)) {
               ModelPart r = this.anchor.opposite().getPart(model);
               model.renderPart(r, scale, 0.0F, pose, consumer, packedLight, packedOverlay, color, () -> {
                  pose.pushPose();
                  this.translateToPart(pose, r);
                  this.models[1].render(pose, consumer, packedLight, packedOverlay, color, scale);
                  pose.popPose();
               });
            }
         }

         this.popTexture();
         if (this.opacity < 1.0F) {
            SHRenderHelper.setAlpha(alpha);
            GL11.glDepthMask(true);
         }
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
      } else if (name.equals("modelType") && next == JsonToken.STRING) {
         this.tblModel = JsonModel.read(this.mc.getResourceManager(), ResourceLocation.parse(in.nextString()));
      } else if (name.equals("animations") && next == JsonToken.BEGIN_ARRAY) {
         this.animations = new ArrayList<>();
         in.beginArray();

         while (in.hasNext()) {
            ModelAnimation anim = ModelAnimation.read(in);
            if (anim != null) {
               this.animations.add(anim);
            }
         }

         in.endArray();
      } else if (name.equals("opacity") && next == JsonToken.NUMBER) {
         this.opacity = (float)in.nextDouble();
      } else if (name.equals("mirror") && next == JsonToken.BOOLEAN) {
         this.mirror = in.nextBoolean();
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.BODY);
      } else {
         in.skipValue();
      }
   }

   @Override
   public void init(JsonHeroRenderer json) {
      super.init(json);
      if (this.tblModel != null) {
         if (this.mirror) {
            TblModelBase m1 = this.tblModel.create();
            TblModelBase m2 = this.tblModel.copy().inverted().create();
            this.models = new TblModelBase[]{m1, m2};
         } else {
            this.models = new TblModelBase[]{this.tblModel.create()};
         }
      }

      if (this.models != null && this.animations != null) {
         for (TblModelBase m : this.models) {
            this.animations.forEach(t -> t.animation.setup(m));
         }
      }
   }

   public static class ModelAnimation {
      public final IAnimation animation;
      public final FloatDataArray data;

      public ModelAnimation(IAnimation animation, FloatDataArray data) {
         this.animation = animation;
         this.data = data;
      }

      public static ModelAnimation read(JsonReader in) throws IOException {
         if (in.peek() == JsonToken.BEGIN_OBJECT) {
            IAnimation animation = null;
            FloatDataArray data = null;
            in.beginObject();

            while (in.hasNext()) {
               if (in.peek() == JsonToken.NAME) {
                  String name = in.nextName();
                  if (name.equals("animation") && in.peek() == JsonToken.STRING) {
                     animation = FskAnimation.read(Minecraft.getInstance().getResourceManager(), ResourceLocation.parse(in.nextString()), AnimationType.TBL);
                     continue;
                  }

                  if (name.equals("data")) {
                     data = FloatDataArray.read(in);
                     continue;
                  }
               }

               in.skipValue();
            }

            in.endObject();
            if (animation != null && data != null) {
               return new ModelAnimation(animation, data);
            }
         }

         in.skipValue();
         return null;
      }
   }
}

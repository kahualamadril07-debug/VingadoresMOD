package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.model.ModelSphere;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.fiskmods.heroes.client.render.effect.EffectForcefield;
import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Port fiel de RenderPropForcefield (1.7.10): esfera de forca do heroi.
 * NOTA (1.21.1): a cor vai ao DrawnShape e a matriz de textura do GL vira
 * Matrix3f de UV; Effect.read fiel desde a fase 6h (set(float[],...) do
 * Vector3f vira set(x,y,z); shape int[] via Integer[] generico).
 */
public class RenderPropForcefield extends AbstractRenderPropColor {
   private static final Map<Integer, ModelSphere> MODELS = new HashMap<>();
   private final Vector3f offset = new Vector3f();
   private final Vector3f rotation = new Vector3f();
   private final Vector3f renderScale = new Vector3f();
   private int[] shape = new int[]{36, 18};
   public float opacity = 1.0F;
   private FloatData data;

   public RenderPropForcefield() {
   }

   public HeroRenderProp setOffset(float x, float y, float z) {
      this.offset.set(x, y, z);
      return this;
   }

   public HeroRenderProp setRotation(float x, float y, float z) {
      this.rotation.set(x, y, z);
      return this;
   }

   public HeroRenderProp setScale(float x, float y, float z) {
      this.renderScale.set(x, y, z);
      return this;
   }

   public HeroRenderProp setScale(float scale) {
      return this.setScale(scale, scale, scale);
   }

   // fiel: shape da esfera (anotacoes Accessor do mapper no lote pack/hero)
   public HeroRenderProp setShape(int x, int y) {
      this.shape[0] = x;
      this.shape[1] = y;
      return this;
   }

   // fiel: registro do efeito persistente (hook de tick da prop no lote
   // render/hero; Phase.END do original = tick de cliente pos)
   public void onClientTick(LivingEntity entity, HeroIteration iter, int slot) {
      if (entity.level().isClientSide && (slot < 0 || slot == iter.hero.getCorePieceOfSet()) && this.shouldRender(entity)) {
         EffectRenderHandler.addPersistent(entity, EffectForcefield.INSTANCE);
      }
   }

   public boolean shouldRender(Entity entity) {
      if (this.isActive(entity)) {
         if (this.data != null) {
            this.opacity = this.data.get(entity, 0.0F);
         }

         return this.opacity > 0.0F;
      } else {
         return false;
      }
   }

   public void renderForcefield(PoseStack poseStack, VertexConsumer consumer, Entity entity, float scale) {
      if (this.opacity > 0.0F) {
         poseStack.pushPose();
         poseStack.translate(this.offset.x * scale, this.offset.y * scale, this.offset.z * scale);
         // fiel: SHRenderHelper.applyRotation(rotation, 1, 1, 1) em graus
         if (this.rotation.x != 0.0F) {
            poseStack.mulPose(new Quaternionf().rotateX((float)Math.toRadians(this.rotation.x)));
         }

         if (this.rotation.y != 0.0F) {
            poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(this.rotation.y)));
         }

         if (this.rotation.z != 0.0F) {
            poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(this.rotation.z)));
         }

         // fiel: SHRenderHelper.applyScale(renderScale) se nao-zero
         if (!(this.renderScale.x == 0.0F && this.renderScale.y == 0.0F && this.renderScale.z == 0.0F)) {
            poseStack.scale(this.renderScale.x, this.renderScale.y, this.renderScale.z);
         }

         poseStack.mulPose(new Quaternionf().rotateX((float)Math.PI));
         this.render(poseStack, consumer, entity);
         poseStack.popPose();
      }
   }

   private void render(PoseStack poseStack, VertexConsumer consumer, Entity entity) {
      float ticks = entity.tickCount + ClientRenderHandler.renderTick;
      float[] rgb = this.color.getRGB();
      SHRenderHelper.setGlColor(rgb, this.opacity);
      // fiel: blendFunc(770, 32770); NOTA (1.21.1): o estado quem aplica é a
      // RenderType translucida do efeito (textura RES_ITEM_GLINT)
      com.mojang.blaze3d.systems.RenderSystem.blendFunc(770, 32770);

      for (int i = 0; i < 2; i++) {
         float f1 = ticks * (0.001F + i * 0.003F) * 20.0F;
         float f2 = 0.33333334F;
         // fiel: matriz de textura = escala(1/3) * rotZ(30 - i*60) * translacao(0, f1)
         Matrix3f uvMatrix = new Matrix3f(new org.joml.Matrix4f().scale(f2, f2, 1.0F).rotateZ((float)Math.toRadians(30 - i * 60)).translate(0.0F, f1, 0.0F));
         getModel(this.shape[0], this.shape[1]).render(poseStack, consumer, 1.0F, uvMatrix, rgb[0], rgb[1], rgb[2], this.opacity);
      }
   }

   private static ModelSphere getModel(int equatorSegs, int domeSegs) {
      return MODELS.computeIfAbsent(Objects.hash(equatorSegs, domeSegs), k -> new ModelSphere(1.0F, equatorSegs, domeSegs));
   }

   public static class Effect extends AbstractRenderPropColor.Effect<RenderPropForcefield> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropForcefield();
      }

      @Override
      public void read(JsonReader in, String name, JsonToken next) throws IOException {
         if (name.equals("data")) {
            this.prop.data = FloatData.read(in);
         } else if (next == JsonToken.BEGIN_ARRAY) {
            float[] values;
            switch (name) {
               case "translation", "offset" -> {
                  values = JsonHelper.readArray3f(in);
                  this.prop.offset.set(values[0], values[1], values[2]);
               }
               case "rotation" -> {
                  values = JsonHelper.readArray3f(in);
                  this.prop.rotation.set(values[0], values[1], values[2]);
               }
               case "scale" -> {
                  values = JsonHelper.readArray3f(in);
                  this.prop.renderScale.set(values[0], values[1], values[2]);
               }
               case "shape" -> {
                  Integer[] ints = JsonHelper.readArray(in, new Integer[0], d -> (int)Math.round(d));
                  int[] shape = new int[ints.length];

                  for (int i = 0; i < ints.length; i++) {
                     shape[i] = ints[i];
                  }

                  this.prop.shape = shape;
               }
               default -> in.skipValue();
            }
         } else {
            super.read(in, name, next);
         }
      }
   }
}

package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.model.ModelSphere;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.render.effect.EffectForcefield;
import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import com.fiskmods.heroes.client.compat.util.vector.Point3f;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderPropForcefield extends AbstractRenderPropColor {
   private static final Map<Integer, ModelSphere> MODELS = new HashMap<>();
   private final Point3f offset = new Point3f();
   private final Point3f rotation = new Point3f();
   private final Point3f renderScale = new Point3f();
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

   @Accessor.ParamNames({"x", "y"})
   @Accessor.ParamDescs({"The amount of polygon faces going around the horizontal axis", "The amount of polygon faces going around the vertical axis"})
   @Accessor.Desc("Sets the shape of the forcefield to be rendered.")
   public HeroRenderProp setShape(int x, int y) {
      this.shape[0] = x;
      this.shape[1] = y;
      return this;
   }

   @Override
   void onClientTick(LivingEntity entity, HeroIteration iter, int slot, Phase phase) {
      if (phase == Phase.END && entity.level.isClientSide && (slot < 0 || slot == iter.hero.getCorePieceOfSet()) && this.shouldRender(entity)) {
         EffectRenderHandler.addPersistent(entity, EffectForcefield.INSTANCE);
      }
   }

   @Accessor.Hide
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

   @Accessor.Hide
   public void renderForcefield(Entity entity, float scale) {
      if (this.opacity > 0.0F) {
         GL11.glPushMatrix();
         GL11.glTranslatef(this.offset.x * scale, this.offset.y * scale, this.offset.z * scale);
         SHRenderHelper.applyRotation(this.rotation, 1.0F, 1.0F, 1.0F);
         SHRenderHelper.applyScale(this.renderScale);
         GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         this.render(entity);
         GL11.glPopMatrix();
      }
   }

   private void render(Entity entity) {
      float ticks = entity.tickCount + ClientRenderHandler.renderTick;
      SHRenderHelper.setGlColor(this.color.getRGB(), this.opacity);
      GL11.glBlendFunc(770, 32770);
      Minecraft.getInstance().getTextureManager().bindTexture(TextureHelper.RES_ITEM_GLINT);

      for (int i = 0; i < 2; i++) {
         float f1 = ticks * (0.001F + i * 0.003F) * 20.0F;
         float f2 = 0.33333334F;
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         GL11.glScalef(f2, f2, f2);
         GL11.glRotatef(30 - i * 60, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.0F, f1, 0.0F);
         GL11.glMatrixMode(5888);
         getModel(this.shape[0], this.shape[1]).render(1.0F);
      }

      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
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
            if (name.equals("translation") || name.equals("offset")) {
               this.prop.offset.set(JsonHelper.readArray3f(in));
            } else if (name.equals("rotation")) {
               this.prop.rotation.set(JsonHelper.readArray3f(in));
            } else if (name.equals("scale")) {
               this.prop.renderScale.set(JsonHelper.readArray3f(in));
            } else if (name.equals("shape")) {
               this.prop.shape = JsonHelper.readArray(in, this.prop.shape);
            } else {
               in.skipValue();
            }
         } else {
            super.read(in, name, next);
         }
      }
   }
}

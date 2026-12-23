package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.FiskMath;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class HeroEffectArmOverlay extends HeroEffectJson {
   protected HeroEffectArmOverlay.RenderSide renderSide = HeroEffectArmOverlay.RenderSide.RIGHT;
   protected float[] offset = new float[3];
   protected float[] rotation = new float[3];
   protected MultiTexture texture = MultiTexture.undefined();
   protected FloatData data = FloatData.NULL;

   public HeroEffectArmOverlay() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return this.texture.hasTexture(pass) || !HeroRenderer.Pass.isTexturePass(pass);
   }

   @Override
   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      this.render(model, entity, model.getArmorStack(entity), pass, scale, false);
   }

   @Override
   public void postRenderArm(ModelBipedMultiLayer model, EntityPlayer player, ItemStack stack, HeroIteration iter, int pass) {
      this.render(model, player, stack, pass, 0.0625F, true);
   }

   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale, boolean hand) {
      if ((this.renderSide.hasRight() || !hand) && this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 1.0F);
         int i = pass == 2 ? 1 : 0;
         if (mult > 0.0F) {
            mult = FiskMath.curve(mult);
         }

         this.pushTexture();
         this.bindTexture(entity, model.armorSlot, this.texture, pass);
         if (this.renderSide.hasRight()) {
            this.renderParts(model, model.field_78112_f, model.bipedRightArmL2[i], entity, scale, mult, -1);
         }

         if (!hand && this.renderSide.hasLeft()) {
            this.renderParts(model, model.field_78113_g, model.bipedLeftArmL2[i], entity, scale, mult, 1);
         }

         this.popTexture();
      }
   }

   protected void renderParts(ModelBipedMultiLayer model, ModelRenderer r, ModelRenderer l2, Entity entity, float scale, float mult, int mirrorX) {
      model.renderParts(entity, r, scale, anim -> this.render(model, r, l2, entity, scale, mult, mirrorX));
   }

   protected void render(ModelBipedMultiLayer model, ModelRenderer r, ModelRenderer l2, Entity entity, float scale, float mult, int mirrorX) {
      float[] rot = new float[]{r.field_78795_f, r.field_78796_g, r.field_78808_h};
      float[] pos = new float[]{r.field_78800_c, r.field_78797_d, r.field_78798_e};
      GL11.glPushMatrix();
      r.func_78794_c(scale);
      r.field_78795_f = 0.0F;
      r.field_78796_g = 0.0F;
      r.field_78808_h = 0.0F;
      r.func_78793_a(0.0F, 0.0F, 0.0F);
      ModelBipedMultiLayer.sync(r, l2);
      GL11.glTranslatef(this.offset[0] * mult * scale * mirrorX, this.offset[1] * mult * scale, this.offset[2] * mult * scale);
      GL11.glRotatef(mult * this.rotation[2], 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(mult * this.rotation[1], 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(mult * this.rotation[0], 1.0F, 0.0F, 0.0F);
      if (mult > 0.0F) {
         float s = 1.0F + mult * 0.01F;
         GL11.glTranslatef(2.0F * scale * mirrorX, 4.0F * scale, 0.0F);
         GL11.glScalef(s, s, s);
         GL11.glTranslatef(-2.0F * scale * mirrorX, -4.0F * scale, 0.0F);
      }

      r.func_78785_a(scale);
      l2.func_78785_a(scale);
      GL11.glPopMatrix();
      r.field_78795_f = rot[0];
      r.field_78796_g = rot[1];
      r.field_78808_h = rot[2];
      r.func_78793_a(pos[0], pos[1], pos[2]);
      ModelBipedMultiLayer.sync(r, l2);
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else if (name.equals("side") && next == JsonToken.STRING) {
         String s = in.nextString();
         this.renderSide = s.equals("BOTH")
            ? HeroEffectArmOverlay.RenderSide.BOTH
            : (s.equals("LEFT") ? HeroEffectArmOverlay.RenderSide.LEFT : HeroEffectArmOverlay.RenderSide.RIGHT);
      } else if (name.equals("offset") && next == JsonToken.BEGIN_ARRAY) {
         this.offset = JsonHelper.readArray3f(in);
      } else if (name.equals("rotation") && next == JsonToken.BEGIN_ARRAY) {
         this.rotation = JsonHelper.readArray3f(in);
      } else {
         in.skipValue();
      }
   }

   private enum RenderSide {
      RIGHT,
      LEFT,
      BOTH;

      RenderSide() {
      }

      public boolean hasRight() {
         return this == RIGHT || this == BOTH;
      }

      public boolean hasLeft() {
         return this == LEFT || this == BOTH;
      }
   }
}

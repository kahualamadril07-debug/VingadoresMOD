package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class HeroEffectOpeningMask extends HeroEffectJson {
   protected float[] offset = new float[3];
   protected float[] rotation = new float[3];
   protected MultiTexture texture = MultiTexture.undefined();
   protected BodyPart anchor = BodyPart.HEAD;
   protected FloatData data = FloatData.NULL;

   public HeroEffectOpeningMask() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return !HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass);
   }

   @Override
   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      this.render(model, entity, model.getArmorStack(entity), pass, scale);
   }

   @Override
   public void postRenderArm(ModelBipedMultiLayer model, EntityPlayer player, ItemStack stack, HeroIteration iter, int pass) {
      if (this.anchor == BodyPart.RIGHT_ARM) {
         this.render(model, player, stack, pass, 0.0625F);
      }
   }

   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale) {
      if (this.conditionals.evaluate(entity)) {
         ModelRenderer r = this.anchor.getPart(model);
         model.renderParts(entity, r, scale, anim -> {
            ModelRenderer l2 = this.anchor.getPartL2(model, pass);
            float[] rot = new float[]{r.field_78795_f, r.field_78796_g, r.field_78808_h};
            float[] pos = new float[]{r.field_78800_c, r.field_78797_d, r.field_78798_e};
            float mult = this.data.get(entity, 0.0F);
            float y = 1.0F - MathHelper.func_76134_b((float)(mult * Math.PI / 2.0));
            float x = MathHelper.func_76126_a((float)(mult * Math.PI / 2.0));
            float s = 1.0F + 0.002F * mult;
            this.pushTexture();
            this.bindTexture(entity, model.armorSlot, this.texture, pass);
            GL11.glPushMatrix();
            r.func_78794_c(scale);
            r.field_78795_f = 0.0F;
            r.field_78796_g = 0.0F;
            r.field_78808_h = 0.0F;
            r.func_78793_a(0.0F, 0.0F, 0.0F);
            GL11.glTranslatef(x * this.offset[0] * scale, y * this.offset[1] * scale, x * this.offset[2] * scale);
            GL11.glRotatef(mult * this.rotation[2], 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(mult * this.rotation[1], 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(mult * this.rotation[0], 1.0F, 0.0F, 0.0F);
            GL11.glScalef(s, s, s);
            r.func_78785_a(scale);
            if (l2 != null) {
               ModelBipedMultiLayer.sync(r, l2);
               l2.func_78785_a(scale);
            }

            r.field_78795_f = rot[0];
            r.field_78796_g = rot[1];
            r.field_78808_h = rot[2];
            r.func_78793_a(pos[0], pos[1], pos[2]);
            GL11.glPopMatrix();
            this.popTexture();
            if (l2 != null) {
               ModelBipedMultiLayer.sync(r, l2);
            }
         });
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else if (next == JsonToken.BEGIN_ARRAY) {
         if (name.equals("translation") || name.equals("offset")) {
            this.offset = JsonHelper.readArray3f(in);
         } else if (name.equals("rotation")) {
            this.rotation = JsonHelper.readArray3f(in);
         } else {
            in.skipValue();
         }
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.HEAD);
      } else {
         in.skipValue();
      }
   }
}

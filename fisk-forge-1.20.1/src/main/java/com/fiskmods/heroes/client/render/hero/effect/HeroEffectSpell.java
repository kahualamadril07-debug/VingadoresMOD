package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.shape.JsonShape;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectSpell extends HeroEffectJson {
   protected float[] offset = new float[3];
   protected float[] rotation = new float[3];
   protected boolean mirror;
   protected float scale;
   protected int color;
   protected BodyPart anchor = BodyPart.RIGHT_ARM;
   protected FloatData data = FloatData.NULL;
   protected JsonShape shape;

   public HeroEffectSpell() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return pass == 1;
   }

   @Override
   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      this.render(model, entity, model.getArmorStack(entity), pass, scale, false);
   }

   @Override
   public void postRenderArm(ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass) {
      if (this.anchor == BodyPart.RIGHT_ARM || this.mirror && this.anchor == BodyPart.LEFT_ARM) {
         this.render(model, player, stack, pass, 0.0625F, true);
      }
   }

   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale, boolean hand) {
      if (this.shape != null && this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 0.0F);
         if (mult > 0.0F) {
            boolean flag = GL11.glGetBoolean(2884);
            float f = 0.0F;
            GL11.glDisable(3553);
            GL11.glDisable(2884);
            GL11.glBlendFunc(770, 32772);
            SHRenderHelper.setGlColor(SHRenderHelper.getColorFromHex(this.color));
            if (this.mc.gameSettings.thirdPersonView == 0 && FiskHeroes.proxy.isClientPlayer(entity)) {
               f = GL11.glGetFloat(2849);
               GL11.glLineWidth(4.0F);
            }

            if (!hand || this.anchor == BodyPart.RIGHT_ARM) {
               ModelRenderer r = this.anchor.getPart(model);
               model.renderParts(entity, r, scale, anim -> {
                  GL11.glPushMatrix();
                  r.postRender(scale);
                  GL11.glTranslatef(this.offset[0] * scale, (5.0F + this.offset[1]) * scale, this.offset[2] * scale);
                  GL11.glRotatef(this.rotation[0], 1.0F, 0.0F, 0.0F);
                  GL11.glRotatef(this.rotation[1], 0.0F, 1.0F, 0.0F);
                  GL11.glRotatef(this.rotation[2], 0.0F, 0.0F, 1.0F);
                  this.renderSpell(entity, mult);
                  GL11.glPopMatrix();
               });
            }

            if (this.mirror && this.anchor != this.anchor.opposite() && (!hand || this.anchor == BodyPart.LEFT_ARM)) {
               ModelRenderer r = this.anchor.opposite().getPart(model);
               model.renderParts(entity, r, scale, anim -> {
                  GL11.glPushMatrix();
                  r.postRender(scale);
                  GL11.glTranslatef(-this.offset[0] * scale, (5.0F + this.offset[1]) * scale, this.offset[2] * scale);
                  GL11.glScalef(-1.0F, 1.0F, 1.0F);
                  GL11.glRotatef(this.rotation[0], 1.0F, 0.0F, 0.0F);
                  GL11.glRotatef(this.rotation[1], 0.0F, 1.0F, 0.0F);
                  GL11.glRotatef(this.rotation[2], 0.0F, 0.0F, 1.0F);
                  this.renderSpell(entity, mult);
                  GL11.glPopMatrix();
               });
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glBlendFunc(770, 771);
            GL11.glEnable(3553);
            if (!flag) {
               GL11.glDisable(2884);
            }

            if (f > 0.0F) {
               GL11.glLineWidth(f);
            }
         }
      }
   }

   protected void renderSpell(Entity entity, float mult) {
      if (this.scale != 1.0F) {
         GL11.glScalef(this.scale, this.scale, this.scale);
      }

      this.shape.dataFormat.format.render(this.shape, entity, FiskMath.curve(mult), entity.ticksExisted + FiskHeroes.proxy.getRenderTick());
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else if (name.equals("shape") && next == JsonToken.STRING) {
         this.shape = JsonShape.READER.read(this.mc.getResourceManager(), new ResourceLocation(in.nextString()));
      } else if (name.equals("mirror") && next == JsonToken.BOOLEAN) {
         this.mirror = in.nextBoolean();
      } else if (name.equals("scale") && next == JsonToken.NUMBER) {
         this.scale = (float)in.nextDouble();
      } else if (name.equals("color")) {
         this.color = JsonHelper.readInt(in, 0);
      } else if (name.equals("offset") && next == JsonToken.BEGIN_ARRAY) {
         this.offset = JsonHelper.readArray3f(in);
      } else if (name.equals("rotation") && next == JsonToken.BEGIN_ARRAY) {
         this.rotation = JsonHelper.readArray3f(in);
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.RIGHT_ARM);
      } else {
         in.skipValue();
      }
   }
}

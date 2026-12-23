package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectCape extends HeroEffectJson {
   protected MultiTexture texture = MultiTexture.undefined();
   protected BodyPart anchor = BodyPart.BODY;
   protected FloatData data = FloatData.NULL;
   protected int length = 24;
   protected boolean wide;

   public HeroEffectCape() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return this.texture.hasTexture(pass) || !HeroRenderer.Pass.isTexturePass(pass);
   }

   @Override
   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      this.render(model, entity, model.getArmorStack(entity), pass, scale);
   }

   @Override
   public void postRenderArm(ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass) {
      if (this.anchor == BodyPart.RIGHT_ARM) {
         this.render(model, player, stack, pass, 0.0625F);
      }
   }

   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale) {
      if (this.conditionals.evaluate(entity)) {
         ModelRenderer r = this.anchor.getPart(model);
         model.renderParts(entity, r, scale, anim -> this.renderCape(model, r, entity, stack, pass, this.length));
      }
   }

   public void renderCape(ModelBipedMultiLayer model, ModelRenderer renderer, Entity entity, ItemStack stack, int layer, int capeLength) {
      Tessellator tessellator = Tessellator.instance;
      int texWidth = this.wide ? 16 : 14;
      float quality = 1.0F;
      float segments = 200.0F * quality;
      float width = texWidth * 0.0625F;
      float length = capeLength * 0.0625F / segments;
      float f2 = 0.0F;
      float f4 = 1.0F;
      float f5 = 0.0F;
      float f11 = 0.0F;
      float f12 = 0.0F;
      float f13 = capeLength / 32.0F;
      float f14 = texWidth / 64.0F;
      GL11.glPushMatrix();
      GL11.glEnable(2884);
      renderer.postRender(0.0625F);
      GL11.glTranslatef(0.0F, -0.02F, 0.1575F);
      this.pushTexture();
      this.bindTexture(entity, model.armorSlot, this.texture, layer);
      if (entity instanceof Player) {
         Player player = (Player)entity;
         if (!DisplayEntity.isInanimate(player)) {
            float scale = Vars.SCALE.interpolate(entity);
            double d3 = (
                  SHRenderHelper.interpolate(player.field_71094_bP, player.field_71091_bM)
                     - SHRenderHelper.interpolate(player.posX, player.prevPosX)
               )
               / scale;
            double d4 = (
                  SHRenderHelper.interpolate(player.field_71095_bQ, player.field_71096_bN)
                     - SHRenderHelper.interpolate(player.posY, player.prevPosY)
               )
               / scale;
            double d0 = (
                  SHRenderHelper.interpolate(player.field_71085_bR, player.field_71097_bO)
                     - SHRenderHelper.interpolate(player.posZ, player.prevPosZ)
               )
               / scale;
            float bodyYaw = SHRenderHelper.interpolate(player.renderYawOffset, player.prevRenderYawOffset);
            double d1 = Mth.sin(bodyYaw * (float) Math.PI / 180.0F);
            double d2 = -Mth.cos(bodyYaw * (float) Math.PI / 180.0F);
            float f7 = (float)d4 * 10.0F;
            if (f7 < -6.0F) {
               f7 = -6.0F;
            }

            if (f7 > 32.0F) {
               f7 = 32.0F;
            }

            float f8 = (float)(d3 * d1 + d0 * d2) * 100.0F;
            float f9 = (float)(d3 * d2 - d0 * d1) * 100.0F;
            if (f8 < 0.0F) {
               f8 = 0.0F;
            }

            float f10 = FiskMath.lerp(player.cameraYaw, player.prevCameraYaw, f7);
            f7 += Mth.sin(FiskMath.lerp(player.distanceWalkedModified, player.prevDistanceWalkedModified, f7) / scale * 6.0F) * 32.0F * f10;
            f11 = Mth.clamp_float(f8 / 2.0F + f7, 0.0F, 110.0F);
            f12 = f11 / 100.0F;
            float f = this.data.get(player, 0.0F);
            float f1 = 1.0F - f * f * 0.8F;
            f2 = -0.261799F;
            float f3 = 1.0F;
            f4 = 1.0F - Math.min(f * 2.0F, 1.0F);
            f5 = Mth.clamp_float((f - 0.5F) * 2.0F, 0.0F, 1.0F);
            Vec3 motion = Vectors.multiply(SHClientUtils.getMotion(player), 1.0F / scale);
            if (motion.yCoord < 0.0) {
               motion = motion.normalize();
               f3 = 1.0F - (float)Math.pow(-motion.yCoord, 1.5);
            }

            f2 = f3 * -1.570796F + (1.0F - f3) * f2;
            GL11.glRotatef((6.0F + f11) * f4 + 6.0F * f5, 1.0F, 0.0F, 0.0F);
         }
      }

      if (f2 == 0.0F) {
         GL11.glRotatef(6.0F, 1.0F, 0.0F, 0.0F);
      }

      for (int i = 0; i < 2; i++) {
         GL11.glPushMatrix();
         if (f4 > 0.0F) {
            for (int j = 0; j < segments; j++) {
               GL11.glRotatef(Mth.cos(f12 * 1.5F) * f12 / quality * f4, 1.0F, 0.0F, 0.0F);
               tessellator.startDrawingQuads();
               if (i == 0) {
                  tessellator.addVertexWithUV(width / 2.0F, 0.0, 0.0, 0.0, f13 / segments * j);
                  tessellator.addVertexWithUV(width / 2.0F, length, 0.0, 0.0, f13 / segments * (j + 1));
                  tessellator.addVertexWithUV(-width / 2.0F, length, 0.0, f14, f13 / segments * (j + 1));
                  tessellator.addVertexWithUV(-width / 2.0F, 0.0, 0.0, f14, f13 / segments * j);
               } else {
                  tessellator.addVertexWithUV(-width / 2.0F, length, 0.0, f14, f13 / segments * (j + 1));
                  tessellator.addVertexWithUV(width / 2.0F, length, 0.0, f14 * 2.0F, f13 / segments * (j + 1));
                  tessellator.addVertexWithUV(width / 2.0F, 0.0, 0.0, f14 * 2.0F, f13 / segments * j);
                  tessellator.addVertexWithUV(-width / 2.0F, 0.0, 0.0, f14, f13 / segments * j);
               }

               tessellator.draw();
               GL11.glTranslatef(0.0F, length, 0.0F);
            }
         } else {
            float fn = 1.0F + f5 * (float)(f2 / Math.PI * 2.0);
            float fm = 1.0F - fn;
            tessellator.startDrawingQuads();
            if (i == 0) {
               tessellator.addVertexWithUV(width / 2.0F * fn + width * 2.75F * fm, -0.4F * fm, 0.0, 0.0, 0.0);
               tessellator.addVertexWithUV(width / 2.0F * fn + width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, 0.0, f13 * 0.3F);
               tessellator.addVertexWithUV(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 / 2.0F, f13 * 0.3F);
               tessellator.addVertexWithUV(0.0, 0.0, 0.0, f14 / 2.0F, 0.0);
               tessellator.addVertexWithUV(width / 2.0F * fn + width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, 0.0, f13 * 0.3F);
               tessellator.addVertexWithUV(width / 2.0F * fn + width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, 0.0, f13 * (1.0F - 0.4F * fm));
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.addVertexWithUV(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 / 2.0F, f13 * 0.3F);
               tessellator.addVertexWithUV(width / 2.0F * fn + width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, 0.0, f13 * (1.0F - 0.4F * fm));
               tessellator.addVertexWithUV(width / 2.0F * fn + width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, 0.0, f13 * (1.0F - 0.1F * fm));
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.addVertexWithUV(width / 2.0F * fn + width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, 0.0, f13 * (1.0F - 0.1F * fm));
               tessellator.addVertexWithUV(width / 2.0F * fn, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, 0.0, f13);
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13);
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               tessellator.addVertexWithUV(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 / 2.0F, f13 * 0.3F);
               tessellator.addVertexWithUV(-width / 2.0F * fn - width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14, f13 * 0.3F);
               tessellator.addVertexWithUV(-width / 2.0F * fn - width * 2.75F * fm, -0.4F * fm, 0.0, f14, 0.0);
               tessellator.addVertexWithUV(0.0, 0.0, 0.0, f14 / 2.0F, 0.0);
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.addVertexWithUV(-width / 2.0F * fn - width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.4F * fm));
               tessellator.addVertexWithUV(-width / 2.0F * fn - width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14, f13 * 0.3F);
               tessellator.addVertexWithUV(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 / 2.0F, f13 * 0.3F);
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               tessellator.addVertexWithUV(-width / 2.0F * fn - width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.1F * fm));
               tessellator.addVertexWithUV(-width / 2.0F * fn - width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.4F * fm));
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13);
               tessellator.addVertexWithUV(-width / 2.0F * fn, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14, f13);
               tessellator.addVertexWithUV(-width / 2.0F * fn - width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.1F * fm));
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
            } else {
               tessellator.addVertexWithUV(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * 0.3F);
               tessellator.addVertexWithUV(width / 2.0F * fn + width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14, f13 * 0.3F);
               tessellator.addVertexWithUV(width / 2.0F * fn + width * 2.75F * fm, -0.4F * fm, 0.0, f14, 0.0);
               tessellator.addVertexWithUV(0.0, 0.0, 0.0, f14 + f14 / 2.0F, 0.0);
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.addVertexWithUV(
                  width / 2.0F * fn + width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + 0.0F, f13 * (1.0F - 0.4F * fm)
               );
               tessellator.addVertexWithUV(width / 2.0F * fn + width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14 + 0.0F, f13 * 0.3F);
               tessellator.addVertexWithUV(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * 0.3F);
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               tessellator.addVertexWithUV(
                  width / 2.0F * fn + width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + 0.0F, f13 * (1.0F - 0.1F * fm)
               );
               tessellator.addVertexWithUV(
                  width / 2.0F * fn + width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + 0.0F, f13 * (1.0F - 0.4F * fm)
               );
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13);
               tessellator.addVertexWithUV(width / 2.0F * fn, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 + 0.0F, f13);
               tessellator.addVertexWithUV(
                  width / 2.0F * fn + width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + 0.0F, f13 * (1.0F - 0.1F * fm)
               );
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               tessellator.addVertexWithUV(-width / 2.0F * fn - width * 2.75F * fm, -0.4F * fm, 0.0, f14 + f14, 0.0);
               tessellator.addVertexWithUV(-width / 2.0F * fn - width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14, f13 * 0.3F);
               tessellator.addVertexWithUV(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * 0.3F);
               tessellator.addVertexWithUV(0.0, 0.0, 0.0, f14 + f14 / 2.0F, 0.0);
               tessellator.addVertexWithUV(-width / 2.0F * fn - width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14, f13 * 0.3F);
               tessellator.addVertexWithUV(
                  -width / 2.0F * fn - width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14, f13 * (1.0F - 0.4F * fm)
               );
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.addVertexWithUV(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * 0.3F);
               tessellator.addVertexWithUV(
                  -width / 2.0F * fn - width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14, f13 * (1.0F - 0.4F * fm)
               );
               tessellator.addVertexWithUV(
                  -width / 2.0F * fn - width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14, f13 * (1.0F - 0.1F * fm)
               );
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.addVertexWithUV(
                  -width / 2.0F * fn - width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14, f13 * (1.0F - 0.1F * fm)
               );
               tessellator.addVertexWithUV(-width / 2.0F * fn, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 + f14, f13);
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13);
               tessellator.addVertexWithUV(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
            }

            tessellator.draw();
         }

         GL11.glPopMatrix();
      }

      this.popTexture();
      GL11.glDisable(2884);
      GL11.glPopMatrix();
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else if (name.equals("length") && next == JsonToken.NUMBER) {
         this.length = (int)in.nextDouble();
      } else if (name.equals("wide") && next == JsonToken.BOOLEAN) {
         this.wide = in.nextBoolean();
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.BODY);
      } else if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else {
         in.skipValue();
      }
   }
}

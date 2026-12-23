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
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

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
   public void postRenderArm(ModelBipedMultiLayer model, EntityPlayer player, ItemStack stack, HeroIteration iter, int pass) {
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
      Tessellator tessellator = Tessellator.field_78398_a;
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
      renderer.func_78794_c(0.0625F);
      GL11.glTranslatef(0.0F, -0.02F, 0.1575F);
      this.pushTexture();
      this.bindTexture(entity, model.armorSlot, this.texture, layer);
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         if (!DisplayEntity.isInanimate(player)) {
            float scale = Vars.SCALE.interpolate(entity);
            double d3 = (
                  SHRenderHelper.interpolate(player.field_71094_bP, player.field_71091_bM)
                     - SHRenderHelper.interpolate(player.field_70165_t, player.field_70169_q)
               )
               / scale;
            double d4 = (
                  SHRenderHelper.interpolate(player.field_71095_bQ, player.field_71096_bN)
                     - SHRenderHelper.interpolate(player.field_70163_u, player.field_70167_r)
               )
               / scale;
            double d0 = (
                  SHRenderHelper.interpolate(player.field_71085_bR, player.field_71097_bO)
                     - SHRenderHelper.interpolate(player.field_70161_v, player.field_70166_s)
               )
               / scale;
            float bodyYaw = SHRenderHelper.interpolate(player.field_70761_aq, player.field_70760_ar);
            double d1 = MathHelper.func_76126_a(bodyYaw * (float) Math.PI / 180.0F);
            double d2 = -MathHelper.func_76134_b(bodyYaw * (float) Math.PI / 180.0F);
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

            float f10 = FiskMath.lerp(player.field_71109_bG, player.field_71107_bF, f7);
            f7 += MathHelper.func_76126_a(FiskMath.lerp(player.field_70140_Q, player.field_70141_P, f7) / scale * 6.0F) * 32.0F * f10;
            f11 = MathHelper.func_76131_a(f8 / 2.0F + f7, 0.0F, 110.0F);
            f12 = f11 / 100.0F;
            float f = this.data.get(player, 0.0F);
            float f1 = 1.0F - f * f * 0.8F;
            f2 = -0.261799F;
            float f3 = 1.0F;
            f4 = 1.0F - Math.min(f * 2.0F, 1.0F);
            f5 = MathHelper.func_76131_a((f - 0.5F) * 2.0F, 0.0F, 1.0F);
            Vec3 motion = Vectors.multiply(SHClientUtils.getMotion(player), 1.0F / scale);
            if (motion.field_72448_b < 0.0) {
               motion = motion.func_72432_b();
               f3 = 1.0F - (float)Math.pow(-motion.field_72448_b, 1.5);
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
               GL11.glRotatef(MathHelper.func_76134_b(f12 * 1.5F) * f12 / quality * f4, 1.0F, 0.0F, 0.0F);
               tessellator.func_78382_b();
               if (i == 0) {
                  tessellator.func_78374_a(width / 2.0F, 0.0, 0.0, 0.0, f13 / segments * j);
                  tessellator.func_78374_a(width / 2.0F, length, 0.0, 0.0, f13 / segments * (j + 1));
                  tessellator.func_78374_a(-width / 2.0F, length, 0.0, f14, f13 / segments * (j + 1));
                  tessellator.func_78374_a(-width / 2.0F, 0.0, 0.0, f14, f13 / segments * j);
               } else {
                  tessellator.func_78374_a(-width / 2.0F, length, 0.0, f14, f13 / segments * (j + 1));
                  tessellator.func_78374_a(width / 2.0F, length, 0.0, f14 * 2.0F, f13 / segments * (j + 1));
                  tessellator.func_78374_a(width / 2.0F, 0.0, 0.0, f14 * 2.0F, f13 / segments * j);
                  tessellator.func_78374_a(-width / 2.0F, 0.0, 0.0, f14, f13 / segments * j);
               }

               tessellator.func_78381_a();
               GL11.glTranslatef(0.0F, length, 0.0F);
            }
         } else {
            float fn = 1.0F + f5 * (float)(f2 / Math.PI * 2.0);
            float fm = 1.0F - fn;
            tessellator.func_78382_b();
            if (i == 0) {
               tessellator.func_78374_a(width / 2.0F * fn + width * 2.75F * fm, -0.4F * fm, 0.0, 0.0, 0.0);
               tessellator.func_78374_a(width / 2.0F * fn + width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, 0.0, f13 * 0.3F);
               tessellator.func_78374_a(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 / 2.0F, f13 * 0.3F);
               tessellator.func_78374_a(0.0, 0.0, 0.0, f14 / 2.0F, 0.0);
               tessellator.func_78374_a(width / 2.0F * fn + width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, 0.0, f13 * 0.3F);
               tessellator.func_78374_a(width / 2.0F * fn + width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, 0.0, f13 * (1.0F - 0.4F * fm));
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.func_78374_a(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 / 2.0F, f13 * 0.3F);
               tessellator.func_78374_a(width / 2.0F * fn + width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, 0.0, f13 * (1.0F - 0.4F * fm));
               tessellator.func_78374_a(width / 2.0F * fn + width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, 0.0, f13 * (1.0F - 0.1F * fm));
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.func_78374_a(width / 2.0F * fn + width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, 0.0, f13 * (1.0F - 0.1F * fm));
               tessellator.func_78374_a(width / 2.0F * fn, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, 0.0, f13);
               tessellator.func_78374_a(0.0, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13);
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               tessellator.func_78374_a(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 / 2.0F, f13 * 0.3F);
               tessellator.func_78374_a(-width / 2.0F * fn - width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14, f13 * 0.3F);
               tessellator.func_78374_a(-width / 2.0F * fn - width * 2.75F * fm, -0.4F * fm, 0.0, f14, 0.0);
               tessellator.func_78374_a(0.0, 0.0, 0.0, f14 / 2.0F, 0.0);
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.func_78374_a(-width / 2.0F * fn - width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.4F * fm));
               tessellator.func_78374_a(-width / 2.0F * fn - width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14, f13 * 0.3F);
               tessellator.func_78374_a(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 / 2.0F, f13 * 0.3F);
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               tessellator.func_78374_a(-width / 2.0F * fn - width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.1F * fm));
               tessellator.func_78374_a(-width / 2.0F * fn - width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.4F * fm));
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.func_78374_a(0.0, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13);
               tessellator.func_78374_a(-width / 2.0F * fn, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14, f13);
               tessellator.func_78374_a(-width / 2.0F * fn - width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.1F * fm));
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
            } else {
               tessellator.func_78374_a(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * 0.3F);
               tessellator.func_78374_a(width / 2.0F * fn + width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14, f13 * 0.3F);
               tessellator.func_78374_a(width / 2.0F * fn + width * 2.75F * fm, -0.4F * fm, 0.0, f14, 0.0);
               tessellator.func_78374_a(0.0, 0.0, 0.0, f14 + f14 / 2.0F, 0.0);
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.func_78374_a(
                  width / 2.0F * fn + width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + 0.0F, f13 * (1.0F - 0.4F * fm)
               );
               tessellator.func_78374_a(width / 2.0F * fn + width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14 + 0.0F, f13 * 0.3F);
               tessellator.func_78374_a(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * 0.3F);
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               tessellator.func_78374_a(
                  width / 2.0F * fn + width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + 0.0F, f13 * (1.0F - 0.1F * fm)
               );
               tessellator.func_78374_a(
                  width / 2.0F * fn + width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + 0.0F, f13 * (1.0F - 0.4F * fm)
               );
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.func_78374_a(0.0, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13);
               tessellator.func_78374_a(width / 2.0F * fn, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 + 0.0F, f13);
               tessellator.func_78374_a(
                  width / 2.0F * fn + width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + 0.0F, f13 * (1.0F - 0.1F * fm)
               );
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               tessellator.func_78374_a(-width / 2.0F * fn - width * 2.75F * fm, -0.4F * fm, 0.0, f14 + f14, 0.0);
               tessellator.func_78374_a(-width / 2.0F * fn - width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14, f13 * 0.3F);
               tessellator.func_78374_a(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * 0.3F);
               tessellator.func_78374_a(0.0, 0.0, 0.0, f14 + f14 / 2.0F, 0.0);
               tessellator.func_78374_a(-width / 2.0F * fn - width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14, f13 * 0.3F);
               tessellator.func_78374_a(
                  -width / 2.0F * fn - width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14, f13 * (1.0F - 0.4F * fm)
               );
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.func_78374_a(0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * 0.3F);
               tessellator.func_78374_a(
                  -width / 2.0F * fn - width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14, f13 * (1.0F - 0.4F * fm)
               );
               tessellator.func_78374_a(
                  -width / 2.0F * fn - width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14, f13 * (1.0F - 0.1F * fm)
               );
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               tessellator.func_78374_a(
                  -width / 2.0F * fn - width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14, f13 * (1.0F - 0.1F * fm)
               );
               tessellator.func_78374_a(-width / 2.0F * fn, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 + f14, f13);
               tessellator.func_78374_a(0.0, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13);
               tessellator.func_78374_a(0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
            }

            tessellator.func_78381_a();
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

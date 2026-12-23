package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.DefaultWingAnimation;
import com.fiskmods.heroes.client.WingPair;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.ModelFalconWings;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.FiskMath;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectWings extends HeroEffectJson {
   protected ModelFalconWings modelWings;
   protected float yOffset;
   protected MultiTexture texture = MultiTexture.undefined();
   protected FloatData dataWings = FloatData.NULL;
   protected FloatData dataShield = FloatData.NULL;
   protected BodyPart anchor = BodyPart.BODY;

   public HeroEffectWings() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return this.modelWings != null && (this.texture.hasTexture(pass) || !HeroRenderer.Pass.isTexturePass(pass));
   }

   @Override
   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      this.render(model, entity, model.getArmorStack(entity), pass, scale, false);
   }

   @Override
   public void postRenderArm(ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass) {
      if (this.anchor == BodyPart.RIGHT_ARM) {
         this.render(model, player, stack, pass, 0.0625F, true);
      } else if (this.anchor == BodyPart.BODY && this.conditionals.evaluate(player)) {
         model.renderParts(player, model.bipedRightArm, 0.0625F, anim -> {
            float shield = this.dataShield.get(player, 0.0F);
            this.modelWings.resetAngles();
            this.modelWings.right[0].rotationPointX += 12.0F;
            this.modelWings.right[0].rotationPointY -= 3.0F;
            this.modelWings.right[0].rotationPointZ += 2.0F;
            if (shield > 0.0F) {
               shield = 1.0F - FiskMath.curve(shield);

               for (int i = 0; i < 8; i++) {
                  for (int j = 0; j < 2; j++) {
                     this.modelWings.right[i + 8 * j].rotateAngleX *= shield;
                     this.modelWings.right[i + 8 * j].rotateAngleY *= shield;
                     this.modelWings.right[i + 8 * j].rotateAngleZ *= shield;
                  }

                  this.modelWings.right[i + 8].rotationPointY += 4.0F * (1.0F - shield);
               }

               shield = 1.0F - shield;
               this.modelWings.right[0].rotateAngleZ += (shield - shield * shield) * 3.0F;
               this.modelWings.right[3].rotateAngleY -= 0.1F * shield;
               this.modelWings.right[4].rotateAngleY -= 0.3F * shield;
               this.modelWings.right[5].rotateAngleY -= 0.2F * shield;
               this.modelWings.right[6].rotateAngleY -= 0.1F * shield;
               this.modelWings.right[7].rotateAngleY -= 0.1F * shield;
            }

            this.pushTexture();
            this.bindTexture(player, model.armorSlot, this.texture, pass);
            GL11.glPushMatrix();
            model.bipedRightArm.postRender(0.0625F);
            GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            this.modelWings.render(0, 1.0F + shield * 0.5F, 0.0625F);
            GL11.glPopMatrix();
            this.popTexture();
         });
      }
   }

   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale, boolean hand) {
      if (this.conditionals.evaluate(entity)) {
         ModelRenderer r = this.anchor.getPart(model);
         model.renderParts(entity, r, scale, anim -> {
            float wings = this.dataWings.get(entity, 0.0F);
            float shield = this.dataShield.get(entity, 0.0F);
            float s = 1.0F + wings * 0.5F;
            WingPair pair = new WingPair();
            DefaultWingAnimation.apply(entity, pair, wings);
            this.pushTexture();
            this.bindTexture(entity, model.armorSlot, this.texture, pass);
            this.modelWings.setAngles(entity, pair, wings, shield);
            GL11.glPushMatrix();
            r.postRender(scale);
            this.modelWings.render(1, s, scale);
            this.modelWings.render(0, Math.max(s, 1.0F + shield * 0.5F), scale);
            GL11.glPopMatrix();
            this.popTexture();
         });
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else if (name.equals("yOffset") && next == JsonToken.NUMBER) {
         this.yOffset = (float)in.nextDouble();
      } else if (name.equals("dataWings") || name.equals("data")) {
         this.dataWings = FloatData.read(in);
      } else if (name.equals("dataShield")) {
         this.dataShield = FloatData.read(in);
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.BODY);
      } else {
         in.skipValue();
      }
   }

   @Override
   public void init(JsonHeroRenderer json) {
      super.init(json);
      this.modelWings = new ModelFalconWings(this.yOffset);
   }
}

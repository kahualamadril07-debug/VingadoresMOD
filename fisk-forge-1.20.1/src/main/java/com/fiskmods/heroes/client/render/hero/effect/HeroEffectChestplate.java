package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectChestplate extends HeroEffectJson {
   protected ShapeRenderer base;
   protected MultiTexture texture = MultiTexture.undefined();
   protected BodyPart anchor = BodyPart.BODY;

   public HeroEffectChestplate() {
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
      if (this.base != null && this.conditionals.evaluate(entity)) {
         ModelRenderer r = this.anchor.getPart(model);
         model.renderParts(entity, r, scale, anim -> {
            this.pushTexture();
            this.bindTexture(entity, stack, this.texture, pass);
            GL11.glPushMatrix();
            r.postRender(scale);
            this.base.render(scale);
            GL11.glPopMatrix();
            this.popTexture();
         });
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.BODY);
      } else {
         in.skipValue();
      }
   }

   @Override
   public void init(JsonHeroRenderer json) {
      super.init(json);
      float f = 0.05F;
      float x = 0.0F;
      float y = 1.0F;
      float z = -2.0F;
      float w = 8.0F;
      float h = 5.0F;
      float d = 1.0F;
      float defV = 0.0F;
      float th = h;
      this.base = new ShapeRenderer(16, 16);

      for (int i = 0; i < 2; i++) {
         y -= f;
         z -= f;
         h += f * (h / 12.0F);
         d += f * (d / 8.0F);
         w += f * 2.0F;
         float u = 1.0F;
         float v = defV + 1.0F;
         this.base.startBuildingQuads();
         this.base.addVertex(w / 2.0F, y, z - d, u + 8.0F, v);
         this.base.addVertex(-w / 2.0F, y, z - d, u, v);
         this.base.addVertex(-w / 2.0F, y + h, z - d, u, v + th);
         this.base.addVertex(w / 2.0F, y + h, z - d, u + 8.0F, v + th);
         this.base.build();
         u = 1.0F;
         v = defV;
         this.base.startBuildingQuads();
         this.base.addVertex(w / 2.0F, y, z, u + 8.0F, v);
         this.base.addVertex(-w / 2.0F, y, z, u, v);
         this.base.addVertex(-w / 2.0F, y, z - d, u, v + 1.0F);
         this.base.addVertex(w / 2.0F, y, z - d, u + 8.0F, v + 1.0F);
         this.base.build();
         u = 0.0F;
         v = defV + 1.0F;
         this.base.startBuildingQuads();
         this.base.addVertex(-w / 2.0F, y, z, u, v);
         this.base.addVertex(-w / 2.0F, y + h, z, u, v + th);
         this.base.addVertex(-w / 2.0F, y + h, z - d, u + 1.0F, v + th);
         this.base.addVertex(-w / 2.0F, y, z - d, u + 1.0F, v);
         this.base.build();
         u = 1.0F;
         v = defV + th + 1.0F;
         this.base.startBuildingQuads();
         this.base.addVertex(-w / 2.0F, y + h, z - d, u, v);
         this.base.addVertex(-w / 2.0F, y + h, z, u, v + 1.0F);
         this.base.addVertex(w / 2.0F, y + h, z, u + 8.0F, v + 1.0F);
         this.base.addVertex(w / 2.0F, y + h, z - d, u + 8.0F, v);
         this.base.build();
         u = 9.0F;
         v = defV + 1.0F;
         this.base.startBuildingQuads();
         this.base.addVertex(w / 2.0F, y + h, z - d, u, v + th);
         this.base.addVertex(w / 2.0F, y + h, z, u + 1.0F, v + th);
         this.base.addVertex(w / 2.0F, y, z, u + 1.0F, v);
         this.base.addVertex(w / 2.0F, y, z - d, u, v);
         this.base.build();
         defV += 7.0F;
         f = 0.5F;
         th--;
         h--;
      }
   }
}

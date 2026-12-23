package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.ModelMantaJetpack;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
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
import com.fiskmods.heroes.common.compat.IIcon;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectMantaJetpack extends AbstractHeroEffectBooster {
   protected static final ModelMantaJetpack MODEL = new ModelMantaJetpack();
   protected MultiTexture texture = MultiTexture.undefined();

   public HeroEffectMantaJetpack() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return pass == 1 || !HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass);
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
         model.renderParts(entity, r, scale, anim -> {
            this.pushTexture();
            this.bindTexture(entity, model.armorSlot, this.texture, pass);
            GL11.glPushMatrix();
            r.postRender(scale);
            MODEL.render(scale);
            if (pass == 1) {
               float mult = this.data.get(entity, 0.0F);
               if (mult > 0.0F) {
                  IIcon[] l = this.bindIcons();
                  MODEL.shape1.postRender(scale);
                  this.renderBoosters(entity, this.size, mult, scale, (f, f1) -> {
                     GL11.glPushMatrix();
                     MODEL.shape9.postRender(scale);
                     MODEL.shape10.postRender(scale);
                     GL11.glTranslatef(0.0F, scale, 0.0F);
                     SHRenderHooks.renderFire(l[0], l[1], f, f1);
                     GL11.glPopMatrix();
                     GL11.glPushMatrix();
                     MODEL.shape12.postRender(scale);
                     MODEL.shape13.postRender(scale);
                     GL11.glTranslatef(0.0F, scale, 0.0F);
                     SHRenderHooks.renderFire(l[0], l[1], f, f1);
                     GL11.glPopMatrix();
                  });
               }
            }

            this.popTexture();
            GL11.glPopMatrix();
         });
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else {
         super.read(in, name, next);
      }
   }
}

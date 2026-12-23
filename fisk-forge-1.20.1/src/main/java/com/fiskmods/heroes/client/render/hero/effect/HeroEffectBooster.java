package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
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

public class HeroEffectBooster extends AbstractHeroEffectBooster {
   protected float[] offset = new float[3];
   protected float[] rotation = new float[3];
   protected boolean mirror;
   protected boolean hideFirstPerson;

   public HeroEffectBooster() {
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
      if (!this.hideFirstPerson && (this.anchor == BodyPart.RIGHT_ARM || this.mirror && this.anchor == BodyPart.LEFT_ARM)) {
         this.render(model, player, stack, pass, 0.0625F, true);
      }
   }

   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale, boolean hand) {
      if (this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 0.0F);
         if (mult > 0.0F) {
            this.pushTexture();
            IIcon[] l = this.bindIcons();
            this.renderBoosters(entity, this.size, mult, scale, (f, f1) -> {
               if (!hand && this.mirror && this.anchor == this.anchor.opposite()) {
                  ModelRenderer r = this.anchor.getPart(model);
                  model.renderParts(entity, r, scale, anim -> {
                     GL11.glPushMatrix();
                     r.postRender(scale);
                     GL11.glPushMatrix();
                     GL11.glTranslatef(-this.offset[0] * scale, this.offset[1] * scale, this.offset[2] * scale);
                     GL11.glRotatef(this.rotation[0], 1.0F, 0.0F, 0.0F);
                     GL11.glRotatef(this.rotation[1], 0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(this.rotation[2], 0.0F, 0.0F, 1.0F);
                     SHRenderHooks.renderFire(l[0], l[1], f, f1);
                     GL11.glPopMatrix();
                     GL11.glPushMatrix();
                     GL11.glTranslatef(this.offset[0] * scale, this.offset[1] * scale, this.offset[2] * scale);
                     GL11.glRotatef(this.rotation[0], 1.0F, 0.0F, 0.0F);
                     GL11.glRotatef(-this.rotation[1], 0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(-this.rotation[2], 0.0F, 0.0F, 1.0F);
                     SHRenderHooks.renderFire(l[0], l[1], f, f1);
                     GL11.glPopMatrix();
                     GL11.glPopMatrix();
                  });
               } else {
                  if (!hand || this.anchor == BodyPart.RIGHT_ARM) {
                     ModelRenderer r = this.anchor.getPart(model);
                     model.renderParts(entity, r, scale, anim -> {
                        GL11.glPushMatrix();
                        r.postRender(scale);
                        GL11.glTranslatef(-this.offset[0] * scale, this.offset[1] * scale, this.offset[2] * scale);
                        GL11.glRotatef(this.rotation[0], 1.0F, 0.0F, 0.0F);
                        GL11.glRotatef(this.rotation[1], 0.0F, 1.0F, 0.0F);
                        GL11.glRotatef(this.rotation[2], 0.0F, 0.0F, 1.0F);
                        SHRenderHooks.renderFire(l[0], l[1], f, f1);
                        GL11.glPopMatrix();
                     });
                  }

                  if (this.mirror && this.anchor != this.anchor.opposite() && (!hand || this.anchor == BodyPart.LEFT_ARM)) {
                     ModelRenderer r = this.anchor.opposite().getPart(model);
                     model.renderParts(entity, r, scale, anim -> {
                        GL11.glPushMatrix();
                        r.postRender(scale);
                        GL11.glTranslatef(this.offset[0] * scale, this.offset[1] * scale, this.offset[2] * scale);
                        GL11.glRotatef(this.rotation[0], 1.0F, 0.0F, 0.0F);
                        GL11.glRotatef(this.rotation[1], 0.0F, 1.0F, 0.0F);
                        GL11.glRotatef(this.rotation[2], 0.0F, 0.0F, 1.0F);
                        SHRenderHooks.renderFire(l[0], l[1], f, f1);
                        GL11.glPopMatrix();
                     });
                  }
               }
            });
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.popTexture();
         }
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("mirror") && next == JsonToken.BOOLEAN) {
         this.mirror = in.nextBoolean();
      } else if (name.equals("hideFirstPerson") && next == JsonToken.BOOLEAN) {
         this.hideFirstPerson = in.nextBoolean();
      } else if (name.equals("offset") && next == JsonToken.BEGIN_ARRAY) {
         this.offset = JsonHelper.readArray3f(in);
      } else if (name.equals("rotation") && next == JsonToken.BEGIN_ARRAY) {
         this.rotation = JsonHelper.readArray3f(in);
      } else {
         super.read(in, name, next);
      }
   }
}

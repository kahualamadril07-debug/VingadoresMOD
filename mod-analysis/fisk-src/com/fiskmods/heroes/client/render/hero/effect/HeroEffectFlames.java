package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.EntityBookPlayer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class HeroEffectFlames extends HeroEffectJson {
   protected boolean fullSuit = false;
   protected float scaleRatio = 1.0F;
   protected float opacity = 1.0F;

   public HeroEffectFlames() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return pass == 1;
   }

   @Override
   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float f5) {
      if (entity instanceof EntityLivingBase) {
         EntityLivingBase living = (EntityLivingBase)entity;
         if ((living.func_70089_S() || living instanceof EntityBookPlayer && !living.func_82150_aj())
            && (!this.fullSuit || HeroTracker.has(living))
            && this.conditionals.evaluate(entity)) {
            float mask = 1.0F - Vars.MASK_OPEN_TIMER2.interpolate(living);
            if (this.opacity < 1.0F) {
               GL11.glDepthMask(false);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, this.opacity);
            }

            if (this.scaleRatio != 0.0F) {
               this.renderArm(model.field_78112_f);
               this.renderArm(model.field_78113_g);
            }

            if (mask > 0.0F) {
               GL11.glPushMatrix();
               model.field_78116_c.field_78806_j = true;
               model.field_78116_c.func_78794_c(0.0625F);
               GL11.glTranslatef(0.0F, 0.1F, 0.0F);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.3F);
               SHRenderHooks.renderFire(0.6F, 2.0F * mask);
               GL11.glTranslatef(0.0F, -0.1F, 0.0F);
               SHRenderHooks.renderFire(0.65F, 1.1F * mask);
               GL11.glPopMatrix();
               GL11.glPushMatrix();
               model.field_78115_e.field_78806_j = true;
               model.field_78115_e.func_78794_c(0.0625F);
               GL11.glTranslatef(0.0F, 0.2F, 0.0F);
               GL11.glScalef(1.0F, 1.0F, 0.75F);
               SHRenderHooks.renderFire(0.5F, 1.8F * mask);
               GL11.glPopMatrix();
            }

            if (this.opacity < 1.0F) {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glDepthMask(true);
            }
         }
      }
   }

   @Override
   public void postRenderArm(ModelBipedMultiLayer model, EntityPlayer player, ItemStack stack, HeroIteration iter, int pass) {
      if (this.scaleRatio != 0.0F && (!this.fullSuit || HeroTracker.has(player)) && this.conditionals.evaluate(player)) {
         if (this.opacity < 1.0F) {
            GL11.glDepthMask(false);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, this.opacity);
         }

         this.renderArm(model.field_78112_f);
         if (this.opacity < 1.0F) {
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDepthMask(true);
         }
      }
   }

   public void renderArm(ModelRenderer model) {
      GL11.glPushMatrix();
      model.field_78806_j = true;
      model.func_78794_c(0.0625F);
      if (model.field_78800_c > 0.0F) {
         GL11.glScalef(-1.0F, 1.0F, 1.0F);
      }

      GL11.glTranslatef(-0.0625F, 0.65F, 0.0F);
      SHRenderHooks.renderFire(0.325F / this.scaleRatio, 1.9F * this.scaleRatio);
      GL11.glPopMatrix();
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("requiresFullSuit") && next == JsonToken.BOOLEAN) {
         this.fullSuit = in.nextBoolean();
      } else if (name.equals("scaleRatio") && next == JsonToken.NUMBER) {
         this.scaleRatio = (float)in.nextDouble();
      } else if (name.equals("opacity") && next == JsonToken.NUMBER) {
         this.opacity = (float)in.nextDouble();
      } else {
         in.skipValue();
      }
   }
}

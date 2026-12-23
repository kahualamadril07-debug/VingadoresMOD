package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.common.util.concurrent.Runnables;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class ModelBipedMultiLayer extends ModelBiped {
   public static Vec3 colorOverride;
   private final ModelRenderer[][] layer2;
   public ModelRenderer[] field_78114_d = new ModelRenderer[2];
   public ModelRenderer[] bipedBodyL2 = new ModelRenderer[2];
   public ModelRenderer[] bipedRightArmL2 = new ModelRenderer[2];
   public ModelRenderer[] bipedLeftArmL2 = new ModelRenderer[2];
   public ModelRenderer[] bipedRightLegL2 = new ModelRenderer[2];
   public ModelRenderer[] bipedLeftLegL2 = new ModelRenderer[2];
   public ModelRenderer hatLayer;
   public HeroRenderer renderer;
   public int armorSlot;

   public ModelBipedMultiLayer() {
      float scale = 0.05F;
      float scaleL2 = scale + 0.5F;
      float scaleL3 = scale / 2.0F + 0.5F;
      this.field_78090_t = 64;
      this.field_78089_u = 64;
      this.hatLayer = new ModelRenderer(this, 32, 0);
      this.hatLayer.func_78787_b(64, 32);
      this.hatLayer.func_78793_a(0.0F, 0.0F, 0.0F);
      this.hatLayer.func_78790_a(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale / 2.0F);
      this.field_78116_c = new ModelRenderer(this, 0, 0);
      this.field_78116_c.func_78793_a(0.0F, 0.0F, 0.0F);
      this.field_78116_c.func_78790_a(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale);
      this.field_78115_e = new ModelRenderer(this, 16, 16);
      this.field_78115_e.func_78793_a(0.0F, 0.0F, 0.0F);
      this.field_78115_e.func_78790_a(-4.0F, 0.0F, -2.0F, 8, 12, 4, scale);
      this.field_78112_f = new ModelRenderer(this, 40, 16);
      this.field_78112_f.func_78793_a(-5.0F, 2.0F, 0.0F);
      this.field_78112_f.func_78790_a(-3.0F, -2.0F, -2.0F, 4, 12, 4, scale / 2.0F);
      setRotateAngle(this.field_78112_f, 0.0F, 0.0F, 0.1F);
      this.field_78113_g = new ModelRenderer(this, 32, 48);
      this.field_78113_g.func_78793_a(5.0F, 2.0F, 0.0F);
      this.field_78113_g.func_78790_a(-1.0F, -2.0F, -2.0F, 4, 12, 4, scale / 2.0F);
      setRotateAngle(this.field_78113_g, 0.0F, 0.0F, -0.1F);
      this.field_78123_h = new ModelRenderer(this, 0, 16);
      this.field_78123_h.func_78793_a(-1.9F, 12.0F, 0.1F);
      this.field_78123_h.func_78790_a(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
      this.field_78124_i = new ModelRenderer(this, 16, 48);
      this.field_78124_i.func_78793_a(1.9F, 12.0F, 0.1F);
      this.field_78124_i.func_78790_a(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
      int[][] textureX = new int[][]{{32, 16, 40, 48, 0, 0}, {0, 16, 40, 32, 0, 16}};
      int[][] textureY = new int[][]{{0, 32, 32, 48, 32, 48}, {0, 16, 16, 48, 16, 48}};

      for (int i = 0; i < 2; i++) {
         this.field_78114_d[i] = new ModelRenderer(this, textureX[i][0], textureY[i][0]);
         this.field_78114_d[i].func_78790_a(-4.0F, -8.0F, -4.0F, 8, 8, 8, scaleL2);
         this.bipedBodyL2[i] = new ModelRenderer(this, textureX[i][1], textureY[i][1]);
         this.bipedBodyL2[i].func_78790_a(-4.0F, 0.0F, -2.0F, 8, 12, 4, scaleL2);
         this.bipedRightArmL2[i] = new ModelRenderer(this, textureX[i][2], textureY[i][2]);
         this.bipedRightArmL2[i].func_78790_a(-3.0F, -2.0F, -2.0F, 4, 12, 4, scaleL3);
         this.bipedLeftArmL2[i] = new ModelRenderer(this, textureX[i][3], textureY[i][3]);
         this.bipedLeftArmL2[i].func_78790_a(-1.0F, -2.0F, -2.0F, 4, 12, 4, scaleL3);
         this.bipedRightLegL2[i] = new ModelRenderer(this, textureX[i][4], textureY[i][4]);
         this.bipedRightLegL2[i].func_78790_a(-2.0F, 0.0F, -2.0F, 4, 12, 4, scaleL2);
         this.bipedLeftLegL2[i] = new ModelRenderer(this, textureX[i][5], textureY[i][5]);
         this.bipedLeftLegL2[i].func_78790_a(-2.0F, 0.0F, -2.0F, 4, 12, 4, scaleL2);
      }

      this.layer2 = new ModelRenderer[][]{
         this.field_78114_d, this.bipedBodyL2, this.bipedRightArmL2, this.bipedLeftArmL2, this.bipedRightLegL2, this.bipedLeftLegL2
      };
   }

   public void func_78088_a(Entity entity, float f, float f1, float f2, float f3, float f4, float scale) {
      this.func_78087_a(f, f1, f2, f3, f4, scale, entity);
      ModelHelper.renderBipedPre(this, entity, f, f1, f2, f3, f4, scale);
      this.sync();
      int pass = HeroRenderer.Pass.detectPass();
      if (pass == 0) {
         SHRenderHelper.setupRenderHero(false);
      } else if (pass == 3 && colorOverride != null) {
         SHRenderHelper.setGlColor(colorOverride);
      }

      if (this.renderer.preRenderBody(entity, pass, f, f1, f2, f3, f4, scale)) {
         this.renderBody(entity, pass, f, f1, f2, f3, f4, scale);
         this.renderer.postRenderBody(entity, pass, f, f1, f2, f3, f4, scale);
      }

      if (pass == 0) {
         SHRenderHelper.setupRenderHero(true);
         if (this.renderer.preRenderBody(entity, 1, f, f1, f2, f3, f4, scale)) {
            ResourceLocation lights = this.renderer.getLightsTexture(entity, this.armorSlot);
            if (lights != null) {
               Minecraft.func_71410_x().func_110434_K().func_110577_a(lights);
               this.renderBody(entity, 1, f, f1, f2, f3, f4, scale);
            }

            this.renderer.postRenderBody(entity, 1, f, f1, f2, f3, f4, scale);
         }

         SHRenderHelper.finishRenderHero(true);
      }
   }

   public void renderBody(Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      boolean flag = pass == 2;
      this.renderParts(entity, anim -> {
         this.renderPart(this.field_78116_c, scale, anim);
         this.renderPart(this.field_78115_e, scale, anim);
         this.renderPart(this.field_78112_f, scale, anim);
         this.renderPart(this.field_78113_g, scale, anim);
         this.renderPart(this.field_78123_h, scale, anim);
         this.renderPart(this.field_78124_i, scale, anim);

         for (ModelRenderer[] models : this.layer2) {
            this.renderPart(models[flag ? 1 : 0], scale, anim);
         }
      });
   }

   public void renderArm(Entity entity, int pass, float scale) {
      this.renderParts(entity, anim -> {
         this.renderPart(this.field_78112_f, scale, anim);
         this.renderPart(this.bipedRightArmL2[pass == 2 ? 1 : 0], scale, anim);
      });
   }

   public void renderParts(Entity entity, Consumer<Float> render) {
      if (entity == null) {
         render.accept(0.0F);
      } else {
         float alpha = -1.0F;
         float anim = 0.0F;
         if (entity instanceof EntityLivingBase && StatusEffect.has((EntityLivingBase)entity, StatEffect.TUTRIDIUM_POISON)) {
            Function<Integer, Float> func = i -> new Random(100000 + (entity.field_70173_aa + i) * 1000).nextFloat();
            anim = Math.abs(MathHelper.func_76134_b(SHRenderHelper.interpolate(func.apply(1), func.apply(0)) * 2.0F));
            if ((alpha = SHRenderHelper.getAlpha()) > 0.0F) {
               SHRenderHelper.setAlpha(alpha * (1.0F - anim / 2.0F));
            }

            anim /= 10.0F;
         }

         render.accept(anim);
         if (alpha > 0.0F) {
            SHRenderHelper.setAlpha(alpha);
         }
      }
   }

   public void renderParts(Entity entity, ModelRenderer anchor, float scale, Consumer<Float> render) {
      if (anchor.field_78806_j && !anchor.field_78807_k) {
         this.renderParts(entity, anim -> this.renderPart(anchor, scale, anim, () -> render.accept(anim)));
      }
   }

   public void renderParts(Entity entity, AnchorHolder anchor, boolean opposite, float scale, BiConsumer<Float, Runnable> render) {
      if (anchor.shouldIgnoreAnchor()) {
         this.renderParts(entity, anim -> this.renderPart(null, scale, anim, () -> render.accept(anim, Runnables.doNothing())));
      } else {
         BodyPart part = HolderAccess.getPart(anchor);
         ModelRenderer r = (opposite ? part.opposite() : part).getPart(this);
         if (r.field_78806_j && !r.field_78807_k) {
            this.renderParts(entity, anim -> this.renderPart(r, scale, anim, () -> render.accept(anim, () -> r.func_78794_c(scale))));
         }
      }
   }

   public void renderPart(ModelRenderer renderer, float scale, float anim) {
      this.renderPart(renderer, scale, anim, () -> renderer.func_78785_a(scale));
   }

   public void renderPart(ModelRenderer anchor, float scale, float anim, Runnable render) {
      if (anim > 0.0F) {
         anim++;
         GL11.glPushMatrix();
         if (anchor != null) {
            GL11.glTranslatef(anchor.field_82906_o, anchor.field_82908_p, anchor.field_82907_q);
            GL11.glTranslatef(anchor.field_78800_c * scale, anchor.field_78797_d * scale, anchor.field_78798_e * scale);
            GL11.glScalef(anim, anim, anim);
            GL11.glTranslatef(-anchor.field_82906_o, -anchor.field_82908_p, -anchor.field_82907_q);
            GL11.glTranslatef(-anchor.field_78800_c * scale, -anchor.field_78797_d * scale, -anchor.field_78798_e * scale);
         } else {
            GL11.glScalef(anim, anim, anim);
         }

         render.run();
         GL11.glPopMatrix();
      } else {
         render.run();
      }
   }

   public ItemStack getArmorStack(Entity entity) {
      return entity instanceof EntityLivingBase ? ((EntityLivingBase)entity).func_71124_b(4 - this.armorSlot) : null;
   }

   public void reset() {
      reset(this);
      this.sync();
   }

   public static void reset(ModelBiped model) {
      model.field_78118_o = false;
      model.field_78091_s = false;
      model.field_78093_q = false;
      model.field_78117_n = false;
      model.field_78095_p = 0.0F;
      model.field_78119_l = 0;
      model.field_78120_m = 0;
      model.func_78087_a(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, null);
      setRotateAngle(model.field_78116_c, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.field_78114_d, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.field_78115_e, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.field_78112_f, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.field_78113_g, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.field_78123_h, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.field_78124_i, 0.0F, 0.0F, 0.0F);
   }

   public void sync() {
      sync(this.field_78116_c, this.field_78114_d);
      sync(this.field_78115_e, this.bipedBodyL2);
      sync(this.field_78112_f, this.bipedRightArmL2);
      sync(this.field_78113_g, this.bipedLeftArmL2);
      sync(this.field_78123_h, this.bipedRightLegL2);
      sync(this.field_78124_i, this.bipedLeftLegL2);
   }

   public static void sync(ModelRenderer parent, ModelRenderer... children) {
      for (ModelRenderer child : children) {
         child.field_78795_f = parent.field_78795_f;
         child.field_78796_g = parent.field_78796_g;
         child.field_78808_h = parent.field_78808_h;
         child.field_78800_c = parent.field_78800_c;
         child.field_78797_d = parent.field_78797_d;
         child.field_78798_e = parent.field_78798_e;
         child.field_78806_j = parent.field_78806_j;
         child.field_78807_k = parent.field_78807_k;
         child.field_78809_i = parent.field_78809_i;
         child.field_82906_o = parent.field_82906_o;
         child.field_82908_p = parent.field_82908_p;
         child.field_82907_q = parent.field_82907_q;
      }
   }

   public static void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.field_78795_f = x;
      modelRenderer.field_78796_g = y;
      modelRenderer.field_78808_h = z;
   }
}

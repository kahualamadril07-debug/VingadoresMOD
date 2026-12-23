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
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public class ModelBipedMultiLayer extends HumanoidModel {
   public static Vec3 colorOverride;
   private final ModelRenderer[][] layer2;
   public ModelRenderer[] bipedHeadwear = new ModelRenderer[2];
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
      this.textureWidth = 64;
      this.textureHeight = 64;
      this.hatLayer = new ModelRenderer(this, 32, 0);
      this.hatLayer.setTextureSize(64, 32);
      this.hatLayer.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.hatLayer.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale / 2.0F);
      this.bipedHead = new ModelRenderer(this, 0, 0);
      this.bipedHead.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.bipedHead.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, scale);
      this.bipedBody = new ModelRenderer(this, 16, 16);
      this.bipedBody.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.bipedBody.addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, scale);
      this.bipedRightArm = new ModelRenderer(this, 40, 16);
      this.bipedRightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
      this.bipedRightArm.addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, scale / 2.0F);
      setRotateAngle(this.bipedRightArm, 0.0F, 0.0F, 0.1F);
      this.bipedLeftArm = new ModelRenderer(this, 32, 48);
      this.bipedLeftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
      this.bipedLeftArm.addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, scale / 2.0F);
      setRotateAngle(this.bipedLeftArm, 0.0F, 0.0F, -0.1F);
      this.bipedRightLeg = new ModelRenderer(this, 0, 16);
      this.bipedRightLeg.setRotationPoint(-1.9F, 12.0F, 0.1F);
      this.bipedRightLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
      this.bipedLeftLeg = new ModelRenderer(this, 16, 48);
      this.bipedLeftLeg.setRotationPoint(1.9F, 12.0F, 0.1F);
      this.bipedLeftLeg.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scale);
      int[][] textureX = new int[][]{{32, 16, 40, 48, 0, 0}, {0, 16, 40, 32, 0, 16}};
      int[][] textureY = new int[][]{{0, 32, 32, 48, 32, 48}, {0, 16, 16, 48, 16, 48}};

      for (int i = 0; i < 2; i++) {
         this.bipedHeadwear[i] = new ModelRenderer(this, textureX[i][0], textureY[i][0]);
         this.bipedHeadwear[i].addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, scaleL2);
         this.bipedBodyL2[i] = new ModelRenderer(this, textureX[i][1], textureY[i][1]);
         this.bipedBodyL2[i].addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, scaleL2);
         this.bipedRightArmL2[i] = new ModelRenderer(this, textureX[i][2], textureY[i][2]);
         this.bipedRightArmL2[i].addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, scaleL3);
         this.bipedLeftArmL2[i] = new ModelRenderer(this, textureX[i][3], textureY[i][3]);
         this.bipedLeftArmL2[i].addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, scaleL3);
         this.bipedRightLegL2[i] = new ModelRenderer(this, textureX[i][4], textureY[i][4]);
         this.bipedRightLegL2[i].addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scaleL2);
         this.bipedLeftLegL2[i] = new ModelRenderer(this, textureX[i][5], textureY[i][5]);
         this.bipedLeftLegL2[i].addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, scaleL2);
      }

      this.layer2 = new ModelRenderer[][]{
         this.bipedHeadwear, this.bipedBodyL2, this.bipedRightArmL2, this.bipedLeftArmL2, this.bipedRightLegL2, this.bipedLeftLegL2
      };
   }

   public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float scale) {
      this.setRotationAngles(f, f1, f2, f3, f4, scale, entity);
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
               Minecraft.getMinecraft().getTextureManager().bindTexture(lights);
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
         this.renderPart(this.bipedHead, scale, anim);
         this.renderPart(this.bipedBody, scale, anim);
         this.renderPart(this.bipedRightArm, scale, anim);
         this.renderPart(this.bipedLeftArm, scale, anim);
         this.renderPart(this.bipedRightLeg, scale, anim);
         this.renderPart(this.bipedLeftLeg, scale, anim);

         for (ModelRenderer[] models : this.layer2) {
            this.renderPart(models[flag ? 1 : 0], scale, anim);
         }
      });
   }

   public void renderArm(Entity entity, int pass, float scale) {
      this.renderParts(entity, anim -> {
         this.renderPart(this.bipedRightArm, scale, anim);
         this.renderPart(this.bipedRightArmL2[pass == 2 ? 1 : 0], scale, anim);
      });
   }

   public void renderParts(Entity entity, Consumer<Float> render) {
      if (entity == null) {
         render.accept(0.0F);
      } else {
         float alpha = -1.0F;
         float anim = 0.0F;
         if (entity instanceof LivingEntity && StatusEffect.has((LivingEntity)entity, StatEffect.TUTRIDIUM_POISON)) {
            Function<Integer, Float> func = i -> new Random(100000 + (entity.ticksExisted + i) * 1000).nextFloat();
            anim = Math.abs(Mth.cos(SHRenderHelper.interpolate(func.apply(1), func.apply(0)) * 2.0F));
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
      if (anchor.showModel && !anchor.isHidden) {
         this.renderParts(entity, anim -> this.renderPart(anchor, scale, anim, () -> render.accept(anim)));
      }
   }

   public void renderParts(Entity entity, AnchorHolder anchor, boolean opposite, float scale, BiConsumer<Float, Runnable> render) {
      if (anchor.shouldIgnoreAnchor()) {
         this.renderParts(entity, anim -> this.renderPart(null, scale, anim, () -> render.accept(anim, Runnables.doNothing())));
      } else {
         BodyPart part = HolderAccess.getPart(anchor);
         ModelRenderer r = (opposite ? part.opposite() : part).getPart(this);
         if (r.showModel && !r.isHidden) {
            this.renderParts(entity, anim -> this.renderPart(r, scale, anim, () -> render.accept(anim, () -> r.postRender(scale))));
         }
      }
   }

   public void renderPart(ModelRenderer renderer, float scale, float anim) {
      this.renderPart(renderer, scale, anim, () -> renderer.render(scale));
   }

   public void renderPart(ModelRenderer anchor, float scale, float anim, Runnable render) {
      if (anim > 0.0F) {
         anim++;
         GL11.glPushMatrix();
         if (anchor != null) {
            GL11.glTranslatef(anchor.offsetX, anchor.offsetY, anchor.offsetZ);
            GL11.glTranslatef(anchor.rotationPointX * scale, anchor.rotationPointY * scale, anchor.rotationPointZ * scale);
            GL11.glScalef(anim, anim, anim);
            GL11.glTranslatef(-anchor.offsetX, -anchor.offsetY, -anchor.offsetZ);
            GL11.glTranslatef(-anchor.rotationPointX * scale, -anchor.rotationPointY * scale, -anchor.rotationPointZ * scale);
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
      return entity instanceof LivingEntity ? ((LivingEntity)entity).getEquipmentInSlot(4 - this.armorSlot) : null;
   }

   public void reset() {
      reset(this);
      this.sync();
   }

   public static void reset(HumanoidModel model) {
      model.aimedBow = false;
      model.isChild = false;
      model.isRiding = false;
      model.isSneak = false;
      model.swingProgress = 0.0F;
      model.heldItemLeft = 0;
      model.heldItemRight = 0;
      model.setRotationAngles(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F, null);
      setRotateAngle(model.bipedHead, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.bipedHeadwear, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.bipedBody, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.bipedRightArm, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.bipedLeftArm, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.bipedRightLeg, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.bipedLeftLeg, 0.0F, 0.0F, 0.0F);
   }

   public void sync() {
      sync(this.bipedHead, this.bipedHeadwear);
      sync(this.bipedBody, this.bipedBodyL2);
      sync(this.bipedRightArm, this.bipedRightArmL2);
      sync(this.bipedLeftArm, this.bipedLeftArmL2);
      sync(this.bipedRightLeg, this.bipedRightLegL2);
      sync(this.bipedLeftLeg, this.bipedLeftLegL2);
   }

   public static void sync(ModelRenderer parent, ModelRenderer... children) {
      for (ModelRenderer child : children) {
         child.rotateAngleX = parent.rotateAngleX;
         child.rotateAngleY = parent.rotateAngleY;
         child.rotateAngleZ = parent.rotateAngleZ;
         child.rotationPointX = parent.rotationPointX;
         child.rotationPointY = parent.rotationPointY;
         child.rotationPointZ = parent.rotationPointZ;
         child.showModel = parent.showModel;
         child.isHidden = parent.isHidden;
         child.mirror = parent.mirror;
         child.offsetX = parent.offsetX;
         child.offsetY = parent.offsetY;
         child.offsetZ = parent.offsetZ;
      }
   }

   public static void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}

package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectCape;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectWingsuit;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.entity.player.EntityDisplayHologramClient;
import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import mods.battlegear2.client.utils.BattlegearRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public class ModelHelper {
   private static final WeakHashMap<UUID, Supplier<ModelBiped>> MODEL = new WeakHashMap<>();
   public static boolean disableFirstPerson;
   private static boolean skipRender;
   private static boolean prevAiming;
   private static float prevOnGround;
   private static HeroIteration iter;
   private static HeroRenderer renderer;

   public ModelHelper() {
   }

   public static ModelBiped getModel(Entity entity) {
      return MODEL.getOrDefault(entity.func_110124_au(), () -> null).get();
   }

   public static void renderBipedPre(
      ModelBiped model, Entity entity, float limbSwing, float limbSwingAmount, float ticks, float rotationYaw, float rotationPitch, float scale
   ) {
      if (FiskHeroes.isBattlegearLoaded) {
         BattlegearRenderHelper.moveOffHandArm(entity, model, scale);
      }

      if (entity != null) {
         float onGround = model.field_78095_p;
         boolean isChild = model.field_78091_s;
         boolean isRiding = model.field_78093_q;
         boolean aimedBow = model.field_78118_o;
         boolean isSneak = model.field_78117_n;
         int itemLeft = model.field_78119_l;
         int itemRight = model.field_78120_m;
         MODEL.put(entity.func_110124_au(), () -> {
            model.field_78095_p = onGround;
            model.field_78091_s = isChild;
            model.field_78093_q = isRiding;
            model.field_78118_o = aimedBow;
            model.field_78117_n = isSneak;
            model.field_78119_l = itemLeft;
            model.field_78120_m = itemRight;
            disableFirstPerson = true;
            model.func_78087_a(limbSwing, limbSwingAmount, ticks, rotationYaw, rotationPitch, scale, entity);
            disableFirstPerson = false;
            return model;
         });
      }
   }

   public static void setRotationAnglesPre(
      ModelBiped model, float limbSwing, float limbSwingAmount, float ticks, float rotationYaw, float rotationPitch, float scale, Entity entity1
   ) {
      if (!(skipRender = disableFirstPerson && FiskHeroes.proxy.isClientPlayer(entity1) && Minecraft.func_71410_x().field_71474_y.field_74320_O == 0)) {
         if (entity1 instanceof EntityPlayer && ((EntityPlayer)entity1).func_71039_bw()) {
            ItemStack heldItem = ((EntityPlayer)entity1).func_70694_bm();
            if (heldItem != null && heldItem.func_77973_b() == ModItems.captainAmericasShield) {
               model.field_78120_m = 0;
            }
         }

         if (entity1 instanceof EntityLivingBase) {
            EntityLivingBase entity = (EntityLivingBase)entity1;
            iter = HeroTracker.iter(entity);
            renderer = HeroRenderer.get(iter, entity);
            if (iter != null) {
               prevOnGround = model.field_78095_p;
               prevAiming = model.field_78118_o;
               if (renderer.getDefaultAnimationPriority(DefaultAnimation.SWING) != null) {
                  model.field_78115_e.field_78796_g = 0.0F;
                  model.field_78112_f.field_78798_e = 0.0F;
                  model.field_78112_f.field_78800_c = -5.0F;
                  model.field_78113_g.field_78798_e = 0.0F;
                  model.field_78113_g.field_78800_c = 5.0F;
                  model.field_78112_f.field_78808_h = 0.0F;
                  model.field_78095_p = -Float.MIN_VALUE;
               }

               if (renderer.getDefaultAnimationPriority(DefaultAnimation.AIMING) != null) {
                  model.field_78118_o = false;
               }
            }
         }
      }
   }

   public static void setRotationAngles(
      ModelBiped model, float limbSwing, float limbSwingAmount, float ticks, float rotationYaw, float rotationPitch, float scale, Entity entity
   ) {
      if (HeroTracker.isTracking(entity)) {
         model.field_78116_c.field_78800_c = 0.0F;
         model.field_78116_c.field_78798_e = 0.0F;
         model.field_78115_e.field_78800_c = 0.0F;
         model.field_78115_e.field_78797_d = 0.0F;
         model.field_78115_e.field_78798_e = 0.0F;
         model.field_78112_f.field_78797_d = 2.0F;
         model.field_78113_g.field_78797_d = 2.0F;
         model.field_78123_h.field_78800_c = -2.0F;
         model.field_78124_i.field_78800_c = 2.0F;
         model.field_78116_c.field_78808_h = 0.0F;
         model.field_78115_e.field_78808_h = 0.0F;
         model.field_78123_h.field_78808_h = 0.0F;
         model.field_78124_i.field_78808_h = 0.0F;
      }

      if (!skipRender) {
         if (HeroTracker.isTracking(entity)) {
            if (DisplayEntity.isStatic(entity)) {
               for (ModelRenderer modelRenderer : model.field_78092_r) {
                  modelRenderer.field_78795_f = 0.0F;
                  modelRenderer.field_78796_g = 0.0F;
                  modelRenderer.field_78808_h = 0.0F;
               }

               return;
            }

            if (entity instanceof EntityDisplayHologramClient && !((EntityDisplayHologramClient)entity).displayStand.idleAnimations) {
               model.field_78112_f.field_78808_h = model.field_78112_f.field_78808_h - (MathHelper.func_76134_b(ticks * 0.09F) * 0.05F + 0.05F);
               model.field_78113_g.field_78808_h = model.field_78113_g.field_78808_h + (MathHelper.func_76134_b(ticks * 0.09F) * 0.05F + 0.05F);
               model.field_78112_f.field_78795_f = model.field_78112_f.field_78795_f - MathHelper.func_76126_a(ticks * 0.067F) * 0.05F;
               model.field_78113_g.field_78795_f = model.field_78113_g.field_78795_f + MathHelper.func_76126_a(ticks * 0.067F) * 0.05F;
            }

            if (entity instanceof EntityPlayer && SpeedsterHelper.isOnTreadmill((EntityPlayer)entity)) {
               limbSwing = getLimbSwing(Vars.TREADMILL_LIMB_PROGRESS.interpolate(entity), (EntityLivingBase)entity);
               limbSwingAmount = getLimbSwingAmount(Vars.TREADMILL_LIMB_FACTOR.interpolate(entity), (EntityLivingBase)entity);
               model.field_78123_h.field_78795_f = MathHelper.func_76134_b(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
               model.field_78124_i.field_78795_f = MathHelper.func_76134_b(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
               model.field_78112_f.field_78795_f = MathHelper.func_76134_b(limbSwing * 0.6662F + (float) Math.PI) * 2.0F * limbSwingAmount * 0.5F;
               model.field_78113_g.field_78795_f = MathHelper.func_76134_b(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
               model.field_78123_h.field_78796_g = 0.0F;
               model.field_78124_i.field_78796_g = 0.0F;
               model.field_78112_f.field_78808_h = 0.0F;
               model.field_78113_g.field_78808_h = 0.0F;
            }
         }

         if (entity instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase)entity;
            ItemStack heldItem = living.func_70694_bm();
            float aiming = Vars.AIMING_TIMER.interpolate(living);
            float renderYawOffset = SHRenderHelper.interpolate(living.field_70761_aq, living.field_70760_ar);
            Vec3 motion = SHClientUtils.getMotion(living);
            Vec3 look = living.func_70676_i(ClientRenderHandler.renderTick);
            AnimationState state = null;
            if (iter == null || renderer.getDefaultAnimationPriority(DefaultAnimation.SWING) == null) {
               applyOffHandSwingAnimation(model, living);
            }

            if (iter != null) {
               model.field_78095_p = prevOnGround;
               model.field_78118_o = prevAiming;
               state = Vars.PLAYER_ANIMATION.get(living);
               renderer.applyAngles(
                  living, motion, look, true, model, state, heldItem, aiming, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch
               );
            }

            if (heldItem != null && heldItem.func_77973_b() instanceof IAnimatedItem) {
               IAnimatedItem animatedItem = (IAnimatedItem)heldItem.func_77973_b();
               if (iter == null || renderer.getDefaultAnimationPriority(animatedItem.getAnimationType(heldItem)) == null) {
                  animatedItem.applyItemAnimations(
                     model, living, heldItem, motion, look, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch, aiming
                  );
               }
            }

            if (iter != null) {
               float t = Vars.GLIDING_TIMER.interpolate(living);
               if (t > 0.0F) {
                  t = FiskMath.curve(t);
                  float f = living.func_70678_g(ClientRenderHandler.renderTick);
                  f = 1.0F - (f > 0.5F ? 1.0F - f : f) * 2.0F;
                  float f1 = 1.0F;
                  if (motion.field_72448_b < 0.0) {
                     Vec3 m = motion.func_72432_b();
                     f1 = 1.0F - (float)Math.pow(-m.field_72448_b, 1.5);
                  }

                  model.field_78116_c.field_78795_f = model.field_78114_d.field_78795_f = model.field_78116_c.field_78795_f * (1.0F - t)
                     - t * (float) (Math.PI / 4);
                  boolean wingsuit = renderer.hasEffect(HeroEffectWingsuit.class)
                     || renderer.hasEffect(com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectWingsuit.class);
                  if (model.field_78118_o) {
                     float f2 = SHPredicates.GLIDING_FLIGHT2.test(living, iter) ? t : 1.0F;
                     model.field_78112_f.field_78795_f = FiskMath.lerp(model.field_78112_f.field_78795_f, -t * (float) (Math.PI * 3.0 / 4.0), f2);
                     model.field_78113_g.field_78795_f = FiskMath.lerp(model.field_78113_g.field_78795_f, -t * (float) (Math.PI * 3.0 / 4.0), f2);
                  } else if (iter != null && (heldItem == null || heldItem.func_77973_b() != ModItems.captainAmericasShield || wingsuit)) {
                     float f2 = f1 * -1.570796F - (1.0F - f1) * 0.261799F;
                     if (!renderer.hasEffect(HeroEffectCape.class)
                        && !renderer.hasEffect(com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectCape.class)) {
                        if (wingsuit) {
                           model.field_78112_f.field_78808_h = (float)(model.field_78112_f.field_78808_h - t * f2 * 0.8 * f);
                           model.field_78112_f.field_78795_f = (float)(model.field_78112_f.field_78795_f + t * 0.25 * f);
                           model.field_78113_g.field_78808_h = (float)(model.field_78113_g.field_78808_h + t * f2 * 0.8);
                           model.field_78113_g.field_78795_f = (float)(model.field_78113_g.field_78795_f + t * 0.25);
                           if (model.field_78119_l != 0) {
                              model.field_78113_g.field_78795_f = model.field_78113_g.field_78795_f + (float) (Math.PI / 10) * model.field_78119_l;
                           }

                           if (model.field_78120_m != 0) {
                              model.field_78112_f.field_78795_f = model.field_78112_f.field_78795_f + (float) (Math.PI / 10) * model.field_78120_m;
                           }

                           model.field_78123_h.field_78808_h = (float)(model.field_78123_h.field_78808_h - t * f2 * 0.1 * f);
                           model.field_78123_h.field_78795_f = (float)(model.field_78123_h.field_78795_f + t * 0.15 * f);
                           model.field_78124_i.field_78808_h = (float)(model.field_78124_i.field_78808_h + t * f2 * 0.1);
                           model.field_78124_i.field_78795_f = (float)(model.field_78124_i.field_78795_f + t * 0.15);
                        } else {
                           float f3 = SHRenderHelper.interpolate(living.field_70177_z - living.field_70761_aq, living.field_70126_B - living.field_70760_ar)
                              / 180.0F;
                           if (model.field_78120_m == 0) {
                              model.field_78112_f.field_78808_h = (float)(model.field_78112_f.field_78808_h - t * f2 * 0.8 * f);
                              model.field_78112_f.field_78795_f = (float)(model.field_78112_f.field_78795_f + (t * 0.2 - f3 * 0.4) * f);
                           }

                           if (model.field_78119_l == 0) {
                              model.field_78113_g.field_78808_h = (float)(model.field_78113_g.field_78808_h + t * f2 * 0.8);
                              model.field_78113_g.field_78795_f = (float)(model.field_78113_g.field_78795_f + (t * 0.2 + f3 * 0.4));
                           }
                        }
                     } else {
                        if (model.field_78120_m == 0) {
                           model.field_78112_f.field_78808_h = (float)(model.field_78112_f.field_78808_h - t * f2 * 0.8 * f);
                           model.field_78112_f.field_78795_f = (float)(model.field_78112_f.field_78795_f - t * 0.025 * f);
                        }

                        if (model.field_78119_l == 0) {
                           model.field_78113_g.field_78808_h = (float)(model.field_78113_g.field_78808_h + t * f2 * 0.8);
                           model.field_78113_g.field_78795_f = (float)(model.field_78113_g.field_78795_f - t * 0.025);
                        }
                     }
                  }
               }

               renderer.applyAngles(
                  living, motion, look, false, model, state, heldItem, aiming, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch
               );
            }

            float t = Vars.LIGHTSOUT_TIMER.interpolate(living);
            if (t > 0.0F) {
               t = FiskMath.curve(FiskMath.animate(t, 1.0F, 0.0F, 0.3F, 0.2F));
               model.field_78112_f.field_78795_f = FiskMath.lerp(model.field_78112_f.field_78795_f, -3.1F, t);
               model.field_78112_f.field_78808_h = FiskMath.lerp(model.field_78112_f.field_78808_h, -0.2F, t);
               model.field_78112_f.field_78796_g *= 1.0F - t;
               model.field_78116_c.field_78795_f = FiskMath.lerp(model.field_78116_c.field_78795_f, -1.2F, t);
               model.field_78116_c.field_78796_g = FiskMath.lerp(model.field_78116_c.field_78796_g, 0.5F, t);
            }
         }

         model.field_78114_d.field_78800_c = model.field_78116_c.field_78800_c;
         model.field_78114_d.field_78797_d = model.field_78116_c.field_78797_d;
         model.field_78114_d.field_78798_e = model.field_78116_c.field_78798_e;
         model.field_78114_d.field_78795_f = model.field_78116_c.field_78795_f;
         model.field_78114_d.field_78796_g = model.field_78116_c.field_78796_g;
         model.field_78114_d.field_78808_h = model.field_78116_c.field_78808_h;
      }
   }

   private static void applyOffHandSwingAnimation(ModelBiped model, EntityLivingBase entity) {
      float t = SHRenderHooks.getSwingProgress(entity, ClientRenderHandler.renderTick);
      if (t > 0.0F) {
         if (model.field_78115_e.field_78796_g != 0.0F) {
            model.field_78113_g.field_78796_g = model.field_78113_g.field_78796_g - model.field_78115_e.field_78796_g;
            model.field_78113_g.field_78795_f = model.field_78113_g.field_78795_f - model.field_78115_e.field_78796_g;
         }

         model.field_78115_e.field_78796_g = model.field_78115_e.field_78796_g
            - MathHelper.func_76126_a(MathHelper.func_76129_c(t) * (float) Math.PI * 2.0F) * 0.2F;
         model.field_78112_f.field_78798_e = model.field_78112_f.field_78798_e + MathHelper.func_76126_a(model.field_78115_e.field_78796_g) * 5.0F;
         model.field_78112_f.field_78800_c = model.field_78112_f.field_78800_c - (MathHelper.func_76134_b(model.field_78115_e.field_78796_g) * 5.0F - 5.0F);
         model.field_78113_g.field_78798_e = model.field_78113_g.field_78798_e - MathHelper.func_76126_a(model.field_78115_e.field_78796_g) * 5.0F;
         model.field_78113_g.field_78800_c = model.field_78113_g.field_78800_c + (MathHelper.func_76134_b(model.field_78115_e.field_78796_g) * 5.0F - 5.0F);
         model.field_78112_f.field_78796_g = model.field_78112_f.field_78796_g + model.field_78115_e.field_78796_g;
         model.field_78112_f.field_78795_f = model.field_78112_f.field_78795_f + model.field_78115_e.field_78796_g;
         float f = 1.0F - t;
         f = 1.0F - f * f * f;
         double f1 = MathHelper.func_76126_a(f * (float) Math.PI) * 1.2;
         double f2 = MathHelper.func_76126_a(t * (float) Math.PI) * -(model.field_78116_c.field_78795_f - 0.7F) * 0.75F;
         model.field_78113_g.field_78795_f = (float)(model.field_78113_g.field_78795_f - (f1 + f2));
         model.field_78113_g.field_78796_g = model.field_78113_g.field_78796_g + model.field_78115_e.field_78796_g * 3.0F;
         model.field_78113_g.field_78808_h = model.field_78113_g.field_78808_h + MathHelper.func_76126_a(t * (float) Math.PI) * 0.4F;
      }
   }

   public static void applySwingAnimations(ModelBiped model, EntityLivingBase entity) {
      if (model.field_78095_p > -9990.0F) {
         model.field_78115_e.field_78796_g = model.field_78115_e.field_78796_g
            + MathHelper.func_76126_a(MathHelper.func_76129_c(model.field_78095_p) * (float) Math.PI * 2.0F) * 0.2F;
         model.field_78112_f.field_78798_e = model.field_78112_f.field_78798_e + MathHelper.func_76126_a(model.field_78115_e.field_78796_g) * 5.0F;
         model.field_78112_f.field_78800_c = model.field_78112_f.field_78800_c - (MathHelper.func_76134_b(model.field_78115_e.field_78796_g) * 5.0F - 5.0F);
         model.field_78113_g.field_78798_e = model.field_78113_g.field_78798_e - MathHelper.func_76126_a(model.field_78115_e.field_78796_g) * 5.0F;
         model.field_78113_g.field_78800_c = model.field_78113_g.field_78800_c + (MathHelper.func_76134_b(model.field_78115_e.field_78796_g) * 5.0F - 5.0F);
         model.field_78112_f.field_78796_g = model.field_78112_f.field_78796_g + model.field_78115_e.field_78796_g;
         model.field_78113_g.field_78796_g = model.field_78113_g.field_78796_g + model.field_78115_e.field_78796_g;
         model.field_78113_g.field_78795_f = model.field_78113_g.field_78795_f + model.field_78115_e.field_78796_g;
         float f = 1.0F - model.field_78095_p;
         f = MathHelper.func_76126_a((1.0F - f * f * f) * (float) Math.PI);
         float f1 = MathHelper.func_76126_a(model.field_78095_p * (float) Math.PI) * -(model.field_78116_c.field_78795_f - 0.7F) * 0.75F;
         model.field_78112_f.field_78795_f = (float)(model.field_78112_f.field_78795_f - (f * 1.2 + f1));
         model.field_78112_f.field_78796_g = model.field_78112_f.field_78796_g + model.field_78115_e.field_78796_g * 2.0F;
         model.field_78112_f.field_78808_h = model.field_78112_f.field_78808_h - MathHelper.func_76126_a(model.field_78095_p * (float) Math.PI) * 0.4F;
      }

      applyOffHandSwingAnimation(model, entity);
   }

   public static void applyAimedBowAnimation(ModelBiped model, float ticks) {
      if (model.field_78118_o) {
         model.field_78112_f.field_78808_h = 0.0F;
         model.field_78113_g.field_78808_h = 0.0F;
         model.field_78112_f.field_78796_g = model.field_78116_c.field_78796_g - 0.1F;
         model.field_78113_g.field_78796_g = model.field_78116_c.field_78796_g + 0.5F;
         model.field_78112_f.field_78795_f = model.field_78116_c.field_78795_f - (float) (Math.PI / 2);
         model.field_78113_g.field_78795_f = model.field_78116_c.field_78795_f - (float) (Math.PI / 2);
         model.field_78112_f.field_78808_h = model.field_78112_f.field_78808_h + (MathHelper.func_76134_b(ticks * 0.09F) * 0.05F + 0.05F);
         model.field_78113_g.field_78808_h = model.field_78113_g.field_78808_h - (MathHelper.func_76134_b(ticks * 0.09F) * 0.05F + 0.05F);
         model.field_78112_f.field_78795_f = model.field_78112_f.field_78795_f + MathHelper.func_76126_a(ticks * 0.067F) * 0.05F;
         model.field_78113_g.field_78795_f = model.field_78113_g.field_78795_f - MathHelper.func_76126_a(ticks * 0.067F) * 0.05F;
      }
   }

   public static void rotateCorpse(EntityPlayer player, float partialTicks) {
      Vec3 motion = SHClientUtils.getMotion(player);
      rotateGliding(player, motion, GLProxy.RENDER, partialTicks);
      int id = Vars.WEB_ROPE_ID.get(player);
      Entity rope;
      float timer;
      if (id > -1 && (timer = SHClientUtils.getWebSwingTimer(player)) > 0.0F && (rope = player.field_70170_p.func_73045_a(id)) instanceof EntityWebRope) {
         double dx = SHRenderHelper.interpolate(rope.field_70165_t, rope.field_70169_q)
            - SHRenderHelper.interpolate(player.field_70165_t, player.field_70169_q);
         double dy = SHRenderHelper.interpolate(rope.field_70163_u, rope.field_70167_r)
            + rope.field_70131_O / 2.0F
            - SHRenderHelper.interpolate(player.field_70163_u, player.field_70167_r)
            - Vectors.getOffset(player);
         double dz = SHRenderHelper.interpolate(rope.field_70161_v, rope.field_70166_s)
            - SHRenderHelper.interpolate(player.field_70161_v, player.field_70166_s);
         rotateWebSwing(player, motion, GLProxy.RENDER, dx, dy, dz, timer, partialTicks);
      }

      applyRotations(player, motion, GLProxy.RENDER, partialTicks);
   }

   public static void applyRotations(EntityLivingBase entity, Vec3 motion, GLProxy gl, float partialTicks) {
      HeroIteration iter = HeroTracker.iter(entity);
      if (iter != null) {
         float limbSwingAmount = SHRenderHelper.interpolate(entity.field_70721_aZ, entity.field_70722_aY);
         float limbSwing = entity.field_70754_ba - entity.field_70721_aZ * (1.0F - partialTicks);
         float scale = gl != GLProxy.RENDER && iter != null ? Vars.SCALE.interpolate(entity, partialTicks) : 1.0F;
         HeroRenderer.get(iter, entity)
            .applyRotations(
               entity,
               motion,
               entity.func_70676_i(partialTicks),
               gl,
               Vars.PLAYER_ANIMATION.get(entity),
               scale,
               limbSwing,
               limbSwingAmount,
               entity.field_70173_aa + partialTicks,
               SHRenderHelper.interpolate(entity.field_70761_aq, entity.field_70760_ar),
               SHRenderHelper.interpolate(entity.field_70177_z, entity.field_70126_B),
               SHRenderHelper.interpolate(entity.field_70125_A, entity.field_70127_C)
            );
      }
   }

   public static void rotateGliding(EntityLivingBase entity, Vec3 motion, GLProxy gl, float partialTicks) {
      float f = Vars.GLIDING_TIMER.interpolate(entity, partialTicks);
      boolean flag = SHPredicates.GLIDING_FLIGHT2.test(entity);
      if (f > 0.0F || flag) {
         f = FiskMath.curve(f);
         Vec3 look = entity.func_70676_i(partialTicks);
         double vel = motion.field_72450_a * motion.field_72450_a + motion.field_72449_c * motion.field_72449_c;
         double dir = look.field_72450_a * look.field_72450_a + look.field_72449_c * look.field_72449_c;
         float f1 = 0.0F;
         float f2;
         if (flag && (f2 = Vars.WING_ANIMATION_TIMER.interpolate(entity, partialTicks)) > 0.0F) {
            f1 = MathHelper.func_76129_c(FiskMath.curve(Math.min(MathHelper.func_76133_a(vel) / 4.0F, 1.0F))) * f2;
         }

         gl.rotate((f - (1.0F - f) * f1 * 0.4F) * -(entity.field_70125_A + 90.0F), 1.0, 0.0, 0.0);
         if (f > 0.0F && vel > 0.0 && dir > 0.0) {
            double d = (motion.field_72450_a * look.field_72450_a + motion.field_72449_c * look.field_72449_c) / Math.sqrt(vel * dir);
            double d1 = motion.field_72450_a * look.field_72449_c - motion.field_72449_c * look.field_72450_a;
            gl.rotate(Math.signum(d1) * Math.acos(d) * 180.0 / Math.PI, 0.0, 1.0, 0.0);
         }
      }
   }

   public static void rotateWebSwing(EntityLivingBase entity, Vec3 motion, GLProxy gl, double dx, double dy, double dz, float timer, float partialTicks) {
      double yaw = Math.toRadians(SHRenderHelper.interpolate(entity.field_70177_z, entity.field_70126_B));
      double l = motion.func_72433_c();
      Vec3 v = Vectors.rotateAroundY(Vec3.func_72443_a(0.0, 0.0, 1.0), yaw);
      motion = Vectors.add(motion.func_72432_b(), entity.func_70676_i(partialTicks));
      motion = Vectors.interpolate(motion, v, Math.min(l, 1.0));
      double vert = MathHelper.func_76133_a(motion.field_72450_a * motion.field_72450_a + motion.field_72449_c * motion.field_72449_c);
      float yOffset = 1.62F * (gl == GLProxy.RENDER ? 1.0F : Vars.SCALE.interpolate(entity));
      timer = FiskMath.curve(timer);
      gl.translate(0.0, yOffset, 0.0);
      gl.rotate(Math.toDegrees(Math.atan2(motion.field_72448_b, vert)) * timer, 1.0, 0.0, 0.0);
      gl.rotate(
         Vectors.rotateAroundY(Vectors.multiply(Vec3.func_72443_a(dx, 0.0, dz).func_72432_b(), MathHelper.func_76133_a(dx * dx + dy * dy + dz * dz)), yaw).field_72450_a
            * Math.min(l, 1.0)
            * timer,
         0.0,
         0.0,
         1.0
      );
      gl.translate(0.0, -yOffset, 0.0);
   }

   public static float getLimbSwing(float limbSwing, EntityLivingBase entity) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         Hero hero = HeroTracker.get(player);
         if (SpeedsterHelper.hasSuperSpeed(player) && (SpeedsterHelper.isOnTreadmill(player) || Vars.SPEEDING.get(player))) {
            float f = Math.max(SpeedsterHelper.getPlayerTopSpeed(player) / 40.0F, 1.0F);
            limbSwing *= Math.min(f, 5.0F);
         }
      }

      if (Vars.TENTACLE_LIFT.get(entity)) {
         limbSwing *= 0.35F;
      }

      return limbSwing;
   }

   public static float getLimbSwingAmount(float limbSwingAmount, EntityLivingBase entity) {
      float f = Vars.WING_ANIMATION_TIMER.interpolate(entity);
      if (f > 0.0F) {
         limbSwingAmount *= 1.0F - FiskMath.curve(f);
      }

      if (Vars.TENTACLE_LIFT.get(entity)) {
         limbSwingAmount *= 0.35F;
      }

      return limbSwingAmount;
   }
}

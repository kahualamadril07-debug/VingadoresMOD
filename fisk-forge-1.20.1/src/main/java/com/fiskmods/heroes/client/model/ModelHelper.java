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
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class ModelHelper {
   private static final WeakHashMap<UUID, Supplier<HumanoidModel>> MODEL = new WeakHashMap<>();
   public static boolean disableFirstPerson;
   private static boolean skipRender;
   private static boolean prevAiming;
   private static float prevOnGround;
   private static HeroIteration iter;
   private static HeroRenderer renderer;

   public ModelHelper() {
   }

   public static HumanoidModel getModel(Entity entity) {
      return MODEL.getOrDefault(entity.getUniqueID(), () -> null).get();
   }

   public static void renderBipedPre(
      HumanoidModel model, Entity entity, float limbSwing, float limbSwingAmount, float ticks, float rotationYaw, float rotationPitch, float scale
   ) {
      if (FiskHeroes.isBattlegearLoaded) {
         BattlegearRenderHelper.moveOffHandArm(entity, model, scale);
      }

      if (entity != null) {
         float onGround = model.swingProgress;
         boolean isChild = model.isChild;
         boolean isRiding = model.isRiding;
         boolean aimedBow = model.aimedBow;
         boolean isSneak = model.isSneak;
         int itemLeft = model.heldItemLeft;
         int itemRight = model.heldItemRight;
         MODEL.put(entity.getUniqueID(), () -> {
            model.swingProgress = onGround;
            model.isChild = isChild;
            model.isRiding = isRiding;
            model.aimedBow = aimedBow;
            model.isSneak = isSneak;
            model.heldItemLeft = itemLeft;
            model.heldItemRight = itemRight;
            disableFirstPerson = true;
            model.setRotationAngles(limbSwing, limbSwingAmount, ticks, rotationYaw, rotationPitch, scale, entity);
            disableFirstPerson = false;
            return model;
         });
      }
   }

   public static void setRotationAnglesPre(
      HumanoidModel model, float limbSwing, float limbSwingAmount, float ticks, float rotationYaw, float rotationPitch, float scale, Entity entity1
   ) {
      if (!(skipRender = disableFirstPerson && FiskHeroes.proxy.isClientPlayer(entity1) && Minecraft.getMinecraft().gameSettings.thirdPersonView == 0)) {
         if (entity1 instanceof Player && ((Player)entity1).isUsingItem()) {
            ItemStack heldItem = ((Player)entity1).getHeldItem();
            if (heldItem != null && heldItem.getItem() == ModItems.captainAmericasShield) {
               model.heldItemRight = 0;
            }
         }

         if (entity1 instanceof LivingEntity) {
            LivingEntity entity = (LivingEntity)entity1;
            iter = HeroTracker.iter(entity);
            renderer = HeroRenderer.get(iter, entity);
            if (iter != null) {
               prevOnGround = model.swingProgress;
               prevAiming = model.aimedBow;
               if (renderer.getDefaultAnimationPriority(DefaultAnimation.SWING) != null) {
                  model.bipedBody.rotateAngleY = 0.0F;
                  model.bipedRightArm.rotationPointZ = 0.0F;
                  model.bipedRightArm.rotationPointX = -5.0F;
                  model.bipedLeftArm.rotationPointZ = 0.0F;
                  model.bipedLeftArm.rotationPointX = 5.0F;
                  model.bipedRightArm.rotateAngleZ = 0.0F;
                  model.swingProgress = -Float.MIN_VALUE;
               }

               if (renderer.getDefaultAnimationPriority(DefaultAnimation.AIMING) != null) {
                  model.aimedBow = false;
               }
            }
         }
      }
   }

   public static void setRotationAngles(
      HumanoidModel model, float limbSwing, float limbSwingAmount, float ticks, float rotationYaw, float rotationPitch, float scale, Entity entity
   ) {
      if (HeroTracker.isTracking(entity)) {
         model.bipedHead.rotationPointX = 0.0F;
         model.bipedHead.rotationPointZ = 0.0F;
         model.bipedBody.rotationPointX = 0.0F;
         model.bipedBody.rotationPointY = 0.0F;
         model.bipedBody.rotationPointZ = 0.0F;
         model.bipedRightArm.rotationPointY = 2.0F;
         model.bipedLeftArm.rotationPointY = 2.0F;
         model.bipedRightLeg.rotationPointX = -2.0F;
         model.bipedLeftLeg.rotationPointX = 2.0F;
         model.bipedHead.rotateAngleZ = 0.0F;
         model.bipedBody.rotateAngleZ = 0.0F;
         model.bipedRightLeg.rotateAngleZ = 0.0F;
         model.bipedLeftLeg.rotateAngleZ = 0.0F;
      }

      if (!skipRender) {
         if (HeroTracker.isTracking(entity)) {
            if (DisplayEntity.isStatic(entity)) {
               for (ModelRenderer modelRenderer : model.boxList) {
                  modelRenderer.rotateAngleX = 0.0F;
                  modelRenderer.rotateAngleY = 0.0F;
                  modelRenderer.rotateAngleZ = 0.0F;
               }

               return;
            }

            if (entity instanceof EntityDisplayHologramClient && !((EntityDisplayHologramClient)entity).displayStand.idleAnimations) {
               model.bipedRightArm.rotateAngleZ = model.bipedRightArm.rotateAngleZ - (Mth.cos(ticks * 0.09F) * 0.05F + 0.05F);
               model.bipedLeftArm.rotateAngleZ = model.bipedLeftArm.rotateAngleZ + (Mth.cos(ticks * 0.09F) * 0.05F + 0.05F);
               model.bipedRightArm.rotateAngleX = model.bipedRightArm.rotateAngleX - Mth.sin(ticks * 0.067F) * 0.05F;
               model.bipedLeftArm.rotateAngleX = model.bipedLeftArm.rotateAngleX + Mth.sin(ticks * 0.067F) * 0.05F;
            }

            if (entity instanceof Player && SpeedsterHelper.isOnTreadmill((Player)entity)) {
               limbSwing = getLimbSwing(Vars.TREADMILL_LIMB_PROGRESS.interpolate(entity), (LivingEntity)entity);
               limbSwingAmount = getLimbSwingAmount(Vars.TREADMILL_LIMB_FACTOR.interpolate(entity), (LivingEntity)entity);
               model.bipedRightLeg.rotateAngleX = Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
               model.bipedLeftLeg.rotateAngleX = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F * limbSwingAmount;
               model.bipedRightArm.rotateAngleX = Mth.cos(limbSwing * 0.6662F + (float) Math.PI) * 2.0F * limbSwingAmount * 0.5F;
               model.bipedLeftArm.rotateAngleX = Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
               model.bipedRightLeg.rotateAngleY = 0.0F;
               model.bipedLeftLeg.rotateAngleY = 0.0F;
               model.bipedRightArm.rotateAngleZ = 0.0F;
               model.bipedLeftArm.rotateAngleZ = 0.0F;
            }
         }

         if (entity instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)entity;
            ItemStack heldItem = living.getHeldItem();
            float aiming = Vars.AIMING_TIMER.interpolate(living);
            float renderYawOffset = SHRenderHelper.interpolate(living.renderYawOffset, living.prevRenderYawOffset);
            Vec3 motion = SHClientUtils.getMotion(living);
            Vec3 look = living.getLook(ClientRenderHandler.renderTick);
            AnimationState state = null;
            if (iter == null || renderer.getDefaultAnimationPriority(DefaultAnimation.SWING) == null) {
               applyOffHandSwingAnimation(model, living);
            }

            if (iter != null) {
               model.swingProgress = prevOnGround;
               model.aimedBow = prevAiming;
               state = Vars.PLAYER_ANIMATION.get(living);
               renderer.applyAngles(
                  living, motion, look, true, model, state, heldItem, aiming, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch
               );
            }

            if (heldItem != null && heldItem.getItem() instanceof IAnimatedItem) {
               IAnimatedItem animatedItem = (IAnimatedItem)heldItem.getItem();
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
                  float f = living.getSwingProgress(ClientRenderHandler.renderTick);
                  f = 1.0F - (f > 0.5F ? 1.0F - f : f) * 2.0F;
                  float f1 = 1.0F;
                  if (motion.yCoord < 0.0) {
                     Vec3 m = motion.normalize();
                     f1 = 1.0F - (float)Math.pow(-m.yCoord, 1.5);
                  }

                  model.bipedHead.rotateAngleX = model.bipedHeadwear.rotateAngleX = model.bipedHead.rotateAngleX * (1.0F - t)
                     - t * (float) (Math.PI / 4);
                  boolean wingsuit = renderer.hasEffect(HeroEffectWingsuit.class)
                     || renderer.hasEffect(com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectWingsuit.class);
                  if (model.aimedBow) {
                     float f2 = SHPredicates.GLIDING_FLIGHT2.test(living, iter) ? t : 1.0F;
                     model.bipedRightArm.rotateAngleX = FiskMath.lerp(model.bipedRightArm.rotateAngleX, -t * (float) (Math.PI * 3.0 / 4.0), f2);
                     model.bipedLeftArm.rotateAngleX = FiskMath.lerp(model.bipedLeftArm.rotateAngleX, -t * (float) (Math.PI * 3.0 / 4.0), f2);
                  } else if (iter != null && (heldItem == null || heldItem.getItem() != ModItems.captainAmericasShield || wingsuit)) {
                     float f2 = f1 * -1.570796F - (1.0F - f1) * 0.261799F;
                     if (!renderer.hasEffect(HeroEffectCape.class)
                        && !renderer.hasEffect(com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectCape.class)) {
                        if (wingsuit) {
                           model.bipedRightArm.rotateAngleZ = (float)(model.bipedRightArm.rotateAngleZ - t * f2 * 0.8 * f);
                           model.bipedRightArm.rotateAngleX = (float)(model.bipedRightArm.rotateAngleX + t * 0.25 * f);
                           model.bipedLeftArm.rotateAngleZ = (float)(model.bipedLeftArm.rotateAngleZ + t * f2 * 0.8);
                           model.bipedLeftArm.rotateAngleX = (float)(model.bipedLeftArm.rotateAngleX + t * 0.25);
                           if (model.heldItemLeft != 0) {
                              model.bipedLeftArm.rotateAngleX = model.bipedLeftArm.rotateAngleX + (float) (Math.PI / 10) * model.heldItemLeft;
                           }

                           if (model.heldItemRight != 0) {
                              model.bipedRightArm.rotateAngleX = model.bipedRightArm.rotateAngleX + (float) (Math.PI / 10) * model.heldItemRight;
                           }

                           model.bipedRightLeg.rotateAngleZ = (float)(model.bipedRightLeg.rotateAngleZ - t * f2 * 0.1 * f);
                           model.bipedRightLeg.rotateAngleX = (float)(model.bipedRightLeg.rotateAngleX + t * 0.15 * f);
                           model.bipedLeftLeg.rotateAngleZ = (float)(model.bipedLeftLeg.rotateAngleZ + t * f2 * 0.1);
                           model.bipedLeftLeg.rotateAngleX = (float)(model.bipedLeftLeg.rotateAngleX + t * 0.15);
                        } else {
                           float f3 = SHRenderHelper.interpolate(living.rotationYaw - living.renderYawOffset, living.prevRotationYaw - living.prevRenderYawOffset)
                              / 180.0F;
                           if (model.heldItemRight == 0) {
                              model.bipedRightArm.rotateAngleZ = (float)(model.bipedRightArm.rotateAngleZ - t * f2 * 0.8 * f);
                              model.bipedRightArm.rotateAngleX = (float)(model.bipedRightArm.rotateAngleX + (t * 0.2 - f3 * 0.4) * f);
                           }

                           if (model.heldItemLeft == 0) {
                              model.bipedLeftArm.rotateAngleZ = (float)(model.bipedLeftArm.rotateAngleZ + t * f2 * 0.8);
                              model.bipedLeftArm.rotateAngleX = (float)(model.bipedLeftArm.rotateAngleX + (t * 0.2 + f3 * 0.4));
                           }
                        }
                     } else {
                        if (model.heldItemRight == 0) {
                           model.bipedRightArm.rotateAngleZ = (float)(model.bipedRightArm.rotateAngleZ - t * f2 * 0.8 * f);
                           model.bipedRightArm.rotateAngleX = (float)(model.bipedRightArm.rotateAngleX - t * 0.025 * f);
                        }

                        if (model.heldItemLeft == 0) {
                           model.bipedLeftArm.rotateAngleZ = (float)(model.bipedLeftArm.rotateAngleZ + t * f2 * 0.8);
                           model.bipedLeftArm.rotateAngleX = (float)(model.bipedLeftArm.rotateAngleX - t * 0.025);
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
               model.bipedRightArm.rotateAngleX = FiskMath.lerp(model.bipedRightArm.rotateAngleX, -3.1F, t);
               model.bipedRightArm.rotateAngleZ = FiskMath.lerp(model.bipedRightArm.rotateAngleZ, -0.2F, t);
               model.bipedRightArm.rotateAngleY *= 1.0F - t;
               model.bipedHead.rotateAngleX = FiskMath.lerp(model.bipedHead.rotateAngleX, -1.2F, t);
               model.bipedHead.rotateAngleY = FiskMath.lerp(model.bipedHead.rotateAngleY, 0.5F, t);
            }
         }

         model.bipedHeadwear.rotationPointX = model.bipedHead.rotationPointX;
         model.bipedHeadwear.rotationPointY = model.bipedHead.rotationPointY;
         model.bipedHeadwear.rotationPointZ = model.bipedHead.rotationPointZ;
         model.bipedHeadwear.rotateAngleX = model.bipedHead.rotateAngleX;
         model.bipedHeadwear.rotateAngleY = model.bipedHead.rotateAngleY;
         model.bipedHeadwear.rotateAngleZ = model.bipedHead.rotateAngleZ;
      }
   }

   private static void applyOffHandSwingAnimation(HumanoidModel model, LivingEntity entity) {
      float t = SHRenderHooks.getSwingProgress(entity, ClientRenderHandler.renderTick);
      if (t > 0.0F) {
         if (model.bipedBody.rotateAngleY != 0.0F) {
            model.bipedLeftArm.rotateAngleY = model.bipedLeftArm.rotateAngleY - model.bipedBody.rotateAngleY;
            model.bipedLeftArm.rotateAngleX = model.bipedLeftArm.rotateAngleX - model.bipedBody.rotateAngleY;
         }

         model.bipedBody.rotateAngleY = model.bipedBody.rotateAngleY
            - Mth.sin(Mth.sqrt_float(t) * (float) Math.PI * 2.0F) * 0.2F;
         model.bipedRightArm.rotationPointZ = model.bipedRightArm.rotationPointZ + Mth.sin(model.bipedBody.rotateAngleY) * 5.0F;
         model.bipedRightArm.rotationPointX = model.bipedRightArm.rotationPointX - (Mth.cos(model.bipedBody.rotateAngleY) * 5.0F - 5.0F);
         model.bipedLeftArm.rotationPointZ = model.bipedLeftArm.rotationPointZ - Mth.sin(model.bipedBody.rotateAngleY) * 5.0F;
         model.bipedLeftArm.rotationPointX = model.bipedLeftArm.rotationPointX + (Mth.cos(model.bipedBody.rotateAngleY) * 5.0F - 5.0F);
         model.bipedRightArm.rotateAngleY = model.bipedRightArm.rotateAngleY + model.bipedBody.rotateAngleY;
         model.bipedRightArm.rotateAngleX = model.bipedRightArm.rotateAngleX + model.bipedBody.rotateAngleY;
         float f = 1.0F - t;
         f = 1.0F - f * f * f;
         double f1 = Mth.sin(f * (float) Math.PI) * 1.2;
         double f2 = Mth.sin(t * (float) Math.PI) * -(model.bipedHead.rotateAngleX - 0.7F) * 0.75F;
         model.bipedLeftArm.rotateAngleX = (float)(model.bipedLeftArm.rotateAngleX - (f1 + f2));
         model.bipedLeftArm.rotateAngleY = model.bipedLeftArm.rotateAngleY + model.bipedBody.rotateAngleY * 3.0F;
         model.bipedLeftArm.rotateAngleZ = model.bipedLeftArm.rotateAngleZ + Mth.sin(t * (float) Math.PI) * 0.4F;
      }
   }

   public static void applySwingAnimations(HumanoidModel model, LivingEntity entity) {
      if (model.swingProgress > -9990.0F) {
         model.bipedBody.rotateAngleY = model.bipedBody.rotateAngleY
            + Mth.sin(Mth.sqrt_float(model.swingProgress) * (float) Math.PI * 2.0F) * 0.2F;
         model.bipedRightArm.rotationPointZ = model.bipedRightArm.rotationPointZ + Mth.sin(model.bipedBody.rotateAngleY) * 5.0F;
         model.bipedRightArm.rotationPointX = model.bipedRightArm.rotationPointX - (Mth.cos(model.bipedBody.rotateAngleY) * 5.0F - 5.0F);
         model.bipedLeftArm.rotationPointZ = model.bipedLeftArm.rotationPointZ - Mth.sin(model.bipedBody.rotateAngleY) * 5.0F;
         model.bipedLeftArm.rotationPointX = model.bipedLeftArm.rotationPointX + (Mth.cos(model.bipedBody.rotateAngleY) * 5.0F - 5.0F);
         model.bipedRightArm.rotateAngleY = model.bipedRightArm.rotateAngleY + model.bipedBody.rotateAngleY;
         model.bipedLeftArm.rotateAngleY = model.bipedLeftArm.rotateAngleY + model.bipedBody.rotateAngleY;
         model.bipedLeftArm.rotateAngleX = model.bipedLeftArm.rotateAngleX + model.bipedBody.rotateAngleY;
         float f = 1.0F - model.swingProgress;
         f = Mth.sin((1.0F - f * f * f) * (float) Math.PI);
         float f1 = Mth.sin(model.swingProgress * (float) Math.PI) * -(model.bipedHead.rotateAngleX - 0.7F) * 0.75F;
         model.bipedRightArm.rotateAngleX = (float)(model.bipedRightArm.rotateAngleX - (f * 1.2 + f1));
         model.bipedRightArm.rotateAngleY = model.bipedRightArm.rotateAngleY + model.bipedBody.rotateAngleY * 2.0F;
         model.bipedRightArm.rotateAngleZ = model.bipedRightArm.rotateAngleZ - Mth.sin(model.swingProgress * (float) Math.PI) * 0.4F;
      }

      applyOffHandSwingAnimation(model, entity);
   }

   public static void applyAimedBowAnimation(HumanoidModel model, float ticks) {
      if (model.aimedBow) {
         model.bipedRightArm.rotateAngleZ = 0.0F;
         model.bipedLeftArm.rotateAngleZ = 0.0F;
         model.bipedRightArm.rotateAngleY = model.bipedHead.rotateAngleY - 0.1F;
         model.bipedLeftArm.rotateAngleY = model.bipedHead.rotateAngleY + 0.5F;
         model.bipedRightArm.rotateAngleX = model.bipedHead.rotateAngleX - (float) (Math.PI / 2);
         model.bipedLeftArm.rotateAngleX = model.bipedHead.rotateAngleX - (float) (Math.PI / 2);
         model.bipedRightArm.rotateAngleZ = model.bipedRightArm.rotateAngleZ + (Mth.cos(ticks * 0.09F) * 0.05F + 0.05F);
         model.bipedLeftArm.rotateAngleZ = model.bipedLeftArm.rotateAngleZ - (Mth.cos(ticks * 0.09F) * 0.05F + 0.05F);
         model.bipedRightArm.rotateAngleX = model.bipedRightArm.rotateAngleX + Mth.sin(ticks * 0.067F) * 0.05F;
         model.bipedLeftArm.rotateAngleX = model.bipedLeftArm.rotateAngleX - Mth.sin(ticks * 0.067F) * 0.05F;
      }
   }

   public static void rotateCorpse(Player player, float partialTicks) {
      Vec3 motion = SHClientUtils.getMotion(player);
      rotateGliding(player, motion, GLProxy.RENDER, partialTicks);
      int id = Vars.WEB_ROPE_ID.get(player);
      Entity rope;
      float timer;
      if (id > -1 && (timer = SHClientUtils.getWebSwingTimer(player)) > 0.0F && (rope = player.worldObj.getEntityByID(id)) instanceof EntityWebRope) {
         double dx = SHRenderHelper.interpolate(rope.posX, rope.prevPosX)
            - SHRenderHelper.interpolate(player.posX, player.prevPosX);
         double dy = SHRenderHelper.interpolate(rope.posY, rope.prevPosY)
            + rope.height / 2.0F
            - SHRenderHelper.interpolate(player.posY, player.prevPosY)
            - Vectors.getOffset(player);
         double dz = SHRenderHelper.interpolate(rope.posZ, rope.prevPosZ)
            - SHRenderHelper.interpolate(player.posZ, player.prevPosZ);
         rotateWebSwing(player, motion, GLProxy.RENDER, dx, dy, dz, timer, partialTicks);
      }

      applyRotations(player, motion, GLProxy.RENDER, partialTicks);
   }

   public static void applyRotations(LivingEntity entity, Vec3 motion, GLProxy gl, float partialTicks) {
      HeroIteration iter = HeroTracker.iter(entity);
      if (iter != null) {
         float limbSwingAmount = SHRenderHelper.interpolate(entity.limbSwingAmount, entity.prevLimbSwingAmount);
         float limbSwing = entity.limbSwing - entity.limbSwingAmount * (1.0F - partialTicks);
         float scale = gl != GLProxy.RENDER && iter != null ? Vars.SCALE.interpolate(entity, partialTicks) : 1.0F;
         HeroRenderer.get(iter, entity)
            .applyRotations(
               entity,
               motion,
               entity.getLook(partialTicks),
               gl,
               Vars.PLAYER_ANIMATION.get(entity),
               scale,
               limbSwing,
               limbSwingAmount,
               entity.ticksExisted + partialTicks,
               SHRenderHelper.interpolate(entity.renderYawOffset, entity.prevRenderYawOffset),
               SHRenderHelper.interpolate(entity.rotationYaw, entity.prevRotationYaw),
               SHRenderHelper.interpolate(entity.rotationPitch, entity.prevRotationPitch)
            );
      }
   }

   public static void rotateGliding(LivingEntity entity, Vec3 motion, GLProxy gl, float partialTicks) {
      float f = Vars.GLIDING_TIMER.interpolate(entity, partialTicks);
      boolean flag = SHPredicates.GLIDING_FLIGHT2.test(entity);
      if (f > 0.0F || flag) {
         f = FiskMath.curve(f);
         Vec3 look = entity.getLook(partialTicks);
         double vel = motion.xCoord * motion.xCoord + motion.zCoord * motion.zCoord;
         double dir = look.xCoord * look.xCoord + look.zCoord * look.zCoord;
         float f1 = 0.0F;
         float f2;
         if (flag && (f2 = Vars.WING_ANIMATION_TIMER.interpolate(entity, partialTicks)) > 0.0F) {
            f1 = Mth.sqrt_float(FiskMath.curve(Math.min(Mth.sqrt_double(vel) / 4.0F, 1.0F))) * f2;
         }

         gl.rotate((f - (1.0F - f) * f1 * 0.4F) * -(entity.rotationPitch + 90.0F), 1.0, 0.0, 0.0);
         if (f > 0.0F && vel > 0.0 && dir > 0.0) {
            double d = (motion.xCoord * look.xCoord + motion.zCoord * look.zCoord) / Math.sqrt(vel * dir);
            double d1 = motion.xCoord * look.zCoord - motion.zCoord * look.xCoord;
            gl.rotate(Math.signum(d1) * Math.acos(d) * 180.0 / Math.PI, 0.0, 1.0, 0.0);
         }
      }
   }

   public static void rotateWebSwing(LivingEntity entity, Vec3 motion, GLProxy gl, double dx, double dy, double dz, float timer, float partialTicks) {
      double yaw = Math.toRadians(SHRenderHelper.interpolate(entity.rotationYaw, entity.prevRotationYaw));
      double l = motion.lengthVector();
      Vec3 v = Vectors.rotateAroundY(Vec3.createVectorHelper(0.0, 0.0, 1.0), yaw);
      motion = Vectors.add(motion.normalize(), entity.getLook(partialTicks));
      motion = Vectors.interpolate(motion, v, Math.min(l, 1.0));
      double vert = Mth.sqrt_double(motion.xCoord * motion.xCoord + motion.zCoord * motion.zCoord);
      float yOffset = 1.62F * (gl == GLProxy.RENDER ? 1.0F : Vars.SCALE.interpolate(entity));
      timer = FiskMath.curve(timer);
      gl.translate(0.0, yOffset, 0.0);
      gl.rotate(Math.toDegrees(Math.atan2(motion.yCoord, vert)) * timer, 1.0, 0.0, 0.0);
      gl.rotate(
         Vectors.rotateAroundY(Vectors.multiply(Vec3.createVectorHelper(dx, 0.0, dz).normalize(), Mth.sqrt_double(dx * dx + dy * dy + dz * dz)), yaw).xCoord
            * Math.min(l, 1.0)
            * timer,
         0.0,
         0.0,
         1.0
      );
      gl.translate(0.0, -yOffset, 0.0);
   }

   public static float getLimbSwing(float limbSwing, LivingEntity entity) {
      if (entity instanceof Player) {
         Player player = (Player)entity;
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

   public static float getLimbSwingAmount(float limbSwingAmount, LivingEntity entity) {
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

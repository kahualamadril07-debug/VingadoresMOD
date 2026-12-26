// Port fiel do original 1.7.10 (Fase 6b) - pose/cache de modelo bipede de heroi + rotacoes de voo/web-swing.
package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.animation.GLProxy;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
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
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de ModelHelper (1.7.10) — fases 6a/6b.
 *
 * <p>NOTAS (1.21.1) vs o original:
 * - ModelBiped vira ModelBipedMultiLayer (holder de ModelPart): os campos
 *   SRG viram os nomes atuais (field_78116_c -> head, field_78800_c -> x,
 *   field_78795_f -> xRot, field_78095_p -> onGround, field_78118_o ->
 *   aimedBow, field_78119_l/m -> itemLeft/itemRight, field_78114_d
 *   (headwear do ModelBiped pai) -> hatLayer, field_78092_r (lista de
 *   pecas) -> root.getAllParts()).
 * - As interpolacoes prev/curr de limbSwing do 1.7 usam
 *   walkAnimation.speed() cru (precedente do port: WingAnimation) por nao
 *   haver prevSpeed exposto no 1.21.1.
 * - Ramos adiados com NOTA inline: BattlegearRenderHelper (mod externo),
 *   EntityDisplayHologramClient (entidade nao portada), IAnimatedItem
 *   (interface nao portada) e os efeitos Cape/Wingsuit (hasEffect da base
 *   e sempre false ate o lote hero-effect).</p>
 */
public class ModelHelper {
   private static final WeakHashMap<UUID, Supplier<ModelBipedMultiLayer>> MODEL = new WeakHashMap<>();
   public static boolean disableFirstPerson;
   private static boolean skipRender;
   private static boolean prevAiming;
   private static float prevOnGround;
   private static HeroIteration iter;
   private static HeroRenderer renderer;

   public ModelHelper() {
   }

   public static ModelBipedMultiLayer getModel(Entity entity) {
      return MODEL.getOrDefault(entity.getUUID(), () -> null).get();
   }

   public static void renderBipedPre(
      ModelBipedMultiLayer model, Entity entity, float limbSwing, float limbSwingAmount, float ticks, float rotationYaw, float rotationPitch, float scale
   ) {
      if (FiskHeroes.isBattlegearLoaded) {
         // NOTA: BattlegearRenderHelper.moveOffHandArm — mod battlegear2 nao portado
      }

      if (entity != null) {
         float onGround = model.onGround;
         boolean isChild = model.isChild;
         boolean isRiding = model.isRiding;
         boolean aimedBow = model.aimedBow;
         boolean isSneak = model.sneak;
         int itemLeft = model.itemLeft;
         int itemRight = model.itemRight;
         MODEL.put(entity.getUUID(), () -> {
            model.onGround = onGround;
            model.isChild = isChild;
            model.isRiding = isRiding;
            model.aimedBow = aimedBow;
            model.sneak = isSneak;
            model.itemLeft = itemLeft;
            model.itemRight = itemRight;
            disableFirstPerson = true;
            // NOTA: func_78087_a (setRotationAngles vanilla) do lambda vira o
            // setRotationAngles do port — o gancho que fazia essa troca no
            // 1.7 (CT) e o lote hero-render
            setRotationAngles(model, limbSwing, limbSwingAmount, ticks, rotationYaw, rotationPitch, scale, entity);
            disableFirstPerson = false;
            return model;
         });
      }
   }

   public static void setRotationAnglesPre(
      ModelBipedMultiLayer model, float limbSwing, float limbSwingAmount, float ticks, float rotationYaw, float rotationPitch, float scale, Entity entity1
   ) {
      if (!(skipRender = disableFirstPerson && FiskHeroes.proxy.isClientPlayer(entity1) && Minecraft.getInstance().options.getCameraType() == CameraType.FIRST_PERSON)) {
         if (entity1 instanceof Player && ((Player)entity1).isUsingItem()) {
            ItemStack heldItem = ((Player)entity1).getMainHandItem();
            if (heldItem != null && heldItem.getItem() == ModItems.captainAmericasShield) {
               model.itemRight = 0;
            }
         }

         if (entity1 instanceof LivingEntity) {
            LivingEntity entity = (LivingEntity)entity1;
            iter = HeroTracker.iter(entity);
            renderer = HeroRenderer.get(iter, entity);
            if (iter != null) {
               prevOnGround = model.onGround;
               prevAiming = model.aimedBow;
               if (renderer.getDefaultAnimationPriority(DefaultAnimation.SWING) != null) {
                  model.body.yRot = 0.0F;
                  model.rightArm.z = 0.0F;
                  model.rightArm.x = -5.0F;
                  model.leftArm.z = 0.0F;
                  model.leftArm.x = 5.0F;
                  model.rightArm.zRot = 0.0F;
                  model.onGround = -Float.MIN_VALUE;
               }

               if (renderer.getDefaultAnimationPriority(DefaultAnimation.AIMING) != null) {
                  model.aimedBow = false;
               }
            }
         }
      }
   }

   public static void setRotationAngles(
      ModelBipedMultiLayer model, float limbSwing, float limbSwingAmount, float ticks, float rotationYaw, float rotationPitch, float scale, Entity entity
   ) {
      if (HeroTracker.isTracking(entity)) {
         model.head.x = 0.0F;
         model.head.z = 0.0F;
         model.body.x = 0.0F;
         model.body.y = 0.0F;
         model.body.z = 0.0F;
         model.rightArm.y = 2.0F;
         model.leftArm.y = 2.0F;
         model.rightLeg.x = -2.0F;
         model.leftLeg.x = 2.0F;
         model.head.zRot = 0.0F;
         model.body.zRot = 0.0F;
         model.rightLeg.zRot = 0.0F;
         model.leftLeg.zRot = 0.0F;
      }

      if (!skipRender) {
         if (HeroTracker.isTracking(entity)) {
            if (DisplayEntity.isStatic(entity)) {
               model.root.getAllParts().forEach(modelPart -> {
                  modelPart.xRot = 0.0F;
                  modelPart.yRot = 0.0F;
                  modelPart.zRot = 0.0F;
               });
               return;
            }

            // NOTA: ramo EntityDisplayHologramClient (display stand) omitido —
            // a entidade nao foi portada ate o lote entity

            if (entity instanceof Player && SpeedsterHelper.isOnTreadmill((Player)entity)) {
               limbSwing = getLimbSwing(Vars.TREADMILL_LIMB_PROGRESS.interpolate(entity), (LivingEntity)entity);
               limbSwingAmount = getLimbSwingAmount(Vars.TREADMILL_LIMB_FACTOR.interpolate(entity), (LivingEntity)entity);
               model.rightLeg.xRot = Math.abs(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
               model.leftLeg.xRot = Math.abs(limbSwing * 0.6662F + (float)Math.PI) * 1.4F * limbSwingAmount;
               model.rightArm.xRot = Math.abs(limbSwing * 0.6662F + (float)Math.PI) * 2.0F * limbSwingAmount * 0.5F;
               model.leftArm.xRot = Math.abs(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
               model.rightLeg.yRot = 0.0F;
               model.leftLeg.yRot = 0.0F;
               model.rightArm.zRot = 0.0F;
               model.leftArm.zRot = 0.0F;
            }
         }

         if (entity instanceof LivingEntity) {
            LivingEntity living = (LivingEntity)entity;
            ItemStack heldItem = living.getMainHandItem();
            float aiming = Vars.AIMING_TIMER.interpolate(living);
            float renderYawOffset = SHRenderHelper.interpolate(living.yBodyRot, living.yBodyRotO);
            Vec3 motion = SHClientUtils.getMotion(living);
            Vec3 look = living.getViewVector(ClientRenderHandler.renderTick);
            AnimationState state = null;
            if (iter == null || renderer.getDefaultAnimationPriority(DefaultAnimation.SWING) == null) {
               applyOffHandSwingAnimation(model, living);
            }

            if (iter != null) {
               model.onGround = prevOnGround;
               model.aimedBow = prevAiming;
               state = Vars.PLAYER_ANIMATION.get(living);
               renderer.applyAngles(
                  living, motion, look, true, model, state, heldItem, aiming, limbSwing, limbSwingAmount, ticks, renderYawOffset, rotationYaw, rotationPitch
               );
            }

            // NOTA: ramo IAnimatedItem omitido — interface nao portada (lote items)

            if (iter != null) {
               float t = Vars.GLIDING_TIMER.interpolate(living);
               if (t > 0.0F) {
                  t = FiskMath.curve(t);
                  float f = living.getAttackAnim(ClientRenderHandler.renderTick);
                  f = 1.0F - (f > 0.5F ? 1.0F - f : f) * 2.0F;
                  float f1 = 1.0F;
                  if (motion.y < 0.0) {
                     Vec3 m = motion.normalize();
                     f1 = 1.0F - (float)Math.pow(-m.y, 1.5);
                  }

                  model.head.xRot = model.hatLayer.xRot = model.head.xRot * (1.0F - t) - t * (float)(Math.PI / 4);
                  boolean wingsuit = renderer.hasEffect(com.fiskmods.heroes.client.render.hero.effect.HeroEffectWingsuit.class);
                  if (model.aimedBow) {
                     float f2 = SHPredicates.GLIDING_FLIGHT2.test(living, iter) ? t : 1.0F;
                     model.rightArm.xRot = FiskMath.lerp(model.rightArm.xRot, -t * (float)(Math.PI * 3.0 / 4.0), f2);
                     model.leftArm.xRot = FiskMath.lerp(model.leftArm.xRot, -t * (float)(Math.PI * 3.0 / 4.0), f2);
                  } else if (iter != null && (heldItem == null || heldItem.getItem() != ModItems.captainAmericasShield || wingsuit)) {
                     float f2 = f1 * -1.570796F - (1.0F - f1) * 0.261799F;
                     boolean cape = renderer.hasEffect(com.fiskmods.heroes.client.render.hero.effect.HeroEffectCape.class);
                     if (!cape) {
                        if (wingsuit) {
                           model.rightArm.zRot = (float)(model.rightArm.zRot - t * f2 * 0.8 * f);
                           model.rightArm.xRot = (float)(model.rightArm.xRot + t * 0.25 * f);
                           model.leftArm.zRot = (float)(model.leftArm.zRot + t * f2 * 0.8);
                           model.leftArm.xRot = (float)(model.leftArm.xRot + t * 0.25);
                           if (model.itemLeft != 0) {
                              model.leftArm.xRot = model.leftArm.xRot + (float)(Math.PI / 10) * model.itemLeft;
                           }

                           if (model.itemRight != 0) {
                              model.rightArm.xRot = model.rightArm.xRot + (float)(Math.PI / 10) * model.itemRight;
                           }

                           model.rightLeg.zRot = (float)(model.rightLeg.zRot - t * f2 * 0.1 * f);
                           model.rightLeg.xRot = (float)(model.rightLeg.xRot + t * 0.15 * f);
                           model.leftLeg.zRot = (float)(model.leftLeg.zRot + t * f2 * 0.1);
                           model.leftLeg.xRot = (float)(model.leftLeg.xRot + t * 0.15);
                        } else {
                           float f3 = SHRenderHelper.interpolate(living.getYRot() - living.yBodyRot, living.yRotO - living.yBodyRotO) / 180.0F;
                           if (model.itemRight == 0) {
                              model.rightArm.zRot = (float)(model.rightArm.zRot - t * f2 * 0.8 * f);
                              model.rightArm.xRot = (float)(model.rightArm.xRot + (t * 0.2 - f3 * 0.4) * f);
                           }

                           if (model.itemLeft == 0) {
                              model.leftArm.zRot = (float)(model.leftArm.zRot + t * f2 * 0.8);
                              model.leftArm.xRot = (float)(model.leftArm.xRot + (t * 0.2 + f3 * 0.4));
                           }
                        }
                     } else {
                        if (model.itemRight == 0) {
                           model.rightArm.zRot = (float)(model.rightArm.zRot - t * f2 * 0.8 * f);
                           model.rightArm.xRot = (float)(model.rightArm.xRot - t * 0.025 * f);
                        }

                        if (model.itemLeft == 0) {
                           model.leftArm.zRot = (float)(model.leftArm.zRot + t * f2 * 0.8);
                           model.leftArm.xRot = (float)(model.leftArm.xRot - t * 0.025);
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
               model.rightArm.xRot = FiskMath.lerp(model.rightArm.xRot, -3.1F, t);
               model.rightArm.zRot = FiskMath.lerp(model.rightArm.zRot, -0.2F, t);
               model.rightArm.yRot *= 1.0F - t;
               model.head.xRot = FiskMath.lerp(model.head.xRot, -1.2F, t);
               model.head.yRot = FiskMath.lerp(model.head.yRot, 0.5F, t);
            }
         }

         model.hatLayer.x = model.head.x;
         model.hatLayer.y = model.head.y;
         model.hatLayer.z = model.head.z;
         model.hatLayer.xRot = model.head.xRot;
         model.hatLayer.yRot = model.head.yRot;
         model.hatLayer.zRot = model.head.zRot;
      }
   }

   private static void applyOffHandSwingAnimation(ModelBipedMultiLayer model, LivingEntity entity) {
      float t = SHRenderHooks.getSwingProgress(entity, ClientRenderHandler.renderTick);
      if (t > 0.0F) {
         if (model.body.yRot != 0.0F) {
            model.leftArm.yRot = model.leftArm.yRot - model.body.yRot;
            model.leftArm.xRot = model.leftArm.xRot - model.body.yRot;
         }

         model.body.yRot = model.body.yRot - (float)Math.sin(Mth.clamp(t, 0.0F, 1.0F) * (float)Math.PI * 2.0F) * 0.2F;
         model.rightArm.z = model.rightArm.z + (float)Math.sin(model.body.yRot) * 5.0F;
         model.rightArm.x = model.rightArm.x - (Math.abs((float)Math.sin(model.body.yRot)) * 5.0F - 5.0F);
         model.leftArm.z = model.leftArm.z - (float)Math.sin(model.body.yRot) * 5.0F;
         model.leftArm.x = model.leftArm.x + (Math.abs((float)Math.sin(model.body.yRot)) * 5.0F - 5.0F);
         model.rightArm.yRot = model.rightArm.yRot + model.body.yRot;
         model.rightArm.xRot = model.rightArm.xRot + model.body.yRot;
         float f = 1.0F - t;
         f = 1.0F - f * f * f;
         double f1 = (float)Math.sin(f * (float)Math.PI) * 1.2;
         double f2 = (float)Math.sin(t * (float)Math.PI) * -(model.head.xRot - 0.7F) * 0.75F;
         model.leftArm.xRot = (float)(model.leftArm.xRot - (f1 + f2));
         model.leftArm.yRot = model.leftArm.yRot + model.body.yRot * 3.0F;
         model.leftArm.zRot = model.leftArm.zRot + (float)Math.sin(t * (float)Math.PI) * 0.4F;
      }
   }

   public static void applySwingAnimations(ModelBipedMultiLayer model, LivingEntity entity) {
      if (model.onGround > -9990.0F) {
         model.body.yRot = model.body.yRot + (float)Math.sin(Mth.clamp(model.onGround, 0.0F, 1.0F) * (float)Math.PI * 2.0F) * 0.2F;
         model.rightArm.z = model.rightArm.z + (float)Math.sin(model.body.yRot) * 5.0F;
         model.rightArm.x = model.rightArm.x - (Math.abs((float)Math.sin(model.body.yRot)) * 5.0F - 5.0F);
         model.leftArm.z = model.leftArm.z - (float)Math.sin(model.body.yRot) * 5.0F;
         model.leftArm.x = model.leftArm.x + (Math.abs((float)Math.sin(model.body.yRot)) * 5.0F - 5.0F);
         model.rightArm.yRot = model.rightArm.yRot + model.body.yRot;
         model.leftArm.yRot = model.leftArm.yRot + model.body.yRot;
         model.leftArm.xRot = model.leftArm.xRot + model.body.yRot;
         float f = 1.0F - model.onGround;
         f = (float)Math.sin((1.0F - f * f * f) * (float)Math.PI);
         float f1 = (float)Math.sin(model.onGround * (float)Math.PI) * -(model.head.xRot - 0.7F) * 0.75F;
         model.rightArm.xRot = (float)(model.rightArm.xRot - (f * 1.2 + f1));
         model.rightArm.yRot = model.rightArm.yRot + model.body.yRot * 2.0F;
         model.rightArm.zRot = model.rightArm.zRot - Math.abs((float)Math.sin(model.onGround * (float)Math.PI)) * 0.4F;
      }

      applyOffHandSwingAnimation(model, entity);
   }

   public static void applyAimedBowAnimation(ModelBipedMultiLayer model, float ticks) {
      if (model.aimedBow) {
         model.rightArm.zRot = 0.0F;
         model.leftArm.zRot = 0.0F;
         model.rightArm.yRot = model.head.yRot - 0.1F;
         model.leftArm.yRot = model.head.yRot + 0.5F;
         model.rightArm.xRot = model.head.xRot - (float)(Math.PI / 2);
         model.leftArm.xRot = model.head.xRot - (float)(Math.PI / 2);
         model.rightArm.zRot = model.rightArm.zRot + (Math.abs((float)Math.sin(ticks * 0.09F)) * 0.05F + 0.05F);
         model.leftArm.zRot = model.leftArm.zRot - (Math.abs((float)Math.sin(ticks * 0.09F)) * 0.05F + 0.05F);
         model.rightArm.xRot = model.rightArm.xRot + (float)Math.sin(ticks * 0.067F) * 0.05F;
         model.leftArm.xRot = model.leftArm.xRot - (float)Math.sin(ticks * 0.067F) * 0.05F;
      }
   }

   public static void rotateCorpse(Player player, float partialTicks) {
      Vec3 motion = SHClientUtils.getMotion(player);
      rotateGliding(player, motion, GLProxy.RENDER, partialTicks);
      int id = Vars.WEB_ROPE_ID.get(player);
      Entity rope;
      float timer;
      if (id > -1 && (timer = SHClientUtils.getWebSwingTimer(player)) > 0.0F && (rope = player.level().getEntity(id)) instanceof EntityWebRope) {
         // fiel: interpolate(double) 1.7 (curr, prev) -> overload (prev, current) do port
         double dx = SHRenderHelper.interpolate(rope.xo, rope.getX()) - SHRenderHelper.interpolate(player.xo, player.getX());
         double dy = SHRenderHelper.interpolate(rope.yo, rope.getY())
            + rope.getBbHeight() / 2.0F
            - SHRenderHelper.interpolate(player.yo, player.getY())
            - Vectors.getOffset(player);
         double dz = SHRenderHelper.interpolate(rope.zo, rope.getZ()) - SHRenderHelper.interpolate(player.zo, player.getZ());
         rotateWebSwing(player, motion, GLProxy.RENDER, dx, dy, dz, timer, partialTicks);
      }

      applyRotations(player, motion, GLProxy.RENDER, partialTicks);
   }

   public static void applyRotations(LivingEntity entity, Vec3 motion, GLProxy gl, float partialTicks) {
      HeroIteration iter = HeroTracker.iter(entity);
      if (iter != null) {
         float limbSwingAmount = entity.walkAnimation.speed();
         float limbSwing = entity.walkAnimation.position() - entity.walkAnimation.speed() * (1.0F - partialTicks);
         float scale = gl != GLProxy.RENDER && iter != null ? Vars.SCALE.interpolate(entity, partialTicks) : 1.0F;
         HeroRenderer.get(iter, entity)
            .applyRotations(
               entity,
               motion,
               entity.getViewVector(partialTicks),
               gl,
               Vars.PLAYER_ANIMATION.get(entity),
               scale,
               limbSwing,
               limbSwingAmount,
               entity.tickCount + partialTicks,
               SHRenderHelper.interpolate(entity.yBodyRot, entity.yBodyRotO),
               SHRenderHelper.interpolate(entity.getYRot(), entity.yRotO),
               SHRenderHelper.interpolate(entity.getXRot(), entity.xRotO)
            );
      }
   }

   public static void rotateGliding(LivingEntity entity, Vec3 motion, GLProxy gl, float partialTicks) {
      float f = Vars.GLIDING_TIMER.interpolate(entity, partialTicks);
      boolean flag = SHPredicates.GLIDING_FLIGHT2.test(entity, HeroTracker.iter(entity));
      if (f > 0.0F || flag) {
         f = FiskMath.curve(f);
         Vec3 look = entity.getViewVector(partialTicks);
         double vel = motion.x * motion.x + motion.z * motion.z;
         double dir = look.x * look.x + look.z * look.z;
         float f1 = 0.0F;
         float f2;
         if (flag && (f2 = Vars.WING_ANIMATION_TIMER.interpolate(entity, partialTicks)) > 0.0F) {
            f1 = Mth.clamp(FiskMath.curve((float)Math.min(Math.sqrt(vel) / 4.0F, 1.0F)), 0.0F, 1.0F) * f2;
         }

         gl.rotate((f - (1.0F - f) * f1 * 0.4F) * -(entity.getXRot() + 90.0F), 1.0, 0.0, 0.0);
         if (f > 0.0F && vel > 0.0 && dir > 0.0) {
            double d = (motion.x * look.x + motion.z * look.z) / Math.sqrt(vel * dir);
            double d1 = motion.x * look.z - motion.z * look.x;
            gl.rotate(Math.signum(d1) * Math.acos(d) * 180.0 / Math.PI, 0.0, 1.0, 0.0);
         }
      }
   }

   public static void rotateWebSwing(LivingEntity entity, Vec3 motion, GLProxy gl, double dx, double dy, double dz, float timer, float partialTicks) {
      double yaw = Math.toRadians(SHRenderHelper.interpolate(entity.getYRot(), entity.yRotO));
      double l = motion.length();
      Vec3 v = Vectors.rotateAroundY(new Vec3(0.0, 0.0, 1.0), yaw);
      motion = Vectors.add(motion.normalize(), entity.getViewVector(partialTicks));
      motion = Vectors.interpolate(motion, v, Math.min(l, 1.0));
      double vert = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
      float yOffset = 1.62F * (gl == GLProxy.RENDER ? 1.0F : Vars.SCALE.interpolate(entity));
      timer = FiskMath.curve(timer);
      gl.translate(0.0, yOffset, 0.0);
      gl.rotate(Math.toDegrees(Math.atan2(motion.y, vert)) * timer, 1.0, 0.0, 0.0);
      gl.rotate(
         Vectors.rotateAroundY(Vectors.multiply(new Vec3(dx, 0.0, dz).normalize(), Math.sqrt(dx * dx + dy * dy + dz * dz)), yaw).x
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

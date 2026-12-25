package com.fiskmods.heroes.common.event.hero;

import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.client.animation.Animation;
import com.fiskmods.heroes.client.animation.AnimationEntry;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.data.type.CooldownContainer;
import com.fiskmods.heroes.common.data.type.SplitShort;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.entity.attribute.SHAttributes;
import com.fiskmods.heroes.common.entity.projectile.EntityGrapplingHook;
import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.Heroes;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.Leaping;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.network.MessageOnGround;
import com.fiskmods.heroes.common.network.MessagePlayAnimation;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.shield.Shield;
import com.fiskmods.heroes.common.shield.ShieldHelper;
import com.fiskmods.heroes.common.shield.ShieldInfo;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.WorldHelper;
import com.fiskmods.heroes.common.compat.EventPriority;
import com.fiskmods.heroes.common.compat.SubscribeEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import com.fiskmods.heroes.common.network.TargetPoint;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.common.compat.living.LivingAttackEvent;
import com.fiskmods.heroes.common.compat.living.LivingFallEvent;
import com.fiskmods.heroes.common.compat.living.LivingHurtEvent;
import com.fiskmods.heroes.common.compat.living.LivingEvent.LivingJumpEvent;

public enum CommonSuitHandler {
   INSTANCE;

   CommonSuitHandler() {
   }

   public static void tick(LivingEntity entity, HeroIteration iter, Phase phase) {
      if (phase == Phase.END) {
         SHEntityData data = SHEntityData.getData(entity);
         Hero hero = iter != null ? iter.hero : null;
         ItemStack heldItem = entity.getMainHandItem();
         short shieldCooldown = Vars.SHIELD_COOLDOWN.get(entity);
         if (shieldCooldown > 0) {
            Vars.SHIELD_COOLDOWN.set(entity, --shieldCooldown);
         } else {
            ShieldInfo shieldInfo = ShieldHelper.getShieldInfo(entity);
            float f = Vars.SHIELD_DAMAGE.get(entity);
            if (f > 0.0F && (shieldInfo == null || Vars.TICKS_SINCE_SHIELD_DAMAGED.get(entity) > shieldInfo.getShield().recoveryDelay)) {
               Shield shield = shieldInfo == null ? Shield.DEFAULT : shieldInfo.getShield();
               Vars.SHIELD_DAMAGE.set(entity, Math.max(f - shield.regeneration / 20.0F, 0.0F));
            }
         }

         short webShoot = Vars.TICKS_SINCE_WEBSHOOT.get(entity);
         int webShootL = SplitShort.LEFT.get(webShoot);
         int webShootR = SplitShort.RIGHT.get(webShoot);
         if (webShootL < 255) {
            webShootL++;
         }

         if (webShootR < 255) {
            webShootR++;
         }

         Vars.TICKS_SINCE_WEBSHOOT.set(entity, SplitShort.bake(webShootL, webShootR).shortValue());
         if (entity.isSprinting()) {
            Vars.SPEED_SPRINTING.set(entity, true);
            Vars.TICKS_SINCE_SPRINTING.set(entity, (short)0);
         } else if (Vars.TICKS_SINCE_SPRINTING.get(entity) > 4) {
            Vars.SPEED_SPRINTING.set(entity, false);
         }

         float scale = Vars.SCALE.get(entity);
         float defScale = SHHelper.getDefaultScale(entity, hero);
         boolean flag = true;
         if (!Modifier.SIZE_MANIPULATION.test(entity, iter)) {
            double w = entity.width / scale * defScale;
            double h = entity.height / scale * defScale;
            w = (w - entity.width) / 2.0;
            AABB aabb = entity.getBoundingBox().copy().expand(w, 0.0, w).addCoord(0.0, Math.max(h - entity.height, 0.0), 0.0);
            if (WorldHelper.getCollisions(entity, aabb).isEmpty()) {
               scale = defScale;
               Vars.SCALE.set(entity, defScale);
            } else {
               flag = false;
            }
         }

         if (entity instanceof Player) {
            Player player = (Player)entity;
            int qrTicks = Rule.TICKS_QRTIMER.get(player, hero);
            if (qrTicks < 0) {
               Vars.QR_TIMER.set(player, 0.0F);
            } else {
               SHHelper.incr(Vars.QR_TIMER, player, qrTicks, flag && scale < defScale && player.dimension != ModDimensions.QUANTUM_REALM_ID);
               if (player.dimension != ModDimensions.QUANTUM_REALM_ID && Vars.QR_TIMER.get(player) >= 1.0F) {
                  if (Rule.ALLOW_QR.get(player, hero)) {
                     SHHelper.setInQuantumRealm(player);
                  } else {
                     Vars.SIZE_STATE.set(player, (byte)1);
                  }
               }
            }
         }

         if (hero != null) {
            handleMaskOpen(entity, iter);
            SHHelper.incr(Vars.HORIZONTAL_BOW_TIMER, entity, 5.0F, Vars.HORIZONTAL_BOW.get(entity));
            SHHelper.incr(Vars.HAT_TIP, entity, 50.0F, false);
            SHHelper.incr(Vars.MASK_OPEN_TIMER2, entity, iter.maskToggleTicks, Vars.MASK_OPEN.get(entity));
            SHHelper.incr(Vars.AIMED_TIMER, entity, 10.0F, Vars.AIMING_TIMER.get(entity) >= 1.0F);
            SHHelper.incr(Vars.WEB_AIM_RIGHT_TIMER, entity, 3.0F, 6.0F, webShootR < 14);
            SHHelper.incr(Vars.WEB_AIM_LEFT_TIMER, entity, 3.0F, 6.0F, webShootL < 14);
            if (FTHelper.hasNewWeaponControls(entity, heldItem)) {
               boolean aiming = Vars.AIMING.get(entity);
               float f = Vars.AIMING_TIMER.get(entity);
               Vars.AIMING_TIMER.set(entity, f + ((aiming ? 1 : 0) - f) / (aiming ? 3.0F : 4.0F));
            } else if (!FTHelper.isFiskTagActive(entity.level) || hero != null && hero.getFuncBoolean(entity, "canAim", false)) {
               SHHelper.incr(Vars.AIMING_TIMER, entity, 4.0F, Vars.AIMING.get(entity));
            } else {
               Vars.AIMING_TIMER.set(entity, 0.0F);
               Vars.AIMING_TIMER.getPrevData().set(entity, 0.0F);
            }

            hero.onUpdate(entity, phase);
         }

         SpeedsterHelper.updateEntity(entity, iter);
         CooldownContainer.getInstance(entity).tick(entity, iter);
         if (data.prevHero != hero) {
            if (data.prevHero != null) {
               data.prevHero.onRemoved(entity);
               DataVar.onRemoveSuit(entity);
            } else if (!entity.level.isClientSide) {
               SHNetworkManager.wrapper.sendToDimension(new MessageOnGround(entity), entity.dimension);
            }

            data.prevHero = hero;
         }

         if (entity.getHealth() > entity.getMaxHealth()) {
            entity.setHealth(entity.getMaxHealth());
         }
      } else {
         if (!entity.level.isClientSide) {
            SHAttributes.applyModifiers(entity);
         }

         if (iter != null) {
            iter.hero.onUpdate(entity, phase);
         }

         boolean onGround = Vars.PREV_ON_GROUND.get(entity);
         Vars.PREV_ON_GROUND.set(entity, entity.onGround);
         if (!entity.level.isClientSide && onGround != entity.onGround && iter != null) {
            SHNetworkManager.wrapper.sendToDimension(new MessageOnGround(entity), entity.dimension);
         }
      }
   }

   private static void handleMaskOpen(LivingEntity entity, HeroIteration iter) {
      byte maskOpenTimer = Vars.MASK_OPEN_TIMER.get(entity);
      boolean isMaskOpen = Vars.MASK_OPEN.get(entity);
      if (maskOpenTimer < iter.maskToggleTicks && isMaskOpen) {
         Vars.MASK_OPEN_TIMER.incr(entity, (byte)1);
      } else if (maskOpenTimer > 0 && !isMaskOpen) {
         Vars.MASK_OPEN_TIMER.incr(entity, (byte)-1);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onLivingAttackFirst(LivingAttackEvent event) {
      LivingEntity entity = event.entityLiving;
      if (event.source.getEntity() instanceof LivingEntity) {
         LivingEntity attacker = (LivingEntity)event.source.getEntity();
         HeroIteration iter = HeroTracker.iter(attacker);
         if (iter != null && FiskServerUtils.isMeleeDamage(event.source)) {
            boolean flag = Vars.SHIELD_BLOCKING.get(attacker) || Vars.SHADOWFORM.get(attacker);
            if (!flag
               && (
                  Vars.INTANGIBLE.get(attacker) && SHPredicates.ABSOLUTE_INTANGIBILITY.test(attacker, iter) && Modifier.INTANGIBILITY.isActive(attacker)
                     || SHHelper.hasLeftClickKey(attacker, iter.hero)
               )) {
               flag = true;
            }

            if (flag) {
               event.setCanceled(true);
            } else if (!(attacker instanceof Player) && !(event.source instanceof IExtendedDamage)) {
               SHHelper.attackEntityMelee(event.source, event.ammount, entity, attacker, iter.hero);
               event.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent
   public void onLivingAttack(LivingAttackEvent event) {
      LivingEntity entity = event.entityLiving;
      Hero hero = HeroTracker.get(entity);
      if (hero != null && !hero.canTakeDamage(entity, FiskServerUtils.getAttacker(event.source), event.source, event.ammount)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onLivingHurt(LivingHurtEvent event) {
      LivingEntity target = event.entityLiving;
      LivingEntity attacker = FiskServerUtils.getAttacker(event.source);
      float originalAmount = event.ammount;
      if (attacker != null) {
         Hero heroA = HeroTracker.get(attacker);
         if (heroA != null) {
            boolean flag = FiskServerUtils.isMeleeDamage(event.source);
            boolean hooked = false;
            float knockback = 0.0F;
            if (flag) {
               int i = EnchantmentHelper.getKnockbackModifier(attacker, target);
               event.ammount = SHHelper.calculateItemDamage(attacker, heroA, target);
               if (attacker.isSprinting()) {
                  i++;
                  if (Vars.SPEEDING.get(attacker)) {
                     i += Vars.SPEED.get(attacker);
                  }
               }

               for (Entity entity : attacker.level.loadedEntityList) {
                  if (entity instanceof EntityGrapplingHook) {
                     EntityGrapplingHook hook = (EntityGrapplingHook)entity;
                     if (hook.hookedEntity == target && hook.getShooter() == attacker) {
                        hooked = true;
                        i += 4;
                        break;
                     }
                  }
               }

               knockback = ArmorAttribute.KNOCKBACK.get(attacker, heroA, i);
            }

            event.ammount = heroA.damageDealt(attacker, target, event.source, event.ammount, originalAmount);
            if (flag) {
               if (knockback != 0.0F) {
                  target.push(
                     -Mth.sin(attacker.yRot * (float) Math.PI / 180.0F) * knockback * 0.5,
                     0.0,
                     Mth.cos(attacker.yRot * (float) Math.PI / 180.0F) * knockback * 0.5
                  );
               }

               if (hooked) {
                  event.ammount *= 1.25F;
               }

               if (attacker.fallDistance > 0.0F
                  && !attacker.onGround
                  && !attacker.isOnLadder()
                  && !attacker.isInWater()
                  && !attacker.isPotionActive(MobEffect.blindness)
                  && attacker.ridingEntity == null) {
                  event.ammount *= 1.5F;
               }

               if (!attacker.level.isClientSide) {
                  heroA.dispatchSoundAtEntity(attacker, SoundTrigger.PUNCH);
               }
            }
         }
      }

      if (HeroTracker.isTracking(target)) {
         Hero heroT = HeroTracker.get(target);
         float mult = SHHelper.getDamageMult(target, event.source);
         if (heroT != null) {
            event.ammount = heroT.damageTaken(target, attacker, event.source, event.ammount, originalAmount);
            if (!target.level.isClientSide) {
               heroT.dispatchSoundAtEntity(target, SoundTrigger.HURT);
            }
         }

         if (mult > 0.0F) {
            if (heroT != null) {
               mult = 1.0F - heroT.damageReduction(target, event.source, 1.0F - mult);
            }

            event.ammount *= mult;
         }

         if (event.ammount > 0.0F) {
            Vars.TIME_SINCE_DAMAGED.set(target, (short)0).sync();
            if (Vars.LIGHTSOUT.get(target)) {
               Vars.LIGHTSOUT_TIMER.set(target, 0.0F).sync();
            }
         }
      }
   }

   @SubscribeEvent
   public void onLivingJump(LivingJumpEvent event) {
      LivingEntity entity = event.entityLiving;
      if (HeroTracker.isTracking(entity)) {
         HeroIteration iter = HeroTracker.iter(entity);
         float scale = ASMHooks.getStrengthScale(entity);
         if (iter != null) {
            ModifierEntry e;
            if (entity.isSprinting() && (e = iter.hero.getEnabledModifier(entity, Modifier.LEAPING)) != null) {
               Leaping leaping = e.get(PowerProperty.LEAP_AMOUNT);
               entity.moveFlying(entity.xxa, entity.zza, leaping.getForward() * scale);
               entity.motionY = entity.getDeltaMovement().y + leaping.getUp() * scale;
               if (!entity.level.isClientSide) {
                  e.dispatchSoundAtEntity(entity, SoundTrigger.LEAP);
               }
            }

            entity.motionY = entity.getDeltaMovement().y + 0.15 * (ArmorAttribute.JUMP_HEIGHT.get(entity, iter.hero, 1.0F) - 1.0F);
         }

         entity.getDeltaMovement().y += 0.185 * (scale - 1.0F);
         if (Vars.TICKS_SINCE_SWINGING.get(entity) < 5 && SHPredicates.WEB_SWINGING_ANY.test(entity, iter)) {
            int id = Vars.WEB_ROPE_ID.get(entity);
            AnimationEntry entry = null;
            Entity ent;
            if (id <= -1
               || !(Vars.WEB_SWINGING_TIMER.get(entity) > 0.0F)
               || !((ent = entity.level.getEntityByID(id)) instanceof EntityWebRope)
               || ((EntityWebRope)ent).isDetached()) {
               entry = new AnimationEntry(Animation.SWING_LEAP, 17, new AnimationEntry(Animation.SWING_DIVE, 5));
               Vars.PLAYER_ANIMATION.get(entity).add(entry);
            }

            DataVar.DataResult res = Vars.TICKS_SINCE_SWINGING.set(entity, (short)5);
            if (!entity.level.isClientSide) {
               if (entry != null) {
                  if (entry.anim.behavior.persist) {
                     SHNetworkManager.wrapper.sendToDimension(new MessagePlayAnimation(entity, entry), entity.dimension);
                  } else {
                     SHNetworkManager.wrapper
                        .sendToAllAround(
                           new MessagePlayAnimation(entity, entry),
                           new TargetPoint(entity.dimension, entity.getX(), entity.getY(), entity.getZ(), 256.0)
                        );
                  }
               }

               res.sync();
            }
         }

         if (iter != null && !entity.level.isClientSide) {
            iter.hero.dispatchSoundAtEntity(entity, SoundTrigger.JUMP);
         }
      }
   }

   @SubscribeEvent
   public void onLivingFall(LivingFallEvent event) {
      LivingEntity entity = event.entityLiving;
      if (HeroTracker.isTracking(entity)) {
         Hero hero = HeroTracker.get(entity);
         if (hero != null && hero.hasEnabledModifier(entity, Modifier.FLIGHT)) {
            event.setCanceled(true);
            return;
         }

         event.distance = ArmorAttribute.FALL_RESISTANCE.get(entity, hero, event.distance);
         float scale = Vars.SCALE.get(entity);
         if (scale > 1.0F) {
            event.distance /= scale;
         }

         if (!entity.level.isClientSide) {
            if (event.distance > 0.0F && entity instanceof Player && hero == Heroes.deadpool_xmen) {
               Vars.SUPERHERO_LANDING.set(entity, true);
            }

            if (hero != null) {
               hero.dispatchSoundAtEntity(entity, SoundTrigger.LAND);
            }
         }
      }
   }
}

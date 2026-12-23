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
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent;

public enum CommonSuitHandler {
   INSTANCE;

   CommonSuitHandler() {
   }

   public static void tick(EntityLivingBase entity, HeroIteration iter, Phase phase) {
      if (phase == Phase.END) {
         SHEntityData data = SHEntityData.getData(entity);
         Hero hero = iter != null ? iter.hero : null;
         ItemStack heldItem = entity.func_70694_bm();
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
         if (entity.func_70051_ag()) {
            Vars.SPEED_SPRINTING.set(entity, true);
            Vars.TICKS_SINCE_SPRINTING.set(entity, (short)0);
         } else if (Vars.TICKS_SINCE_SPRINTING.get(entity) > 4) {
            Vars.SPEED_SPRINTING.set(entity, false);
         }

         float scale = Vars.SCALE.get(entity);
         float defScale = SHHelper.getDefaultScale(entity, hero);
         boolean flag = true;
         if (!Modifier.SIZE_MANIPULATION.test(entity, iter)) {
            double w = entity.field_70130_N / scale * defScale;
            double h = entity.field_70131_O / scale * defScale;
            w = (w - entity.field_70130_N) / 2.0;
            AxisAlignedBB aabb = entity.field_70121_D.func_72329_c().func_72314_b(w, 0.0, w).func_72321_a(0.0, Math.max(h - entity.field_70131_O, 0.0), 0.0);
            if (WorldHelper.getCollidingBoundingBoxes(entity, aabb).isEmpty()) {
               scale = defScale;
               Vars.SCALE.set(entity, defScale);
            } else {
               flag = false;
            }
         }

         if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)entity;
            int qrTicks = Rule.TICKS_QRTIMER.get(player, hero);
            if (qrTicks < 0) {
               Vars.QR_TIMER.set(player, 0.0F);
            } else {
               SHHelper.incr(Vars.QR_TIMER, player, qrTicks, flag && scale < defScale && player.field_71093_bK != ModDimensions.QUANTUM_REALM_ID);
               if (player.field_71093_bK != ModDimensions.QUANTUM_REALM_ID && Vars.QR_TIMER.get(player) >= 1.0F) {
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
            } else if (!FTHelper.isFiskTagActive(entity.field_70170_p) || hero != null && hero.getFuncBoolean(entity, "canAim", false)) {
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
            } else if (!entity.field_70170_p.field_72995_K) {
               SHNetworkManager.wrapper.sendToDimension(new MessageOnGround(entity), entity.field_71093_bK);
            }

            data.prevHero = hero;
         }

         if (entity.func_110143_aJ() > entity.func_110138_aP()) {
            entity.func_70606_j(entity.func_110138_aP());
         }
      } else {
         if (!entity.field_70170_p.field_72995_K) {
            SHAttributes.applyModifiers(entity);
         }

         if (iter != null) {
            iter.hero.onUpdate(entity, phase);
         }

         boolean onGround = Vars.PREV_ON_GROUND.get(entity);
         Vars.PREV_ON_GROUND.set(entity, entity.field_70122_E);
         if (!entity.field_70170_p.field_72995_K && onGround != entity.field_70122_E && iter != null) {
            SHNetworkManager.wrapper.sendToDimension(new MessageOnGround(entity), entity.field_71093_bK);
         }
      }
   }

   private static void handleMaskOpen(EntityLivingBase entity, HeroIteration iter) {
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
      EntityLivingBase entity = event.entityLiving;
      if (event.source.func_76346_g() instanceof EntityLivingBase) {
         EntityLivingBase attacker = (EntityLivingBase)event.source.func_76346_g();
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
            } else if (!(attacker instanceof EntityPlayer) && !(event.source instanceof IExtendedDamage)) {
               SHHelper.attackEntityMelee(event.source, event.ammount, entity, attacker, iter.hero);
               event.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent
   public void onLivingAttack(LivingAttackEvent event) {
      EntityLivingBase entity = event.entityLiving;
      Hero hero = HeroTracker.get(entity);
      if (hero != null && !hero.canTakeDamage(entity, FiskServerUtils.getAttacker(event.source), event.source, event.ammount)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onLivingHurt(LivingHurtEvent event) {
      EntityLivingBase target = event.entityLiving;
      EntityLivingBase attacker = FiskServerUtils.getAttacker(event.source);
      float originalAmount = event.ammount;
      if (attacker != null) {
         Hero heroA = HeroTracker.get(attacker);
         if (heroA != null) {
            boolean flag = FiskServerUtils.isMeleeDamage(event.source);
            boolean hooked = false;
            float knockback = 0.0F;
            if (flag) {
               int i = EnchantmentHelper.func_77507_b(attacker, target);
               event.ammount = SHHelper.calculateItemDamage(attacker, heroA, target);
               if (attacker.func_70051_ag()) {
                  i++;
                  if (Vars.SPEEDING.get(attacker)) {
                     i += Vars.SPEED.get(attacker);
                  }
               }

               for (Entity entity : attacker.field_70170_p.field_72996_f) {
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
                  target.func_70024_g(
                     -MathHelper.func_76126_a(attacker.field_70177_z * (float) Math.PI / 180.0F) * knockback * 0.5,
                     0.0,
                     MathHelper.func_76134_b(attacker.field_70177_z * (float) Math.PI / 180.0F) * knockback * 0.5
                  );
               }

               if (hooked) {
                  event.ammount *= 1.25F;
               }

               if (attacker.field_70143_R > 0.0F
                  && !attacker.field_70122_E
                  && !attacker.func_70617_f_()
                  && !attacker.func_70090_H()
                  && !attacker.func_70644_a(Potion.field_76440_q)
                  && attacker.field_70154_o == null) {
                  event.ammount *= 1.5F;
               }

               if (!attacker.field_70170_p.field_72995_K) {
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
            if (!target.field_70170_p.field_72995_K) {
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
      EntityLivingBase entity = event.entityLiving;
      if (HeroTracker.isTracking(entity)) {
         HeroIteration iter = HeroTracker.iter(entity);
         float scale = ASMHooks.getStrengthScale(entity);
         if (iter != null) {
            ModifierEntry e;
            if (entity.func_70051_ag() && (e = iter.hero.getEnabledModifier(entity, Modifier.LEAPING)) != null) {
               Leaping leaping = e.get(PowerProperty.LEAP_AMOUNT);
               entity.func_70060_a(entity.field_70702_br, entity.field_70701_bs, leaping.getForward() * scale);
               entity.field_70181_x = entity.field_70181_x + leaping.getUp() * scale;
               if (!entity.field_70170_p.field_72995_K) {
                  e.dispatchSoundAtEntity(entity, SoundTrigger.LEAP);
               }
            }

            entity.field_70181_x = entity.field_70181_x + 0.15 * (ArmorAttribute.JUMP_HEIGHT.get(entity, iter.hero, 1.0F) - 1.0F);
         }

         entity.field_70181_x += 0.185 * (scale - 1.0F);
         if (Vars.TICKS_SINCE_SWINGING.get(entity) < 5 && SHPredicates.WEB_SWINGING_ANY.test(entity, iter)) {
            int id = Vars.WEB_ROPE_ID.get(entity);
            AnimationEntry entry = null;
            Entity ent;
            if (id <= -1
               || !(Vars.WEB_SWINGING_TIMER.get(entity) > 0.0F)
               || !((ent = entity.field_70170_p.func_73045_a(id)) instanceof EntityWebRope)
               || ((EntityWebRope)ent).isDetached()) {
               entry = new AnimationEntry(Animation.SWING_LEAP, 17, new AnimationEntry(Animation.SWING_DIVE, 5));
               Vars.PLAYER_ANIMATION.get(entity).add(entry);
            }

            DataVar.DataResult res = Vars.TICKS_SINCE_SWINGING.set(entity, (short)5);
            if (!entity.field_70170_p.field_72995_K) {
               if (entry != null) {
                  if (entry.anim.behavior.persist) {
                     SHNetworkManager.wrapper.sendToDimension(new MessagePlayAnimation(entity, entry), entity.field_71093_bK);
                  } else {
                     SHNetworkManager.wrapper
                        .sendToAllAround(
                           new MessagePlayAnimation(entity, entry),
                           new TargetPoint(entity.field_71093_bK, entity.field_70165_t, entity.field_70163_u, entity.field_70161_v, 256.0)
                        );
                  }
               }

               res.sync();
            }
         }

         if (iter != null && !entity.field_70170_p.field_72995_K) {
            iter.hero.dispatchSoundAtEntity(entity, SoundTrigger.JUMP);
         }
      }
   }

   @SubscribeEvent
   public void onLivingFall(LivingFallEvent event) {
      EntityLivingBase entity = event.entityLiving;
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

         if (!entity.field_70170_p.field_72995_K) {
            if (event.distance > 0.0F && entity instanceof EntityPlayer && hero == Heroes.deadpool_xmen) {
               Vars.SUPERHERO_LANDING.set(entity, true);
            }

            if (hero != null) {
               hero.dispatchSoundAtEntity(entity, SoundTrigger.LAND);
            }
         }
      }
   }
}

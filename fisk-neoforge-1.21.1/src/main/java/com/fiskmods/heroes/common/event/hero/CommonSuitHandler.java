// Port fiel de CommonSuitHandler (1.7.10) — tick do traje (escudo, QR, escala, mascara, mira),
// ataque/hurt/salto/queda com dano de heroi. NOTA (1.21.1): LivingAttackEvent/LivingHurtEvent
// colapsam em LivingIncomingDamageEvent (hurt HIGHEST antes do attack, como no original);
// MessagePlayAnimation e rede (fase 7); isFiskTagActive sem equivalente (stub FTHelper).
package com.fiskmods.heroes.common.event.hero;

import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.client.animation.Animation;
import com.fiskmods.heroes.client.animation.AnimationEntry;
import com.fiskmods.heroes.client.pack.js.hero.Phase;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.TickPhase;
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
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.shield.Shield;
import com.fiskmods.heroes.common.shield.ShieldHelper;
import com.fiskmods.heroes.common.shield.ShieldInfo;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.WorldHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent.LivingJumpEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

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
            double w = entity.getBbWidth() / scale * defScale;
            double h = entity.getBbHeight() / scale * defScale;
            w = (w - entity.getBbWidth()) / 2.0;
            // NOTA (1.21.1): AABB imutavel — sem copy() (func_72329_c do 1.7)
            AABB aabb = entity.getBoundingBox().inflate(w, 0.0, w).move(0.0, Math.max(h - entity.getBbHeight(), 0.0), 0.0);
            if (WorldHelper.getCollidingBoundingBoxes(entity, aabb).isEmpty()) {
               scale = defScale;
               Vars.SCALE.set(entity, defScale);
            } else {
               flag = false;
            }
         }

         if (entity instanceof Player player) {
            int qrTicks = Rule.TICKS_QRTIMER.get(player, hero);
            if (qrTicks < 0) {
               Vars.QR_TIMER.set(player, 0.0F);
            } else {
               SHHelper.incr(Vars.QR_TIMER, player, qrTicks, flag && scale < defScale && player.level().dimension() != ModDimensions.QUANTUM_REALM);
               if (player.level().dimension() != ModDimensions.QUANTUM_REALM && Vars.QR_TIMER.get(player) >= 1.0F) {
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
            } else if (!FTHelper.isGameInProgress(entity.level()) || hero != null && hero.getFuncBoolean(entity, "canAim", false)) {
               // NOTA (1.21.1): isFiskTagActive (FTMapData.isActive) sem equivalente portado — isGameInProgress (stub false) preserva o ramo
               SHHelper.incr(Vars.AIMING_TIMER, entity, 4.0F, Vars.AIMING.get(entity));
            } else {
               Vars.AIMING_TIMER.set(entity, 0.0F);
               Vars.AIMING_TIMER.getPrevData().set(entity, 0.0F);
            }

            hero.onUpdate(entity, TickPhase.END);
         }

         SpeedsterHelper.updateEntity(entity, iter);
         CooldownContainer.getInstance(entity).tick(entity, iter);
         if (data.prevHero != hero) {
            if (data.prevHero != null) {
               data.prevHero.onRemoved(entity);
               DataVar.onRemoveSuit(entity);
            } else if (!entity.level().isClientSide()) {
               SHNetworkManager.wrapper.sendToDimension(new MessageOnGround(entity), entity.level().dimension());
            }

            data.prevHero = hero;
         }

         if (entity.getHealth() > entity.getMaxHealth()) {
            entity.setHealth(entity.getMaxHealth());
         }
      } else {
         if (!entity.level().isClientSide()) {
            SHAttributes.applyModifiers(entity);
         }

         if (iter != null) {
            iter.hero.onUpdate(entity, TickPhase.START);
         }

         boolean onGround = Vars.PREV_ON_GROUND.get(entity);
         Vars.PREV_ON_GROUND.set(entity, entity.onGround());
         if (!entity.level().isClientSide() && onGround != entity.onGround() && iter != null) {
            SHNetworkManager.wrapper.sendToDimension(new MessageOnGround(entity), entity.level().dimension());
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
   public void onLivingAttackFirst(LivingIncomingDamageEvent event) {
      LivingEntity entity = event.getEntity();
      if (event.getSource().getEntity() instanceof LivingEntity attacker) {
         HeroIteration iter = HeroTracker.iter(attacker);
         if (iter != null && FiskServerUtils.isMeleeDamage(event.getSource())) {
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
            } else if (!(attacker instanceof Player) && !(event.getSource() instanceof IExtendedDamage)) {
               SHHelper.attackEntityMelee(event.getSource(), event.getAmount(), entity, attacker, iter.hero);
               event.setCanceled(true);
            }
         }
      }
   }

   @SubscribeEvent
   public void onLivingAttack(LivingIncomingDamageEvent event) {
      LivingEntity entity = event.getEntity();
      Hero hero = HeroTracker.get(entity);
      if (hero != null && !hero.canTakeDamage(entity, FiskServerUtils.getAttacker(event.getSource()), event.getSource(), event.getAmount())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public void onLivingHurt(LivingIncomingDamageEvent event) {
      // NOTA (1.21.1): no 1.7 o hurt nao disparava se o attack cancelou — guarda replica a sequencia
      if (event.isCanceled()) {
         return;
      }

      LivingEntity target = event.getEntity();
      LivingEntity attacker = FiskServerUtils.getAttacker(event.getSource());
      float originalAmount = event.getAmount();
      if (attacker != null) {
         Hero heroA = HeroTracker.get(attacker);
         if (heroA != null) {
            boolean flag = FiskServerUtils.isMeleeDamage(event.getSource());
            boolean hooked = false;
            float knockback = 0.0F;
            if (flag) {
               // NOTA (1.21.1): func_77507_b (getKnockbackModifier) removido — nivel do encantamento KNOCKBACK no item
               int i = attacker
                  .level()
                  .registryAccess()
                  .lookupOrThrow(Registries.ENCHANTMENT)
                  .get(Enchantments.KNOCKBACK)
                  .map(h -> EnchantmentHelper.getItemEnchantmentLevel(h, attacker.getMainHandItem()))
                  .orElse(0);
               event.setAmount(SHHelper.calculateItemDamage(attacker, heroA, target));
               if (attacker.isSprinting()) {
                  i++;
                  if (Vars.SPEEDING.get(attacker)) {
                     i += Vars.SPEED.get(attacker);
                  }
               }

               // NOTA (1.21.1): loadedEntityList (1.7) ≈ ServerLevel.getEntities().getAll(); hookedEntity/getShooter do stub ≈ getAttachment/getOwner (lote grapples confirma)
               if (attacker.level() instanceof ServerLevel serverLevel) {
                  for (Entity entity : serverLevel.getEntities().getAll()) {
                     if (entity instanceof EntityGrapplingHook hook && hook.getAttachment() == target && hook.getOwner() == attacker) {
                        hooked = true;
                        i += 4;
                        break;
                     }
                  }
               }

               knockback = (float)ArmorAttribute.KNOCKBACK.get(attacker, heroA, i);
            }

            event.setAmount(heroA.damageDealt(attacker, target, event.getSource(), event.getAmount(), originalAmount));
            if (flag) {
               if (knockback != 0.0F) {
                  target.push(
                     -Mth.sin(attacker.getYRot() * (float)Math.PI / 180.0F) * knockback * 0.5,
                     0.0,
                     Mth.cos(attacker.getYRot() * (float)Math.PI / 180.0F) * knockback * 0.5
                  );
               }

               if (hooked) {
                  event.setAmount(event.getAmount() * 1.25F);
               }

               if (attacker.fallDistance > 0.0F
                  && !attacker.onGround()
                  && !attacker.onClimbable()
                  && !attacker.isInWater()
                  && !attacker.hasEffect(MobEffects.BLINDNESS)
                  && attacker.getVehicle() == null) {
                  event.setAmount(event.getAmount() * 1.5F);
               }

               if (!attacker.level().isClientSide()) {
                  heroA.dispatchSoundAtEntity(attacker, SoundTrigger.PUNCH);
               }
            }
         }
      }

      if (HeroTracker.isTracking(target)) {
         Hero heroT = HeroTracker.get(target);
         float mult = SHHelper.getDamageMult(target, event.getSource());
         if (heroT != null) {
            event.setAmount(heroT.damageTaken(target, attacker, event.getSource(), event.getAmount(), originalAmount));
            if (!target.level().isClientSide()) {
               heroT.dispatchSoundAtEntity(target, SoundTrigger.HURT);
            }
         }

         if (mult > 0.0F) {
            if (heroT != null) {
               mult = 1.0F - heroT.damageReduction(target, event.getSource(), 1.0F - mult);
            }

            event.setAmount(event.getAmount() * mult);
         }

         if (event.getAmount() > 0.0F) {
            Vars.TIME_SINCE_DAMAGED.set(target, (short)0).sync();
            if (Vars.LIGHTSOUT.get(target)) {
               Vars.LIGHTSOUT_TIMER.set(target, 0.0F).sync();
            }
         }
      }
   }

   @SubscribeEvent
   public void onLivingJump(LivingJumpEvent event) {
      LivingEntity entity = event.getEntity();
      if (HeroTracker.isTracking(entity)) {
         HeroIteration iter = HeroTracker.iter(entity);
         float scale = ASMHooks.getStrengthScale(entity);
         if (iter != null) {
            ModifierEntry e;
            if (entity.isSprinting() && (e = iter.hero.getEnabledModifier(entity, Modifier.LEAPING)) != null) {
               Leaping leaping = e.get(PowerProperty.LEAP_AMOUNT);
               // NOTA (1.21.1): func_70060_a(moveStrafing, moveForward, f) — campos de input 1.7 inexistentes; travel() (precedente ModifierPropelledFlight)
               entity.travel(new Vec3(0.0, 0.0, leaping.getForward() * scale));
               entity.setDeltaMovement(entity.getDeltaMovement().x, entity.getDeltaMovement().y + leaping.getUp() * scale, entity.getDeltaMovement().z);
               if (!entity.level().isClientSide()) {
                  e.dispatchSoundAtEntity(entity, SoundTrigger.LEAP);
               }
            }

            entity.setDeltaMovement(
               entity.getDeltaMovement().x,
               entity.getDeltaMovement().y + 0.15 * (ArmorAttribute.JUMP_HEIGHT.get(entity, iter.hero, 1.0F) - 1.0F),
               entity.getDeltaMovement().z
            );
         }

         entity.setDeltaMovement(entity.getDeltaMovement().x, entity.getDeltaMovement().y + 0.185 * (scale - 1.0F), entity.getDeltaMovement().z);
         if (Vars.TICKS_SINCE_SWINGING.get(entity) < 5 && SHPredicates.WEB_SWINGING_ANY.test(entity, iter)) {
            int id = Vars.WEB_ROPE_ID.get(entity);
            AnimationEntry entry = null;
            Entity ent;
            // fiel a isDetached original (desconectada ou pull-web ancorada — EntityWebRope F6y)
            if (id <= -1
               || !(Vars.WEB_SWINGING_TIMER.get(entity) > 0.0F)
               || !((ent = entity.level().getEntity(id)) instanceof EntityWebRope)
               || ((EntityWebRope)ent).isDetached()) {
               entry = new AnimationEntry(Animation.SWING_LEAP, 17, new AnimationEntry(Animation.SWING_DIVE, 5));
               Vars.PLAYER_ANIMATION.get(entity).add(entry);
            }

            DataVar.DataResult res = Vars.TICKS_SINCE_SWINGING.set(entity, (short)5);
            if (!entity.level().isClientSide()) {
               if (entry != null) {
                  if (entry.anim.behavior.persist) {
                     com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToDimension(
                        new com.fiskmods.heroes.common.network.MessagePlayAnimation(entity, entry), entity.level().dimension());
                  } else {
                     com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToAllAround(
                        new com.fiskmods.heroes.common.network.MessagePlayAnimation(entity, entry),
                        entity.level().dimension(), entity.getX(), entity.getY(), entity.getZ(), 256.0);
                  }
               }

               res.sync();
            }
         }

         if (iter != null && !entity.level().isClientSide()) {
            iter.hero.dispatchSoundAtEntity(entity, SoundTrigger.JUMP);
         }
      }
   }

   @SubscribeEvent
   public void onLivingFall(LivingFallEvent event) {
      LivingEntity entity = event.getEntity();
      if (HeroTracker.isTracking(entity)) {
         Hero hero = HeroTracker.get(entity);
         if (hero != null && hero.hasEnabledModifier(entity, Modifier.FLIGHT)) {
            event.setCanceled(true);
            return;
         }

         float distance = ArmorAttribute.FALL_RESISTANCE.get(entity, hero, event.getDistance());
         event.setDistance(distance);
         float scale = Vars.SCALE.get(entity);
         if (scale > 1.0F) {
            distance /= scale;
            event.setDistance(distance);
         }

         if (!entity.level().isClientSide()) {
            if (distance > 0.0F && entity instanceof Player && hero == Heroes.deadpool_xmen) {
               Vars.SUPERHERO_LANDING.set(entity, true);
            }

            if (hero != null) {
               hero.dispatchSoundAtEntity(entity, SoundTrigger.LAND);
            }
         }
      }
   }
}

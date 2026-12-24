package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.client.animation.Animation;
import com.fiskmods.heroes.client.animation.AnimationState;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.data.world.SHMapData;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.BarrelRoll;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.WorldHelper;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class ModifierControlledFlight extends Modifier {
   private final ToggleInputJump toggle = new ToggleInputJump();
   private final ToggleInput toggleRollR = new ToggleInput(t -> t.strafe() < 0.0F);
   private final ToggleInput toggleRollL = new ToggleInput(t -> t.strafe() > 0.0F);

   public ModifierControlledFlight() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         boolean flying = Vars.FLYING.get(entity);
         boolean canBoost = entry.get(PowerProperty.CAN_BOOST);
         BarrelRoll roll = BarrelRoll.get(entry);
         if (flying && (!canBoost || !entity.isSprinting()) || entity.getDeltaMovement().y >= 0.0) {
            entity.fallDistance = 0.0F;
         }

         if (entity.level.isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && entity instanceof Player) {
            this.toggle
               .tick(
                  (Player)entity,
                  this.shouldDisable(entity),
                  true,
                  result -> {
                     if (Vars.FLYING.set(entity, result = result & !flying).sync().success()
                        && entry.get(PowerProperty.DIVE_SPEED_RETENTION) > 0.0F
                        && !result
                        && canBoost
                        && entity.isSprinting()
                        && Vars.FLIGHT_DIVING.set(entity, true).sync().success()) {
                        AnimationState state = Vars.PLAYER_ANIMATION.get(entity);
                        state.add(Animation.FLIGHT_DIVE, 8);
                        state.add(Animation.FLIGHT_DIVE_ROLL, 18);
                        Vars.PLAYER_ANIMATION.sync(entity);
                        entry.broadcastSoundAtEntity(entity, SoundTrigger.DIVE);
                     }
                  }
               );
            if (flying && canBoost && !Minecraft.getInstance().gameSettings.keyBindSprint.getIsKeyPressed()) {
               entity.setSprinting(false);
            }

            float rollTimer = Vars.BARREL_ROLL_TIMER.get(entity);
            boolean enable = rollTimer == 0.0F && flying && canBoost && entity.isSprinting() && roll.duration != 0;
            this.toggleRollR.tick(enable, () -> this.roll(entity, rollTimer, -1.0F));
            this.toggleRollL.tick(enable, () -> this.roll(entity, rollTimer, 1.0F));
         }

         if (Vars.FLIGHT_DIVING.get(entity)) {
            float f = 1.0F + 0.0989F * entry.get(PowerProperty.DIVE_SPEED_RETENTION);
            entity.getDeltaMovement().x *= f;
            entity.getDeltaMovement().z *= f;
            double vel = Math.sqrt(entity.getDeltaMovement().x * entity.getDeltaMovement().x + entity.getDeltaMovement().z * entity.getDeltaMovement().z);
            SHHelper.doFlightCollision(entity, hero, entry, Vars.FLIGHT_DIVING, vel);
         }

         if (roll.duration != 0) {
            float f = Vars.BARREL_ROLL_TIMER.get(entity);
            float step = 1.0F / roll.duration;
            if (f > 0.0F) {
               f = f < step ? 0.0F : f - step;
            } else if (f < 0.0F) {
               f = -f < step ? 0.0F : f + step;
            }

            Vars.BARREL_ROLL_TIMER.set(entity, f);
         } else {
            Vars.BARREL_ROLL_TIMER.set(entity, 0.0F);
         }

         SHHelper.incr(Vars.FLIGHT_TIMER, entity, 10.0F, flying);
         SHHelper.incr(Vars.FLIGHT_BOOST_TIMER, entity, 8.0F, flying && canBoost && entity.isSprinting());
      }
   }

   public void roll(LivingEntity entity, float roll, float amount) {
      float var4;
      Vars.BARREL_ROLL_TIMER.set(entity, var4 = roll + amount).sync();
      Vars.BARREL_ROLL_TIMER.getPrevData().set(entity, var4).sync();
   }

   public boolean shouldDisable(LivingEntity entity) {
      if (entity instanceof Player) {
         Player player = (Player)entity;
         if (player.getAbilities.flying) {
            return true;
         }
      }

      return entity.onGround || entity.isShiftKeyDown() || entity.isRiding();
   }

   public static boolean moveEntityWithHeading(LivingEntity entity, float strafe, float forward) {
      if (Vars.FLYING.get(entity)) {
         Hero hero = HeroTracker.get(entity);
         ModifierEntry e = hero != null ? hero.getEnabledModifier(entity, Modifier.CONTROLLED_FLIGHT) : null;
         if (entity.isSprinting() && PowerProperty.CAN_BOOST.getOr(e, true)) {
            handleBoost(entity, hero, e, strafe, forward);
         } else {
            handleHovering(entity, e, strafe, forward);
         }

         entity.prevLimbSwingAmount = entity.limbSwingAmount;
         double dx = entity.getX() - entity.xo;
         double dz = entity.getZ() - entity.zo;
         float f = Mth.sqrt(dx * dx + dz * dz) * 4.0F;
         if (f > 1.0F) {
            f = 1.0F;
         }

         entity.limbSwingAmount = entity.limbSwingAmount + (f - entity.limbSwingAmount) * 0.4F;
         entity.limbSwing = entity.limbSwing + entity.limbSwingAmount;
         return true;
      } else {
         return false;
      }
   }

   public static void handleHovering(LivingEntity entity, ModifierEntry e, float strafe, float forward) {
      float g = WorldHelper.getGravityFactor(entity) * SHMapData.get(entity.level).getGravity(entity);
      float f = PowerProperty.SPEED.getOr(e, 0.1F);
      float scale = Vars.SCALE.get(entity);
      if (entity.isSprinting() && !PowerProperty.CAN_BOOST.getOr(e, true)) {
         f = PowerProperty.BOOST_SPEED.getOr(e, f);
      }

      if (entity.isInWater() || entity.handleLavaMovement()) {
         f *= 0.7F;
      }

      f = (float)(f * Math.pow(scale, 0.25));
      if (forward != 0.0F) {
         float pitch = Mth.sin(-((float)Math.toRadians(entity.xRot)));
         entity.motionY = entity.getDeltaMovement().y + (Math.abs(pitch) * pitch * forward * f + 0.08 * Math.min(g, 1.0F));
         entity.getDeltaMovement().y *= 0.95;
         forward *= 1.0F - Math.abs(pitch * pitch);
      } else {
         float f1 = Math.max(scale, 1.0F);
         if (entity.getDeltaMovement().y < -0.11F * f1) {
            entity.getDeltaMovement().y += 0.15F * f1;
         } else if (entity.getDeltaMovement().y > 0.001F * f1) {
            entity.getDeltaMovement().y -= 0.001F * f1;
         } else {
            if (scale < 1.0F) {
               scale = (1.0F - scale) / 2.0F;
            }

            entity.motionY = Mth.sin(entity.tickCount / 10.0F) * 0.025F * scale;
         }
      }

      entity.moveFlying(strafe, forward, f);
      entity.move(entity.getDeltaMovement().x, entity.getDeltaMovement().y, entity.getDeltaMovement().z);
      entity.getDeltaMovement().y -= 0.08 * g;
      entity.getDeltaMovement().x *= 0.91;
      entity.getDeltaMovement().z *= 0.91;
      entity.getDeltaMovement().y *= 0.98;
   }

   public static void handleBoost(LivingEntity entity, Hero hero, ModifierEntry e, float strafe, float forward) {
      Vec3 look = entity.getLookAngle();
      double speed = PowerProperty.BOOST_SPEED.getOr(e, 0.2F).floatValue();
      double drag = 0.96;
      if (entity.isInWater() || entity.handleLavaMovement()) {
         drag = 0.9;
      }

      speed *= Math.pow(Vars.SCALE.get(entity).floatValue(), 0.25);
      if (entity.getDeltaMovement().y > -5.0 * speed) {
         entity.fallDistance = 0.0F;
      }

      entity.motionX = entity.getDeltaMovement().x * drag + look.x * speed;
      entity.motionY = entity.getDeltaMovement().y * drag + look.y * speed;
      entity.motionZ = entity.getDeltaMovement().z * drag + look.z * speed;
      double vel = Math.sqrt(entity.getDeltaMovement().x * entity.getDeltaMovement().x + entity.getDeltaMovement().z * entity.getDeltaMovement().z);
      float pitch = entity.xRot * 0.01745329F;
      float cosPitch = Mth.cos(pitch);
      float sinPitch = Mth.sin(pitch);
      if (cosPitch > 0.0F) {
         entity.motionX = entity.getDeltaMovement().x + (look.x / cosPitch * vel - entity.getDeltaMovement().x) * 0.1;
         entity.motionZ = entity.getDeltaMovement().z + (look.z / cosPitch * vel - entity.getDeltaMovement().z) * 0.1;
      }

      if (sinPitch > 0.0F) {
         entity.motionY = entity.getDeltaMovement().y + (look.y / sinPitch * Math.abs(entity.getDeltaMovement().y) - entity.getDeltaMovement().y) * 0.1;
      }

      float rollTimer = Vars.BARREL_ROLL_TIMER.get(entity);
      if (rollTimer != 0.0F) {
         BarrelRoll roll = e != null ? BarrelRoll.get(e) : BarrelRoll.NULL;
         rollTimer = Mth.sin(rollTimer * (float) Math.PI);
         float f6 = 1.0F - roll.drag * Math.abs(rollTimer);
         entity.getDeltaMovement().x *= f6;
         entity.getDeltaMovement().y *= f6;
         entity.getDeltaMovement().z *= f6;
         float amt = roll.speed * rollTimer * (float)vel;
         float yaw = (float)(Math.atan2(entity.getDeltaMovement().z, entity.getDeltaMovement().x) * 180.0 / Math.PI) - 90.0F;
         entity.motionX = entity.getDeltaMovement().x + amt * Mth.cos(yaw * (float) Math.PI / 180.0F);
         entity.motionZ = entity.getDeltaMovement().z + amt * Mth.sin(yaw * (float) Math.PI / 180.0F);
      }

      entity.move(entity.getDeltaMovement().x, entity.getDeltaMovement().y, entity.getDeltaMovement().z);
      entity.motionY = entity.getDeltaMovement().y + ASMHooks.getEntityAcceleration(0.0, entity);
      entity.getDeltaMovement().x *= 0.99;
      entity.getDeltaMovement().y *= 0.98;
      entity.getDeltaMovement().z *= 0.99;
      SHHelper.doFlightCollision(entity, hero, e, Vars.FLYING, vel);
   }
}
